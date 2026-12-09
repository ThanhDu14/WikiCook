package com.wikicook.review.service;

import com.wikicook.common.media.LocalDiskMediaStorage;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.review.repository.CooksnapFilesPendingRepository;
import com.wikicook.review.repository.CooksnapFilesPendingRepository.Move;
import com.wikicook.review.repository.CooksnapFilesPendingRepository.Pending;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cooksnap files over the shared media store; the local disk store stands in for S3, which shares its contract. */
class StorageServiceTest {

    @TempDir
    Path tempDir;

    private MediaStorageCooksnapService storageService;
    private CooksnapFilesPendingRepository pending;

    @BeforeEach
    void setUp() {
        pending = mock(CooksnapFilesPendingRepository.class);
        // the ledger says every move is still pending: run it, as the real row-locked moveIfPending does
        when(pending.moveIfPending(anyString(), any(), any())).thenAnswer(call -> {
            call.<Runnable>getArgument(2).run();
            return true;
        });
        storageService = new MediaStorageCooksnapService(new LocalDiskMediaStorage(tempDir), pending);
    }

    @Test
    @DisplayName("Store and retrieve full image and thumbnail successfully, under cooksnaps/")
    void testStoreAndRetrieve() throws IOException {
        String key = "cs_105_test.webp";
        byte[] fullBytes = new byte[]{1, 2, 3, 4, 5};
        byte[] thumbBytes = new byte[]{6, 7, 8};

        storageService.store(key, fullBytes, thumbBytes);

        Resource fullResource = storageService.loadAsResource(key, false);
        assertThat(fullResource).isNotNull();
        assertThat(fullResource.exists()).isTrue();
        assertThat(fullResource.getContentAsByteArray()).isEqualTo(fullBytes);

        Resource thumbResource = storageService.loadAsResource(key, true);
        assertThat(thumbResource).isNotNull();
        assertThat(thumbResource.getContentAsByteArray()).isEqualTo(thumbBytes);

        assertThat(tempDir.resolve("cooksnaps/cs_105_test.webp")).exists();
        assertThat(tempDir.resolve("cooksnaps/thumb_cs_105_test.webp")).exists();
    }

    @Test
    @DisplayName("Without a thumbnail the full image is stored as the thumbnail, so the CDN thumbnail URL works")
    void testThumbnailFallbackToFullImage() throws IOException {
        String key = "cs_no_thumb.webp";
        byte[] fullBytes = new byte[]{9, 10, 11};

        storageService.store(key, fullBytes, null);

        Resource thumbResource = storageService.loadAsResource(key, true);
        assertThat(thumbResource).isNotNull();
        assertThat(thumbResource.getContentAsByteArray()).isEqualTo(fullBytes);
        assertThat(tempDir.resolve("cooksnaps/thumb_cs_no_thumb.webp")).exists();
    }

    @Test
    @DisplayName("Delete removes both full image and thumbnail")
    void testDeleteRemovesFiles() {
        String key = "cs_to_delete.webp";
        storageService.store(key, new byte[]{1, 2}, new byte[]{3, 4});

        assertThat(storageService.loadAsResource(key, false)).isNotNull();

        storageService.delete(key);

        assertThat(storageService.loadAsResource(key, false)).isNull();
        assertThat(storageService.loadAsResource(key, true)).isNull();
    }

    @Test
    @DisplayName("Register post-commit deletion outside active transaction immediately deletes files")
    void testPostCommitDeletionOutsideTransaction() {
        String key = "cs_post_commit.webp";
        storageService.store(key, new byte[]{1}, new byte[]{2});

        storageService.registerPostCommitDeletion(key);

        assertThat(storageService.loadAsResource(key, false)).isNull();
    }

