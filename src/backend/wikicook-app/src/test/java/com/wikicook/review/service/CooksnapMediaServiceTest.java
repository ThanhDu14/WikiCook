package com.wikicook.review.service;

import com.wikicook.review.domain.ReviewStatus;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.repository.CooksnapRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * The visibility gate itself (Cooksnap and review both VISIBLE) is the repository query, covered on Postgres by
 * {@code CooksnapMediaControllerIT}; here the service around it.
 */
@ExtendWith(MockitoExtension.class)
class CooksnapMediaServiceTest {

    @Mock
    private CooksnapRepository cooksnapRepository;

    @Mock
    private StorageService storageService;

    private CooksnapMediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaService = new CooksnapMediaService(cooksnapRepository, storageService);
    }

    @Test
    @DisplayName("A visible Cooksnap gives its content type, without touching the media store")
    void visibleContentType() {
        when(cooksnapRepository.findContentTypeByStorageKeyWhenBoth("cs_105_123.webp", ReviewStatus.VISIBLE))
                .thenReturn(Optional.of("image/webp"));

        assertThat(mediaService.visibleContentType("cs_105_123.webp")).isEqualTo("image/webp");
        verifyNoInteractions(storageService);
    }

    @Test
    @DisplayName("A missing or hidden Cooksnap (or one under a hidden review) is a 404")
    void notVisibleIs404() {
        when(cooksnapRepository.findContentTypeByStorageKeyWhenBoth("cs_hidden.webp", ReviewStatus.VISIBLE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> mediaService.visibleContentType("cs_hidden.webp"))
                .isInstanceOf(ReviewNotFoundException.class)
                .hasMessageContaining("Không tìm thấy ảnh Cooksnap");
    }

    @Test
    @DisplayName("Load reads the file and its length")
    void load() {
        Resource resource = new ByteArrayResource(new byte[]{1, 2, 3});
        when(storageService.loadAsResource("cs_105_123.webp", true)).thenReturn(resource);

        CooksnapMediaService.MediaResult result = mediaService.load("cs_105_123.webp", true, "image/webp");

        assertThat(result.resource()).isEqualTo(resource);
        assertThat(result.contentType()).isEqualTo("image/webp");
        assertThat(result.contentLength()).isEqualTo(3L);
    }

    @Test
    @DisplayName("Load is a 404 when the file is gone from the media store")
    void loadMissingFile() {
        when(storageService.loadAsResource("cs_file_lost.webp", false)).thenReturn(null);

        assertThatThrownBy(() -> mediaService.load("cs_file_lost.webp", false, "image/webp"))
                .isInstanceOf(ReviewNotFoundException.class)
                .hasMessageContaining("Không tìm thấy file ảnh trên hệ thống lưu trữ");
    }

    @Test
    @DisplayName("No method holds a transaction, so no connection is kept while a file streams from S3")
    void noTransactionAroundTheFileRead() {
        for (var method : CooksnapMediaService.class.getDeclaredMethods()) {
            assertThat(method.isAnnotationPresent(Transactional.class)).as(method.getName()).isFalse();
        }
        assertThat(CooksnapMediaService.class.isAnnotationPresent(Transactional.class)).isFalse();
    }
}
