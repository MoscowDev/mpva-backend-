package com.mpva.user.domain.entity;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "email_verification_tokens", indexes = {
        @Index(name = "idx_evt_user_id", columnList = "user_id"),
        @Index(name = "idx_evt_token", columnList = "token", unique = true)
})
public class EmailVerificationToken extends BaseEntity {

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "token", nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used", nullable = false)
    private boolean used = false;

    @Column(name = "used_at")
    private Instant usedAt;

    protected EmailVerificationToken() {}

    public static EmailVerificationToken create(String userId) {
        EmailVerificationToken t = new EmailVerificationToken();
        t.userId = userId;
        t.token = UUID.randomUUID().toString().replace("-", "");
        t.expiresAt = Instant.now().plusSeconds(86400); // 24 hours
        return t;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return !used && !isExpired();
    }

    public void markUsed() {
        this.used = true;
        this.usedAt = Instant.now();
    }
}
