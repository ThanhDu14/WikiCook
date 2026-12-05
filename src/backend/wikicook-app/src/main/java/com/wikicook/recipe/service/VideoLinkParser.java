package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.VideoPlatform;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Accepts only YouTube ({@code watch?v=}, {@code youtu.be/}, {@code shorts/}) and TikTok
 * ({@code @user/video/<digits>}) links over https, and returns them normalized (FR-011, research R9). Hosts are
 * compared exactly, so look-alikes such as {@code youtube.com.evil.com} are refused. No call to the platforms.
 */
@Component
public class VideoLinkParser {

    private static final int MAX_LENGTH = 500;
    private static final Set<String> YOUTUBE_HOSTS = Set.of("youtube.com", "www.youtube.com", "m.youtube.com");
    private static final Set<String> TIKTOK_HOSTS = Set.of("tiktok.com", "www.tiktok.com", "m.tiktok.com");
    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern YOUTU_BE_PATH = Pattern.compile("/([A-Za-z0-9_-]{11})/?");
    private static final Pattern SHORTS_PATH = Pattern.compile("/shorts/([A-Za-z0-9_-]{11})/?");
    private static final Pattern TIKTOK_PATH = Pattern.compile("/@([A-Za-z0-9._]{1,64})/video/(\\d{1,25})/?");

    /** {@code url} is what is stored in {@code recipes.video_url}. */
    public record VideoLink(String url, VideoPlatform platform, String videoId) {
    }

    public Optional<VideoLink> parse(String text) {
        if (text == null || text.isBlank() || text.length() > MAX_LENGTH) {
            return Optional.empty();
        }
        URI uri;
        try {
            uri = new URI(text.strip());
        } catch (URISyntaxException e) {
            return Optional.empty();
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getRawUserInfo() != null
                || uri.getPort() != -1) {
            return Optional.empty();
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String path = uri.getPath() == null ? "" : uri.getPath();
        if (YOUTUBE_HOSTS.contains(host)) {
            return youtube(path, uri.getRawQuery());
        }
        if (host.equals("youtu.be")) {
            return match(YOUTU_BE_PATH, path).map(VideoLinkParser::youtubeLink);
        }
        if (TIKTOK_HOSTS.contains(host)) {
            Matcher tiktok = TIKTOK_PATH.matcher(path);
            if (tiktok.matches()) {
                String url = "https://www.tiktok.com/@" + tiktok.group(1) + "/video/" + tiktok.group(2);
                return Optional.of(new VideoLink(url, VideoPlatform.TIKTOK, tiktok.group(2)));
            }
        }
        return Optional.empty();
    }

    private static Optional<VideoLink> youtube(String path, String query) {
        if (path.equals("/watch") || path.equals("/watch/")) {
            return queryParameter(query, "v").filter(id -> YOUTUBE_ID.matcher(id).matches())
                    .map(VideoLinkParser::youtubeLink);
        }
        return match(SHORTS_PATH, path).map(VideoLinkParser::youtubeLink);
    }

    private static VideoLink youtubeLink(String id) {
        return new VideoLink("https://www.youtube.com/watch?v=" + id, VideoPlatform.YOUTUBE, id);
    }

    private static Optional<String> match(Pattern pattern, String path) {
        Matcher matcher = pattern.matcher(path);
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    private static Optional<String> queryParameter(String query, String name) {
        if (query == null) {
            return Optional.empty();
        }
        for (String pair : query.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0 && pair.substring(0, equals).equals(name)) {
                return Optional.of(pair.substring(equals + 1));
            }
        }
        return Optional.empty();
    }
}
