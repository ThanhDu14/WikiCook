package com.wikicook.collection.service;

import com.wikicook.collection.domain.CollectionLimits;
import com.wikicook.collection.domain.CollectionRow;
import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import com.wikicook.collection.repository.CollectionRepository;
import java.time.Clock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The default list and the create / rename / delete of collections (US3, FR-005, FR-015, FR-016). */
@Service
public class CollectionService {

    /** The built-in list; research TA-1 may change the word, nothing else depends on it. */
    public static final String DEFAULT_NAME = "Đã lưu";

    private final CollectionRepository collections;
    private final Clock clock;

    public CollectionService(CollectionRepository collections, Clock clock) {
        this.collections = collections;
        this.clock = clock;
    }

    /** Creates "Đã lưu" on first use (research R2). */
    @Transactional
    public CollectionRow defaultFor(long userId) {
        collections.ensureDefault(userId, DEFAULT_NAME, clock.instant());
        return collections.findAllOf(userId).stream().filter(CollectionRow::isDefault).findFirst().orElseThrow();
    }

    /** Starts every write: creates the default list when missing and locks it, which serialises one user's writes (R3). */
    @Transactional
    public CollectionRow lockDefault(long userId) {
        collections.ensureDefault(userId, DEFAULT_NAME, clock.instant());
        return collections.lockDefault(userId);
    }

    /** The collection of this user, or the same 404 whether it is unknown or someone else's (FR-003). */
    public CollectionRow getOwned(long userId, long collectionId) {
        return collections.findOwned(userId, collectionId)
                .orElseThrow(() -> new CollectionException(ProblemCode.COLLECTION_NOT_FOUND));
    }

    @Transactional
    public CollectionRow create(long userId, String rawName) {
        lockDefault(userId);
        String name = validName(rawName);
        if (collections.nameTaken(userId, name, 0)) {
            throw new CollectionException(ProblemCode.COLLECTION_NAME_DUPLICATE);
        }
        if (collections.countNonDefault(userId) >= CollectionLimits.MAX_COLLECTIONS) {
            throw new CollectionException(ProblemCode.COLLECTION_LIMIT_REACHED);
        }
        try {
            long id = collections.insert(userId, name, clock.instant());
            return getOwned(userId, id);
        } catch (DataIntegrityViolationException e) {
            throw new CollectionException(ProblemCode.COLLECTION_NAME_DUPLICATE);
        }
    }

    @Transactional
    public CollectionRow rename(long userId, long collectionId, String rawName) {
        lockDefault(userId);
        CollectionRow row = getOwned(userId, collectionId);
        if (row.isDefault()) {
            throw new CollectionException(ProblemCode.DEFAULT_COLLECTION_IMMUTABLE);
        }
        String name = validName(rawName);
        if (collections.nameTaken(userId, name, collectionId)) {
            throw new CollectionException(ProblemCode.COLLECTION_NAME_DUPLICATE);
        }
        try {
            collections.rename(collectionId, name, clock.instant());
        } catch (DataIntegrityViolationException e) {
            throw new CollectionException(ProblemCode.COLLECTION_NAME_DUPLICATE);
        }
        return getOwned(userId, collectionId);
    }

    /** Deletes only the collection and its items; the recipes stay saved (FR-016). */
    @Transactional
    public void delete(long userId, long collectionId) {
        lockDefault(userId);
        CollectionRow row = getOwned(userId, collectionId);
        if (row.isDefault()) {
            throw new CollectionException(ProblemCode.DEFAULT_COLLECTION_IMMUTABLE);
        }
        collections.delete(collectionId);
    }

    /** Trimmed, 1-50 characters; characters such as {@code <} and emoji are fine, they are only ever shown as text (NFR-003). */
    static String validName(String raw) {
        String name = raw == null ? "" : raw.strip();
        if (name.isEmpty() || name.codePointCount(0, name.length()) > CollectionLimits.MAX_NAME_LENGTH) {
            throw new CollectionException(ProblemCode.COLLECTION_NAME_INVALID);
        }
        return name;
    }
}
