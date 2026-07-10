package com.mpva.shared.storage;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mpva.storage")
public class StorageProperties {

    private String provider = "local";
    private LocalConfig local = new LocalConfig();
    private S3Config s3 = new S3Config();

    @Getter
    @Setter
    public static class LocalConfig {
        private String basePath = "./uploads";
    }

    @Getter
    @Setter
    public static class S3Config {
        private String bucketName;
        private String region;
        private String accessKey;
        private String secretKey;
        private int presignedUrlExpiry = 3600;
        private List<String> allowedContentTypes;
        private int maxFileSizeMb = 10;
    }
}
