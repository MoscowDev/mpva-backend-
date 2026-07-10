package com.mpva.shared.storage;

import com.mpva.shared.exception.MpvaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "mpva.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private final Path basePath;

    public LocalStorageService(StorageProperties properties) {
        this.basePath = Paths.get(properties.getLocal().getBasePath()).toAbsolutePath();
        createBaseDir();
    }

    private void createBaseDir() {
        try {
            Files.createDirectories(basePath);
        } catch (IOException e) {
            throw new MpvaException("Cannot create local storage directory: " + basePath, "STORAGE_CONFIG_ERROR", e);
        }
    }

    @Override
    public StoredFile store(InputStream content, String originalFilename, String contentType, String folder) {
        String fileKey = folder + "/" + UUID.randomUUID() + "_" + sanitize(originalFilename);
        Path target = basePath.resolve(fileKey);
        try {
            Files.createDirectories(target.getParent());
            byte[] bytes = content.readAllBytes();
            Files.write(target, bytes);
            log.debug("Stored file locally: {}", target);
            return new StoredFile(fileKey, originalFilename, contentType, bytes.length, target.toString());
        } catch (IOException e) {
            throw new MpvaException("Local file storage failed: " + fileKey, "STORAGE_ERROR", e);
        }
    }

    @Override
    public String generatePresignedUrl(String fileKey, int expirySeconds) {
        return "/files/" + fileKey;
    }

    @Override
    public void delete(String fileKey) {
        try {
            Files.deleteIfExists(basePath.resolve(fileKey));
        } catch (IOException e) {
            log.warn("Could not delete local file: {}", fileKey, e);
        }
    }

    @Override
    public InputStream retrieve(String fileKey) {
        try {
            return Files.newInputStream(basePath.resolve(fileKey));
        } catch (IOException e) {
            throw new MpvaException("File not found: " + fileKey, "STORAGE_NOT_FOUND", e);
        }
    }

    @Override
    public boolean exists(String fileKey) {
        return Files.exists(basePath.resolve(fileKey));
    }

    private String sanitize(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
