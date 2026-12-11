package com.wikicook.collection.service;

import com.wikicook.collection.domain.CollectionLimits;
import com.wikicook.collection.domain.CollectionRow;
import com.wikicook.collection.dto.CollectionList;
import com.wikicook.collection.dto.CollectionRecipePage;
import com.wikicook.collection.dto.CollectionSummary;
import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import com.wikicook.collection.repository.CollectionReadRepository;
import com.wikicook.collection.repository.CollectionReadRepository.Counts;
import com.wikicook.collection.repository.CollectionRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The reading side (US4): the list of collections and the pages of one of them. */
@Service
public class CollectionQueryService {

    private final CollectionService collections;
    private final CollectionRepository rows;
    private final CollectionReadRepository read;

    public CollectionQueryService(CollectionService collections, CollectionRepository rows, CollectionReadRepository read) {
        this.collections = collections;
        this.rows = rows;
        this.read = read;
    }

    /** "Đã lưu" first, then by most recently updated; {@code recipeId} adds the tick state for the dialog (FR-012). */
    @Transactional
    public CollectionList list(long userId, Long recipeId) {
        collections.defaultFor(userId);
        List<CollectionRow> all = rows.findAllOf(userId);
        List<Long> ids = all.stream().map(CollectionRow::id).toList();
        Map<Long, Counts> counts = read.counts(ids);
        Map<Long, List<String>> previews = read.previews(ids, CollectionLimits.PREVIEW_PHOTOS);
        Set<Long> holding = recipeId == null ? null : read.collectionsHolding(recipeId, ids);
        List<CollectionSummary> items = all.stream()
                .map(r -> summary(r, counts, previews, holding == null ? null : holding.contains(r.id()))).toList();
        return new CollectionList(items, new CollectionList.Limits(CollectionLimits.MAX_COLLECTIONS,
                CollectionLimits.MAX_PER_COLLECTION, CollectionLimits.MAX_SAVED));
    }

    /** A collection is the user's own or a 404; unavailable items stay in their place (FR-018, FR-020). */
    @Transactional(readOnly = true)
    public CollectionRecipePage page(long userId, long collectionId, String sort, int page, int size) {
        CollectionRow row = collections.getOwned(userId, collectionId);
        if (page < 1 || size < 1 || size > CollectionLimits.MAX_PAGE_SIZE) {
            throw new CollectionException(ProblemCode.VALIDATION_ERROR);
        }
        boolean byName;
        if (sort == null || "ADDED".equals(sort)) {
            byName = false;
        } else if ("NAME".equals(sort)) {
            byName = true;
        } else {
            throw new CollectionException(ProblemCode.VALIDATION_ERROR);
        }
        List<Long> one = List.of(row.id());
        CollectionSummary summary = summary(row, read.counts(one), read.previews(one, CollectionLimits.PREVIEW_PHOTOS), null);
        long total = summary.recipeCount();
        int pages = (int) Math.max(1, (total + size - 1) / size);
        var items = read.page(row.id(), byName, size, (page - 1) * size);
        return new CollectionRecipePage(summary, items, page, size, total, pages);
    }

    private static CollectionSummary summary(CollectionRow row, Map<Long, Counts> counts, Map<Long, List<String>> previews,
                                             Boolean contains) {
        Counts c = counts.getOrDefault(row.id(), new Counts(0, 0));
        int max = row.isDefault() ? CollectionLimits.MAX_SAVED : CollectionLimits.MAX_PER_COLLECTION;
        return new CollectionSummary(row.id(), row.name(), row.isDefault(), c.total(), c.unavailable(), c.total() >= max,
                row.updatedAt(), previews.getOrDefault(row.id(), List.of()), contains);
    }
}
