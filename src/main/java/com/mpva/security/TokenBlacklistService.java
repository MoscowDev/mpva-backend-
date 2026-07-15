package com.mpva.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
public class TokenBlacklistService {

    private static final String BLACKLIST_PREFIX = "mpva:token:blacklist:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtService jwtService;

    public TokenBlacklistService(RedisTemplate<String, Object> redisTemplate, JwtService jwtService) {
        this.redisTemplate = redisTemplate;
        this.jwtService = jwtService;
    }

    public void blacklist(String token) {
        try {
            Instant expiration = jwtService.extractExpiration(token);
            Duration ttl = Duration.between(Instant.now(), expiration);
            if (!ttl.isNegative()) {
                redisTemplate.opsForValue().set(BLACKLIST_PREFIX + token, "blacklisted", ttl);
                log.debug("Token blacklisted for {} seconds", ttl.getSeconds());
            }
        } catch (Exception e) {
            log.warn("Could not blacklist token: {}", e.getMessage());
        }
    }

    public boolean isBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + token));
        } catch (Exception e) {
            log.warn("Could not check token blacklist (Redis may be down): {}", e.getMessage());
            return false;
        }
    }
}
