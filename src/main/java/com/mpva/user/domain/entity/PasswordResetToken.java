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
@Table(name = "password_reset_tokens", indexes = {
        @Index(name = "idx_prt_user_id", columnList = "user_id"),
        @Index(name = "idx_prt_token", columnList = "token", unique = true)
})
public class PasswordResetToken extends BaseEntity {

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "token", nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used", nullable = false)
    private boolean used = false;

    protected PasswordResetToken() {}

    public static PasswordResetToken create(String userId) {
        PasswordResetToken t = new PasswordResetToken();
        t.userId = userId;
        t.token = UUID.randomUUID().toString().replace("-", "");
        t.expiresAt = Instant.now().plusSeconds(3600); // 1 hour
        return t;
    }

    public boolean isValid() {
        return !used && Instant.now().isBefore(expiresAt);
    }

    public void markUsed() {
        this.used = true;
    }
}
