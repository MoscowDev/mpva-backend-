package com.mpva.user.infrastructure;

import com.mpva.user.infrastructure.persistence.RefreshTokenRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
public class TokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;

    public TokenCleanupJob(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Scheduled(cron = "0 0 2 * * *") // daily at 2am
    @Transactional
    public void cleanupExpiredTokens() {
        int deleted = refreshTokenRepository.deleteExpiredTokens(Instant.now().minusSeconds(3600));
        log.info("[TOKEN CLEANUP] Removed {} expired refresh tokens", deleted);
    }
}
