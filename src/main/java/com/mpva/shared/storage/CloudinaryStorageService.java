package com.mpva.shared.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.mpva.shared.exception.MpvaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URL;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(name = "mpva.storage.provider", havingValue = "cloudinary")
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    public CloudinaryStorageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public StoredFile store(InputStream content, String originalFilename, String contentType, String folder) {
        try {
            byte[] bytes = content.readAllBytes();
            
            // STRICT SECURITY: 'type' is set to 'authenticated' so the file is not public.
            Map uploadResult = cloudinary.uploader().upload(bytes, ObjectUtils.asMap(
                    "folder", folder,
                    "resource_type", "auto",
                    "type", "authenticated",
                    "use_filename", true,
                    "unique_filename", true
            ));
            
            String publicId = (String) uploadResult.get("public_id");
            String resourceType = (String) uploadResult.get("resource_type");
            String format = (String) uploadResult.get("format");
            
            // We append resourceType and format to publicId to regenerate URLs correctly later
            String fileKey = resourceType + ":" + format + ":" + publicId;
            
            return new StoredFile(fileKey, originalFilename, contentType, bytes.length, null);
        } catch (Exception e) {
            log.error("Cloudinary upload failed: {}", e.getMessage(), e);
            throw new MpvaException("File upload failed", "STORAGE_ERROR", e);
        }
    }

    @Override
    public String generatePresignedUrl(String fileKey, int expirySeconds) {
        try {
            String[] parts = fileKey.split(":", 3);
            String resourceType = parts.length == 3 ? parts[0] : "image";
            String format = parts.length == 3 ? parts[1] : "";
            String publicId = parts.length == 3 ? parts[2] : fileKey;
            
            long expiresAtTimestamp = (System.currentTimeMillis() / 1000L) + expirySeconds;
            
            // CORRECT METHOD DIRECTLY ON CLOUDINARY INSTANCE
            return cloudinary.privateDownload(
                    publicId, 
                    format, 
                    ObjectUtils.asMap(
                        "resource_type", resourceType,
                        "type", "authenticated",
                        "expires_at", expiresAtTimestamp
                    )
            );
        } catch (Exception e) {
            throw new MpvaException("Failed to generate expiring Cloudinary URL", "STORAGE_ERROR", e);
        }
    }

    @Override
    public void delete(String fileKey) {
        try {
            String[] parts = fileKey.split(":", 3);
            String resourceType = parts.length == 3 ? parts[0] : "image";
            String publicId = parts.length == 3 ? parts[2] : fileKey;
            
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap(
                    "resource_type", resourceType,
                    "type", "authenticated"
            ));
        } catch (Exception e) {
            log.warn("Failed to delete file from Cloudinary: {}", fileKey, e);
        }
    }

    @Override
    public InputStream retrieve(String fileKey) {
        try {
            String url = generatePresignedUrl(fileKey, 3600);
            return new URL(url).openStream();
        } catch (Exception e) {
            throw new MpvaException("Failed to retrieve file", "STORAGE_ERROR", e);
        }
    }

    @Override
    public boolean exists(String fileKey) {
        try {
            String[] parts = fileKey.split(":", 3);
            String resourceType = parts.length == 3 ? parts[0] : "image";
            String publicId = parts.length == 3 ? parts[2] : fileKey;
            
            cloudinary.api().resource(publicId, ObjectUtils.asMap(
                    "resource_type", resourceType,
                    "type", "authenticated"
            ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
