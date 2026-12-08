package com.wikicook.recipe.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/** Files under {@code wikicook.media.dir} (the {@code media} Docker volume, default a temp folder). */
@Component
public class LocalMediaStorage implements MediaStorage {

    private static final Logger log = LoggerFactory.getLogger(LocalMediaStorage.class);

    private final Path dir;

    public LocalMediaStorage(@Value("${wikicook.media.dir}") Path dir) {
        this.dir = dir.toAbsolutePath().normalize();
    }

    @Override
    public String store(byte[] bytes, ImageType type) {
        String key = UUID.randomUUID() + "." + type.extension();
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(key), bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store the image", e);
        }
        return key;
    }

    @Override
    public Optional<Resource> load(String key) {
        if (key == null || !KEY.matcher(key).matches()) {
            return Optional.empty();
        }
        Path file = dir.resolve(key);
        return Files.isRegularFile(file) ? Optional.of(new FileSystemResource(file)) : Optional.empty();
    }

    @Override
    public void delete(String key) {
        if (key == null || !KEY.matcher(key).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(dir.resolve(key));
        } catch (IOException e) {
            log.warn("Could not delete media file {}", key, e);
        }
    }
}
