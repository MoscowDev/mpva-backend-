package com.mpva.administration.domain.aggregate;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "platform_configs", indexes = {
        @Index(name = "idx_config_key", columnList = "config_key", unique = true),
        @Index(name = "idx_config_category", columnList = "category")
})
public class PlatformConfig extends BaseEntity {

    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    @Column(name = "config_value", nullable = false, columnDefinition = "TEXT")
    private String configValue;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "category", length = 50)
    private String category;

    protected PlatformConfig() {}

    public static PlatformConfig create(String configKey, String configValue, String description, String category) {
        PlatformConfig config = new PlatformConfig();
        config.configKey = configKey.trim();
        config.configValue = configValue;
        config.description = description;
        config.category = category;
        return config;
    }

    public void updateValue(String newValue) {
        this.configValue = newValue;
    }
}
