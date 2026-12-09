package com.wikicook.collection.service;

import com.wikicook.collection.domain.CollectionLimits;
import com.wikicook.collection.domain.CollectionRow;
import com.wikicook.collection.dto.RemovedCount;
import com.wikicook.collection.dto.SavedStatus;
import com.wikicook.collection.dto.UnsaveSnapshot;
import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import com.wikicook.collection.repository.CollectionRecipeRepository;
import com.wikicook.collection.repository.CollectionRecipeRepository.Membership;
import com.wikicook.collection.repository.CollectionReadRepository;
import com.wikicook.collection.repository.CollectionReadRepository.RecipeInfo;
import com.wikicook.collection.repository.CollectionRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Every write to {@code collection_recipes}. One transaction per request, started by the per-user lock (research R3),
 * so a refused request leaves nothing behind (NFR-007) and "an item in a collection is also in Đã lưu" holds (R4).
 */
@Service
public class SavedRecipeService {

    private static final String NO_NAME = "(không có tên)";

    private final CollectionService collections;
    private final CollectionRepository collectionRows;
    private final CollectionRecipeRepository items;
    private final CollectionReadRepository read;
    private final Clock clock;

    public SavedRecipeService(CollectionService collections, CollectionRepository collectionRows,
                              CollectionRecipeRepository items, CollectionReadRepository read, Clock clock) {
        this.collections = collections;
        this.collectionRows = collectionRows;
        this.items = items;
        this.read = read;
        this.clock = clock;
    }

    /** One tap (US1): idempotent; a recipe that is already saved stays saved even when it was archived since. */
    @Transactional
    public SavedStatus save(long userId, long recipeId) {
        CollectionRow def = collections.lockDefault(userId);
        RecipeInfo info = recipe(recipeId);
        List<Membership> current = items.membershipsOf(userId, recipeId);
        if (!isSaved(current)) {
            saveToDefault(def, info, clock.instant());
        }
        return status(userId, recipeId);
    }

    /** Removes the recipe from "Đã lưu" and every collection and returns what Undo needs (FR-006, FR-008). */
    @Transactional
    public UnsaveSnapshot unsave(long userId, long recipeId) {
        collections.lockDefault(userId);
        List<Membership> current = items.membershipsOf(userId, recipeId);
        if (!isSaved(current)) {
            return new UnsaveSnapshot(recipeId, null, List.of());
        }
        Instant savedAt = current.stream().filter(Membership::isDefault).findFirst().orElseThrow().addedAt();
        List<UnsaveSnapshot.Membership> memberships = current.stream().filter(m -> !m.isDefault())
                .map(m -> new UnsaveSnapshot.Membership(m.collectionId(), m.addedAt())).toList();
        Set<Long> left = items.deleteFromAllLists(userId, List.of(recipeId));
        collectionRows.touch(left, clock.instant());
        return new UnsaveSnapshot(recipeId, savedAt, memberships);
    }

    /** The dialog (FR-013): the full set of collections for one recipe, all or nothing. */
    @Transactional
    public SavedStatus setCollections(long userId, long recipeId, List<Long> collectionIds) {
        CollectionRow def = collections.lockDefault(userId);
        Set<Long> wanted = new LinkedHashSet<>();
        for (Long id : collectionIds) {
            CollectionRow row = collections.getOwned(userId, id);
            if (!row.isDefault()) {
                wanted.add(row.id());
            }
        }
        RecipeInfo info = recipe(recipeId);
        List<Membership> current = items.membershipsOf(userId, recipeId);
        Set<Long> held = heldCollections(current);
        Set<Long> add = new LinkedHashSet<>(wanted);
        add.removeAll(held);
        Set<Long> remove = new LinkedHashSet<>(held);
        remove.removeAll(wanted);
        apply(userId, def, info, current, add, remove);
        return status(userId, recipeId);
    }

    /** Idempotent add to one list; "Đã lưu" is the same as a save (FR-010). */
    @Transactional
    public void addToCollection(long userId, long collectionId, long recipeId) {
        CollectionRow row = collections.getOwned(userId, collectionId);
        if (row.isDefault()) {
            save(userId, recipeId);
            return;
        }
        CollectionRow def = collections.lockDefault(userId);
        RecipeInfo info = recipe(recipeId);
        List<Membership> current = items.membershipsOf(userId, recipeId);
        Set<Long> add = new HashSet<>(Set.of(collectionId));
        add.removeAll(heldCollections(current));
        apply(userId, def, info, current, add, Set.of());
    }

    /** Idempotent remove from one list only; from "Đã lưu" it is an unsave (FR-019). */
    @Transactional
    public void removeFromCollection(long userId, long collectionId, long recipeId) {
        CollectionRow row = collections.getOwned(userId, collectionId);
        if (row.isDefault()) {
            unsave(userId, recipeId);
            return;
        }
        collections.lockDefault(userId);
        if (items.delete(collectionId, recipeId)) {
            collectionRows.touch(Set.of(collectionId), clock.instant());
        }
    }