    @Test
    @DisplayName("Hide moves the files under hidden/ (off the CDN paths); restore brings them back")
    void testHideAndRestore() throws IOException {
        String key = "cs_hidden.webp";
        storageService.store(key, new byte[]{1, 2}, new byte[]{3});

        storageService.registerPostCommitHide(key);

        assertThat(storageService.loadAsResource(key, false)).isNull();
        assertThat(storageService.loadAsResource(key, true)).isNull();
        assertThat(tempDir.resolve("hidden/cooksnaps/cs_hidden.webp")).exists();
        assertThat(tempDir.resolve("hidden/cooksnaps/thumb_cs_hidden.webp")).exists();

        storageService.registerPostCommitRestore(key);

        assertThat(storageService.loadAsResource(key, false).getContentAsByteArray()).containsExactly(1, 2);
        assertThat(storageService.loadAsResource(key, true).getContentAsByteArray()).containsExactly(3);
        assertThat(tempDir.resolve("hidden/cooksnaps/cs_hidden.webp")).doesNotExist();
    }

    @Test
    @DisplayName("Hiding twice, or deleting a hidden Cooksnap, is not an error and leaves nothing behind")
    void testHideTwiceThenDelete() {
        String key = "cs_twice.webp";
        storageService.store(key, new byte[]{1}, new byte[]{2});

        storageService.registerPostCommitHide(key);
        storageService.registerPostCommitHide(key);
        storageService.delete(key);

        assertThat(tempDir.resolve("hidden/cooksnaps/cs_twice.webp")).doesNotExist();
        assertThat(tempDir.resolve("cooksnaps/cs_twice.webp")).doesNotExist();
    }

    @Test
    @DisplayName("Hide marks files_pending, then moves the files through the ledger, which clears it")
    void testHideMarksAndClearsPending() {
        String key = "cs_mark.webp";
        storageService.store(key, new byte[]{1}, new byte[]{2});

        storageService.registerPostCommitHide(key);

        verify(pending).mark(key, Move.HIDE);
        verify(pending).moveIfPending(eq(key), eq(Move.HIDE), any());
    }

    @Test
    @DisplayName("A move the ledger no longer has pending (a newer decision won) leaves the files where they are")
    void testStaleMoveIsSkipped() {
        String key = "cs_stale.webp";
        storageService.store(key, new byte[]{1}, new byte[]{2});
        when(pending.moveIfPending(eq(key), eq(Move.HIDE), any())).thenReturn(false);
        when(pending.findPending(100)).thenReturn(List.of(new Pending(key, Move.HIDE)));

        assertThat(storageService.retryPending(100)).isZero();

        assertThat(tempDir.resolve("cooksnaps/" + key)).exists();
        assertThat(tempDir.resolve("hidden/cooksnaps/" + key)).doesNotExist();
    }

    @Test
    @DisplayName("When the store fails the hide stays pending; the retry moves the files and clears it (070 FR-008)")
    void testFailedHideIsRetried() {
        String key = "cs_outage.webp";
        AtomicBoolean outage = new AtomicBoolean(true);
        MediaStorage disk = new LocalDiskMediaStorage(tempDir);
        // an S3 outage: every write fails while it lasts
        MediaStorage flaky = new MediaStorage() {
            @Override
            public void store(String k, byte[] content) {
                if (outage.get()) {
                    throw new IllegalStateException("S3 unavailable");
                }
                disk.store(k, content);
            }

            @Override
            public Optional<Resource> load(String k) {
                return disk.load(k);
            }

            @Override
            public void delete(String k) {
                disk.delete(k);
            }
        };
        disk.store("cooksnaps/" + key, new byte[]{1, 2});
        disk.store("cooksnaps/thumb_" + key, new byte[]{3});
        MediaStorageCooksnapService service = new MediaStorageCooksnapService(flaky, pending);

        service.registerPostCommitHide(key);

        verify(pending).mark(key, Move.HIDE);
        assertThat(tempDir.resolve("cooksnaps/" + key)).exists();

        outage.set(false);
        when(pending.findPending(100)).thenReturn(List.of(new Pending(key, Move.HIDE)));

        assertThat(service.retryPending(100)).isEqualTo(1);

        verify(pending, times(2)).moveIfPending(eq(key), eq(Move.HIDE), any());
        assertThat(tempDir.resolve("cooksnaps/" + key)).doesNotExist();
        assertThat(tempDir.resolve("cooksnaps/thumb_" + key)).doesNotExist();
        assertThat(tempDir.resolve("hidden/cooksnaps/" + key)).exists();
        assertThat(tempDir.resolve("hidden/cooksnaps/thumb_" + key)).exists();
    }
}
