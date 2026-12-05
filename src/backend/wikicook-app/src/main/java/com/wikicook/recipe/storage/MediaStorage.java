package com.wikicook.recipe.storage;

import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.core.io.Resource;

/**
 * Where uploaded images live (research R7). Keys are {@code <random uuid>.<ext>}, so they cannot be guessed; the
 * layout can move to S3-compatible storage later without changing the API.
 */
public interface MediaStorage {

    /** Contract pattern of {@code GET /media/{storageKey}}. */
    Pattern KEY = Pattern.compile("^[0-9a-f-]{36}\\.(jpg|png|webp)$");

    /** Stores the bytes and returns the new key. */
    String store(byte[] bytes, ImageType type);

    /** The file of a well-formed, existing key. */
    Optional<Resource> load(String key);

    /** Removes the file; a missing file is not an error. */
    void delete(String key);
}