    /** "Bỏ tất cả món không còn khả dụng" (FR-021): in a collection only there, in "Đã lưu" from every list. */
    @Transactional
    public RemovedCount removeUnavailable(long userId, long collectionId) {
        CollectionRow row = collections.getOwned(userId, collectionId);
        collections.lockDefault(userId);
        List<Long> gone = items.unavailableIn(collectionId);
        if (gone.isEmpty()) {
            return new RemovedCount(0);
        }
        Set<Long> touched = new HashSet<>();
        if (row.isDefault()) {
            touched.addAll(items.deleteFromAllLists(userId, gone));
        } else {
            gone.forEach(id -> items.delete(collectionId, id));
            touched.add(collectionId);
        }
        collectionRows.touch(touched, clock.instant());
        return new RemovedCount(gone.size());
    }

    /**
     * Undo of an unsave (FR-008): puts the rows back with their old timestamps, so the order is the old one. A recipe that
     * was archived meanwhile comes back as "no longer available" (the exception to FR-009); the limits still apply.
     */
    @Transactional
    public SavedStatus restore(long userId, UnsaveSnapshot snapshot) {
        long recipeId = snapshot.recipeId();
        if (snapshot.savedAt() == null) {
            return status(userId, recipeId);
        }
        CollectionRow def = collections.lockDefault(userId);
        RecipeInfo info = recipe(recipeId);
        List<Membership> current = items.membershipsOf(userId, recipeId);
        Set<Long> touched = new HashSet<>();
        if (!isSaved(current)) {
            requireRoomInDefault(def);
            items.insertIfAbsent(def.id(), recipeId, nameOf(info), snapshot.savedAt());
            touched.add(def.id());
        }
        Set<Long> held = heldCollections(current);
        for (UnsaveSnapshot.Membership m : snapshot.memberships()) {
            // a collection deleted since cannot come back; the recipe is still saved
            CollectionRow target = collectionRows.findOwned(userId, m.collectionId()).orElse(null);
            if (target == null || target.isDefault() || held.contains(target.id())) {
                continue;
            }
            requireRoomIn(target);
            items.insertIfAbsent(target.id(), recipeId, nameOf(info), m.addedAt());
            touched.add(target.id());
        }
        collectionRows.touch(touched, clock.instant());
        return status(userId, recipeId);
    }

    /** The saved state of a page of cards (FR-006): one request, not one per card. */
    public List<SavedStatus> statuses(long userId, List<Long> recipeIds) {
        if (recipeIds.size() > CollectionLimits.MAX_STATUS_BATCH) {
            throw new CollectionException(ProblemCode.VALIDATION_ERROR);
        }
        var held = read.listsHolding(userId, recipeIds);
        List<SavedStatus> out = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(recipeIds)) {
            var lists = held.getOrDefault(id, List.of());
            out.add(new SavedStatus(id, lists.stream().anyMatch(h -> h.isDefault()),
                    lists.stream().filter(h -> !h.isDefault()).map(h -> h.collectionId()).toList()));
        }
        return out;
    }

    public SavedStatus status(long userId, long recipeId) {
        return statuses(userId, List.of(recipeId)).get(0);
    }

    // --- rules --------------------------------------------------------------------------------------------------

    /** Core of the dialog and of "add to one list": saves first when needed, then adds and removes, all in this transaction. */
    private void apply(long userId, CollectionRow def, RecipeInfo info, List<Membership> current, Set<Long> add,
                       Set<Long> remove) {
        Instant now = clock.instant();
        Set<Long> touched = new HashSet<>();
        if (!add.isEmpty() && !isSaved(current)) {
            saveToDefault(def, info, now);
            touched.add(def.id());
        }
        for (Long id : add) {
            CollectionRow target = collections.getOwned(userId, id);
            if (!info.published()) {
                throw new CollectionException(ProblemCode.RECIPE_UNAVAILABLE);
            }
            requireRoomIn(target);
            items.insertIfAbsent(target.id(), info.id(), nameOf(info), now);
            touched.add(target.id());
        }
        for (Long id : remove) {
            if (items.delete(id, info.id())) {
                touched.add(id);
            }
        }
        collectionRows.touch(touched, now);
    }

    private void saveToDefault(CollectionRow def, RecipeInfo info, Instant now) {
        if (!info.published()) {
            throw new CollectionException(ProblemCode.RECIPE_UNAVAILABLE);
        }
        requireRoomInDefault(def);
        items.insertIfAbsent(def.id(), info.id(), nameOf(info), now);
        collectionRows.touch(Set.of(def.id()), now);
    }

    private void requireRoomInDefault(CollectionRow def) {
        if (items.count(def.id()) >= CollectionLimits.MAX_SAVED) {
            throw new CollectionException(ProblemCode.SAVED_LIST_FULL);
        }
    }

    private void requireRoomIn(CollectionRow target) {
        if (items.count(target.id()) >= CollectionLimits.MAX_PER_COLLECTION) {
            throw new CollectionException(ProblemCode.COLLECTION_FULL);
        }
    }

    private RecipeInfo recipe(long recipeId) {
        return read.recipeInfo(recipeId).orElseThrow(() -> new CollectionException(ProblemCode.RECIPE_NOT_FOUND));
    }

    private static boolean isSaved(List<Membership> current) {
        return current.stream().anyMatch(Membership::isDefault);
    }

    private static Set<Long> heldCollections(List<Membership> current) {
        Set<Long> held = new HashSet<>();
        current.stream().filter(m -> !m.isDefault()).forEach(m -> held.add(m.collectionId()));
        return held;
    }

    private static String nameOf(RecipeInfo info) {
        return info.title() == null || info.title().isBlank() ? NO_NAME : info.title();
    }
}
