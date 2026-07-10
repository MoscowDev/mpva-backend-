package com.mpva.administration.infrastructure.persistence;

import com.mpva.administration.domain.aggregate.PlatformConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlatformConfigRepository extends JpaRepository<PlatformConfig, String> {

    Optional<PlatformConfig> findByConfigKey(String configKey);
}
