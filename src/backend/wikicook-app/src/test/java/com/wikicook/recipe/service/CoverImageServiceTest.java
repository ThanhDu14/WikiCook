package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.profile.service.AvatarImageProcessor;
import com.wikicook.recipe.domain.MediaRole;
import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeMedia;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.repository.RecipeMediaRepository;
import com.wikicook.recipe.repository.RecipeRepository;
import com.wikicook.recipe.storage.ImageType;
import com.wikicook.recipe.storage.ImageTypeSniffer;
import com.wikicook.recipe.storage.MediaStorage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** What is stored for an uploaded cover: {@code GET /media/{key}} is public, so nothing of the camera may be left. */
class CoverImageServiceTest {

    private static final String KEY = "5b0c3c1e-7a1f-4a59-9a43-0c1f2b7d9e10.jpg";

    private final RecipeRepository recipes = mock(RecipeRepository.class);
    private final RecipeMediaRepository media = mock(RecipeMediaRepository.class);
    private final MediaStorage storage = mock(MediaStorage.class);
    private final CoverImageService covers = new CoverImageService(recipes, media, new ImageTypeSniffer(),
            new AvatarImageProcessor(), storage, Clock.systemUTC());

    @BeforeEach
    void setUp() {
        Recipe recipe = mock(Recipe.class);
        when(recipe.isAuthoredBy(7)).thenReturn(true);
        when(recipe.getStatus()).thenReturn(RecipeStatus.DRAFT);
        when(recipes.findById(1L)).thenReturn(Optional.of(recipe));
        when(media.findByRecipeIdAndRole(1L, MediaRole.COVER)).thenReturn(Optional.empty());
        when(storage.store(any(), any())).thenReturn(KEY);
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void tearDown() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    @DisplayName("the GPS position and the EXIF block of the photo are not in the stored file")
    void exifIsNotStored() throws IOException {
        byte[] original = Files.readAllBytes(Path.of("src/test/resources/avatars/gps.jpg"));
        assertThat(new String(original, StandardCharsets.ISO_8859_1)).as("the sample really has EXIF").contains("Exif");

        covers.upload(1, 7, original);

        ArgumentCaptor<byte[]> stored = ArgumentCaptor.forClass(byte[].class);
        verify(storage).store(stored.capture(), org.mockito.ArgumentMatchers.eq(ImageType.JPEG));
        assertThat(new String(stored.getValue(), StandardCharsets.ISO_8859_1)).doesNotContain("Exif").doesNotContain("GPS");
        ArgumentCaptor<RecipeMedia> row = ArgumentCaptor.forClass(RecipeMedia.class);
        verify(media).saveAndFlush(row.capture());
        assertThat(row.getValue().getStorageKey()).isEqualTo(KEY);
    }

    @Test
    @DisplayName("a JPEG signature on bytes that do not decode is UNSUPPORTED_MEDIA_TYPE and stores nothing")
    void brokenImageIsRefused() {
        byte[] fake = new byte[200];
        fake[0] = (byte) 0xFF;
        fake[1] = (byte) 0xD8;
        fake[2] = (byte) 0xFF;

        assertThatThrownBy(() -> covers.upload(1, 7, fake)).isInstanceOfSatisfying(RecipeException.class,
                e -> assertThat(e.code()).isEqualTo("UNSUPPORTED_MEDIA_TYPE"));
        verifyNoInteractions(storage);
    }
}
