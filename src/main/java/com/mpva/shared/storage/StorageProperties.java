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

    @Getter
    @Setter
    public static class LocalConfig {
        private String basePath = "./uploads";
    }
}
