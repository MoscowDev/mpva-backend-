package com.mpva.shared.storage;

public record StoredFile(
        String fileKey,
        String originalFilename,
        String contentType,
        long sizeBytes,
        String publicUrl
) {
}
