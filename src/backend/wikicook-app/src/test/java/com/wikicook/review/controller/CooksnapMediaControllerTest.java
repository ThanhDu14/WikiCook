package com.wikicook.review.controller;

import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.service.CooksnapMediaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CooksnapMediaController.class)
@Import(ReviewExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class CooksnapMediaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CooksnapMediaService mediaService;

    @Test
    @DisplayName("GET /api/v1/media/cooksnaps/{storageKey} streams binary image with Cache-Control and ETag")
    void testGetCooksnapMediaSuccess() throws Exception {
        String key = "cs_105_12_abc123.webp";
        byte[] bytes = new byte[]{1, 2, 3, 4, 5};
        Resource resource = new ByteArrayResource(bytes);

        when(mediaService.visibleContentType(key)).thenReturn("image/webp");
        when(mediaService.load(eq(key), eq(false), eq("image/webp")))
                .thenReturn(new CooksnapMediaService.MediaResult(resource, "image/webp", bytes.length));

        mockMvc.perform(get("/api/v1/media/cooksnaps/{storageKey}", key))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("max-age=3600")))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("must-revalidate")))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("public")))
                .andExpect(header().exists("ETag"));
    }

    @Test
    @DisplayName("GET /api/v1/media/cooksnaps/{storageKey} returns 304 when ETag matches, without reading the file")
    void testConditionalGet304() throws Exception {
        String key = "cs_105_12_abc123.webp";
        String expectedEtag = "\"cs_105_12_abc123.webp-full\"";

        when(mediaService.visibleContentType(key)).thenReturn("image/webp");

        mockMvc.perform(get("/api/v1/media/cooksnaps/{storageKey}", key)
                        .header("If-None-Match", expectedEtag))
                .andExpect(status().isNotModified())
                .andExpect(header().string("ETag", expectedEtag));
        verify(mediaService, never()).load(any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("A hidden Cooksnap is a 404 even for a client holding its ETag")
    void testHiddenWithCachedEtagIs404() throws Exception {
        String key = "cs_105_12_abc123.webp";
        when(mediaService.visibleContentType(key)).thenThrow(new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));

        mockMvc.perform(get("/api/v1/media/cooksnaps/{storageKey}", key)
                        .header("If-None-Match", "\"cs_105_12_abc123.webp-full\""))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/media/cooksnaps/{storageKey} returns 404 when media is HIDDEN or missing")
    void testGetMediaNotFound() throws Exception {
        String key = "cs_missing.webp";
        when(mediaService.visibleContentType(key))
                .thenThrow(new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));

        mockMvc.perform(get("/api/v1/media/cooksnaps/{storageKey}", key))
                .andExpect(status().isNotFound());
    }
}
