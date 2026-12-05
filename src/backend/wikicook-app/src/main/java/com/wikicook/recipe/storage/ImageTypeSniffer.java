package com.wikicook.recipe.storage;

import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * The real image type from the first bytes (NFR-003, research R7): JPEG {@code FF D8 FF}, PNG
 * {@code 89 50 4E 47 0D 0A 1A 0A}, WebP {@code RIFF????WEBP}. The file name and the declared content type are ignored.
 */
@Component
public class ImageTypeSniffer {

    private static final int[] JPEG = {0xFF, 0xD8, 0xFF};
    private static final int[] PNG = {0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int[] RIFF = {'R', 'I', 'F', 'F'};
    private static final int[] WEBP = {'W', 'E', 'B', 'P'};

    /** Needs at least the first 12 bytes for WebP; fewer bytes can only match JPEG or PNG. */
    public Optional<ImageType> sniff(byte[] head) {
        if (head == null) {
            return Optional.empty();
        }
        if (startsWith(head, 0, JPEG)) {
            return Optional.of(ImageType.JPEG);
        }
        if (startsWith(head, 0, PNG)) {
            return Optional.of(ImageType.PNG);
        }
        if (startsWith(head, 0, RIFF) && startsWith(head, 8, WEBP)) {
            return Optional.of(ImageType.WEBP);
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] bytes, int offset, int[] magic) {
        if (bytes.length < offset + magic.length) {
            return false;
        }
        for (int i = 0; i < magic.length; i++) {
            if ((bytes[offset + i] & 0xFF) != magic[i]) {
                return false;
            }
        }
        return true;
    }
}
