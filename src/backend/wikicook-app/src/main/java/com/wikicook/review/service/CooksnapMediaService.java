package com.wikicook.review.service;

import com.wikicook.review.domain.ReviewStatus;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.repository.CooksnapRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Serves Cooksnap files through the backend (when no CDN is configured). The two steps are apart on purpose: the
 * visibility check is one short query whose connection goes back to the pool at once, and the file is read from the
 * media store (up to 5 MB from S3) with no transaction and no connection held. The controller answers
 * {@code 304 Not Modified} between the two, so a cached photo is never downloaded from S3 at all.
 */
@Service
public class CooksnapMediaService {

    private final CooksnapRepository cooksnapRepository;
    private final StorageService storageService;

    public CooksnapMediaService(CooksnapRepository cooksnapRepository, StorageService storageService) {
        this.cooksnapRepository = cooksnapRepository;
        this.storageService = storageService;
    }

    public record MediaResult(
            Resource resource,
            String contentType,
            long contentLength
    ) {}

    /**
     * The content type of a Cooksnap anyone may see. Security gate: both the Cooksnap and its review must be VISIBLE,
     * otherwise it reads as not found.
     */
    public String visibleContentType(String storageKey) {
        return cooksnapRepository.findContentTypeByStorageKeyWhenBoth(storageKey, ReviewStatus.VISIBLE)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));
    }

    /** Reads the file of a Cooksnap already checked by {@link #visibleContentType(String)}. */
    public MediaResult load(String storageKey, boolean thumbnail, String contentType) {
        Resource resource = storageService.loadAsResource(storageKey, thumbnail);
        if (resource == null || !resource.exists()) {
            throw new ReviewNotFoundException("Không tìm thấy file ảnh trên hệ thống lưu trữ");
        }
        try {
            return new MediaResult(resource, contentType, resource.contentLength());
        } catch (Exception e) {
            return new MediaResult(resource, contentType, -1L);
        }
    }
}
