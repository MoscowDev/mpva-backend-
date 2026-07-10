package com.mpva.shared.storage;

import com.mpva.shared.exception.MpvaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "mpva.storage.provider", havingValue = "s3")
public class S3StorageService implements StorageService {

    private final S3Client s3Client;
    private final S3Presigner presigner;
    private final StorageProperties properties;

    public S3StorageService(S3Client s3Client, S3Presigner presigner, StorageProperties properties) {
        this.s3Client = s3Client;
        this.presigner = presigner;
        this.properties = properties;
    }

    @Override
    public StoredFile store(InputStream content, String originalFilename, String contentType, String folder) {
        String fileKey = folder + "/" + UUID.randomUUID() + "/" + sanitize(originalFilename);
        try {
            byte[] bytes = content.readAllBytes();
            s3Client.putObject(PutObjectRequest.builder()
                    .bucket(properties.getS3().getBucketName())
                    .key(fileKey)
                    .contentType(contentType)
                    .contentLength((long) bytes.length)
                    .build(), RequestBody.fromBytes(bytes));
            return new StoredFile(fileKey, originalFilename, contentType, bytes.length, null);
        } catch (Exception e) {
            log.error("S3 upload failed for key {}: {}", fileKey, e.getMessage(), e);
            throw new MpvaException("File upload failed", "STORAGE_ERROR", e);
        }
    }

    @Override
    public String generatePresignedUrl(String fileKey, int expirySeconds) {
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(expirySeconds))
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(properties.getS3().getBucketName())
                        .key(fileKey)
                        .build())
                .build();
        return presigner.presignGetObject(request).url().toString();
    }

    @Override
    public void delete(String fileKey) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(properties.getS3().getBucketName())
                .key(fileKey)
                .build());
    }

    @Override
    public InputStream retrieve(String fileKey) {
        return s3Client.getObject(GetObjectRequest.builder()
                .bucket(properties.getS3().getBucketName())
                .key(fileKey)
                .build());
    }

    @Override
    public boolean exists(String fileKey) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(properties.getS3().getBucketName())
                    .key(fileKey)
                    .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    private String sanitize(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
