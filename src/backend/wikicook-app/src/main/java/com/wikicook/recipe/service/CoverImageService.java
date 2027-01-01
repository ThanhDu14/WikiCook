package com.wikicook.recipe.service;

import com.wikicook.profile.service.AvatarImageProcessor;
import com.wikicook.profile.service.ProfileException;
import com.wikicook.recipe.domain.MediaRole;
import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeMedia;
import com.wikicook.recipe.repository.RecipeMediaRepository;
import com.wikicook.recipe.repository.RecipeRepository;
import com.wikicook.recipe.storage.ImageType;
import com.wikicook.recipe.storage.ImageTypeSniffer;
import com.wikicook.recipe.storage.MediaStorage;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Upload or replace the cover photo (FR-014, research R7): at most 5 MB, JPEG / PNG / WebP by content, written again as
 * a JPEG without metadata (the media URL is public and a phone photo carries its GPS position), stored on the media
 * volume, one {@code COVER} row per recipe. The old file is deleted after commit; the new one is deleted if the
 * transaction rolls back. The recipe {@code version} does not change, so the wizard's next save is not a conflict.
 */
@Service
public class CoverImageService {

    public static final long MAX_BYTES = 5L * 1024 * 1024;

    private final RecipeRepository recipes;
    private final RecipeMediaRepository media;
    private final ImageTypeSniffer sniffer;
    private final AvatarImageProcessor images;
    private final MediaStorage storage;
    private final Clock clock;

    public CoverImageService(RecipeRepository recipes, RecipeMediaRepository media, ImageTypeSniffer sniffer,
                             AvatarImageProcessor images, MediaStorage storage, Clock clock) {
        this.recipes = recipes;
        this.media = media;
        this.sniffer = sniffer;
        this.images = images;
        this.storage = storage;
        this.clock = clock;
    }

    /** Returns the new {@code coverImageUrl}. */
    @Transactional
    public String upload(long recipeId, long authorId, byte[] bytes) {
        Recipe recipe = recipes.findById(recipeId).filter(r -> r.isAuthoredBy(authorId))
                .orElseThrow(RecipeException::notFound);
        if (!recipe.getStatus().editableByAuthor()) {
            throw RecipeException.notEditable();
        }
        if (bytes.length > MAX_BYTES) {
            throw RecipeException.fileTooLarge();
        }
        sniffer.sniff(bytes).orElseThrow(RecipeException::unsupportedMediaType);
        byte[] clean = withoutMetadata(bytes);

        Instant now = clock.instant();
        RecipeMedia cover = media.findByRecipeIdAndRole(recipeId, MediaRole.COVER)
                .orElseGet(() -> RecipeMedia.cover(recipeId, now));
        String oldKey = cover.getStorageKey();
        String newKey = storage.store(clean, ImageType.JPEG);
        afterCompletion(oldKey, newKey);
        cover.useUpload(newKey, ImageType.JPEG.contentType(), clean.length, authorId, now);
        media.saveAndFlush(cover);
        return cover.publicUrl();
    }

    private byte[] withoutMetadata(byte[] bytes) {
        try {
            return images.withoutMetadata(bytes);
        } catch (ProfileException e) { // does not decode, or more than 6000 pixels on a side
            throw RecipeException.unsupportedMediaType();
        }
    }

    private void afterCompletion(String oldKey, String newKey) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    storage.delete(oldKey);
                } else {
                    storage.delete(newKey);
                }
            }
        });
    }
}
