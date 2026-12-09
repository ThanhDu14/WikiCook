package com.wikicook.collection.domain;

/** Limits of spec 080 FR-011 and the name rule of FR-015. Items that are no longer available count too. */
public final class CollectionLimits {

    public static final int MAX_SAVED = 1_000;
    public static final int MAX_COLLECTIONS = 50;
    public static final int MAX_PER_COLLECTION = 500;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MAX_STATUS_BATCH = 50;
    public static final int MAX_PAGE_SIZE = 50;
    public static final int PREVIEW_PHOTOS = 4;

    private CollectionLimits() {
    }
}
