package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.recipe.domain.VideoPlatform;
import com.wikicook.recipe.service.VideoLinkParser.VideoLink;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Only YouTube and TikTok links, stored normalized (FR-011, research R9). */
class VideoLinkParserTest {

    private final VideoLinkParser parser = new VideoLinkParser();

    @ParameterizedTest
    @CsvSource({
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://youtube.com/watch?v=dQw4w9WgXcQ, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://m.youtube.com/watch?v=dQw4w9WgXcQ, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://www.youtube.com/watch?feature=share&v=dQw4w9WgXcQ&t=42, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://youtu.be/dQw4w9WgXcQ, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://youtu.be/dQw4w9WgXcQ?si=abc, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://www.youtube.com/shorts/dQw4w9WgXcQ, https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "  https://WWW.YouTube.com/watch?v=dQw4w9WgXcQ  , https://www.youtube.com/watch?v=dQw4w9WgXcQ"})
    void acceptsYoutube(String url, String normalized) {
        assertThat(parser.parse(url)).get().isEqualTo(new VideoLink(normalized, VideoPlatform.YOUTUBE, "dQw4w9WgXcQ"));
    }

    @ParameterizedTest
    @CsvSource({
            "https://www.tiktok.com/@bepnhaem/video/7301234567890123456, https://www.tiktok.com/@bepnhaem/video/7301234567890123456",
            "https://tiktok.com/@bep.nha_em/video/7301234567890123456?lang=vi, https://www.tiktok.com/@bep.nha_em/video/7301234567890123456",
            "https://m.tiktok.com/@bepnhaem/video/7301234567890123456, https://www.tiktok.com/@bepnhaem/video/7301234567890123456"})
    void acceptsTiktok(String url, String normalized) {
        VideoLink link = parser.parse(url).orElseThrow();
        assertThat(link.url()).isEqualTo(normalized);
        assertThat(link.platform()).isEqualTo(VideoPlatform.TIKTOK);
        assertThat(link.videoId()).isEqualTo("7301234567890123456");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "https://vimeo.com/1",
            "https://www.facebook.com/watch?v=123",
            "javascript:alert(1)",
            "http://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "http://youtu.be/dQw4w9WgXcQ",
            "https://www.youtube.com.evil.com/watch?v=dQw4w9WgXcQ",
            "https://evilyoutube.com/watch?v=dQw4w9WgXcQ",
            "https://youtu.be.evil.com/dQw4w9WgXcQ",
            "https://user@www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://www.youtube.com:8443/watch?v=dQw4w9WgXcQ",
            "https://www.youtube.com/watch?v=short",
            "https://www.youtube.com/watch",
            "https://www.youtube.com/embed/dQw4w9WgXcQ",
            "https://youtu.be/",
            "https://www.tiktok.com/@user/video/abc",
            "https://www.tiktok.com/video/7301234567890123456",
            "https://www.tiktok.com.evil.com/@user/video/7301234567890123456",
            "not a url at all",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ<script>"})
    void refusesOtherLinks(String url) {
        assertThat(parser.parse(url)).isEmpty();
    }
}
