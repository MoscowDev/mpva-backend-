package com.mpva.shared.storage;

import java.io.InputStream;

public interface StorageService {

    StoredFile store(InputStream content, String originalFilename, String contentType, String folder);

    String generatePresignedUrl(String fileKey, int expirySeconds);

    void delete(String fileKey);

    InputStream retrieve(String fileKey);

    boolean exists(String fileKey);
}
