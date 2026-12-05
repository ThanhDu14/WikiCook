package com.wikicook.recipe.service;

import com.wikicook.recipe.storage.ImageType;
import com.wikicook.recipe.storage.MediaStorage;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/** Serves stored images by key; a malformed or unknown key is the usual 404 {@code NOT_FOUND}. */
@Service
public class MediaService {

    private final MediaStorage storage;

    public MediaService(MediaStorage storage) {
        this.storage = storage;
    }

    public record MediaFile(Resource resource, String contentType) {
    }

    public MediaFile load(String key) {
        if (key == null || !MediaStorage.KEY.matcher(key).matches()) {
            throw RecipeException.notFound();
        }
        String extension = key.substring(key.lastIndexOf('.') + 1);
        ImageType type = ImageType.fromExtension(extension).orElseThrow(RecipeException::notFound);
        Resource resource = storage.load(key).orElseThrow(RecipeException::notFound);
        return new MediaFile(resource, type.contentType());
    }
}
