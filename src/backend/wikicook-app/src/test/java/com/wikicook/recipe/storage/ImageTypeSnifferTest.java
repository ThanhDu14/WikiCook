package com.wikicook.recipe.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** The real type of an upload comes from its first bytes, never from the name (NFR-003, research R7). */
class ImageTypeSnifferTest {

    private final ImageTypeSniffer sniffer = new ImageTypeSniffer();

    static byte[] bytes(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return bytes;
    }

    static byte[] withPadding(byte[] head) {
        byte[] padded = new byte[head.length + 16];
        System.arraycopy(head, 0, padded, 0, head.length);
        return padded;
    }

    static byte[] webp() {
        byte[] riff = "RIFF".getBytes(StandardCharsets.US_ASCII);
        byte[] webp = "WEBP".getBytes(StandardCharsets.US_ASCII);
        byte[] bytes = new byte[16];
        System.arraycopy(riff, 0, bytes, 0, 4);
        bytes[4] = 0x24;
        System.arraycopy(webp, 0, bytes, 8, 4);
        return bytes;
    }

    @Test
    void jpeg() {
        assertThat(sniffer.sniff(withPadding(bytes(0xFF, 0xD8, 0xFF, 0xE0)))).contains(ImageType.JPEG);
        assertThat(ImageType.JPEG.extension()).isEqualTo("jpg");
        assertThat(ImageType.JPEG.contentType()).isEqualTo("image/jpeg");
    }

    @Test
    void png() {
        assertThat(sniffer.sniff(withPadding(bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))))
                .contains(ImageType.PNG);
        assertThat(ImageType.PNG.extension()).isEqualTo("png");
    }

    @Test
    void webpNeedsRiffAndWebpMarkers() {
        assertThat(sniffer.sniff(webp())).contains(ImageType.WEBP);
        assertThat(ImageType.WEBP.contentType()).isEqualTo("image/webp");
        byte[] wave = webp();
        System.arraycopy("WAVE".getBytes(StandardCharsets.US_ASCII), 0, wave, 8, 4);
        assertThat(sniffer.sniff(wave)).isEmpty();
    }

    @Test
    void textNamedJpgIsRefused() {
        assertThat(sniffer.sniff("Đây không phải ảnh .jpg".getBytes(StandardCharsets.UTF_8))).isEmpty();
    }

    @Test
    void otherOrTruncatedFilesAreRefused() {
        assertThat(sniffer.sniff(withPadding("GIF89a".getBytes(StandardCharsets.US_ASCII)))).isEmpty();
        assertThat(sniffer.sniff(bytes(0xFF, 0xD8))).isEmpty();
        assertThat(sniffer.sniff(bytes(0x89, 0x50, 0x4E, 0x47))).isEmpty();
        assertThat(sniffer.sniff("RIFF".getBytes(StandardCharsets.US_ASCII))).isEmpty();
        assertThat(sniffer.sniff(new byte[0])).isEmpty();
        assertThat(sniffer.sniff(null)).isEmpty();
    }

    @Test
    void typeFromStorageKey() {
        assertThat(ImageType.fromExtension("jpg")).contains(ImageType.JPEG);
        assertThat(ImageType.fromExtension("webp")).contains(ImageType.WEBP);
        assertThat(ImageType.fromExtension("gif")).isEmpty();
    }
}
