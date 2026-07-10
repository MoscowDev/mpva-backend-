package com.mpva.user.domain.aggregate;

import com.mpva.user.domain.event.UserRegisteredEvent;
import com.mpva.user.domain.event.UserStatusChangedEvent;
import com.mpva.user.domain.event.UserRoleChangedEvent;
import com.mpva.security.Role;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "users", indexes = {
        @Index(name = "idx_users_email", columnList = "email", unique = true),
        @Index(name = "idx_users_phone", columnList = "phone_number"),
        @Index(name = "idx_users_status", columnList = "status"),
        @Index(name = "idx_users_deleted", columnList = "deleted")
})
public class User extends AggregateRoot {

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "name")
    private String name;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private UserStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50)
    private Set<Role> roles = new HashSet<>();

    @Embedded
    private UserProfile profile;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified = false;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    protected User() {}

    // ── Factory ──────────────────────────────────────────────────────────────

    public static User register(String email, String phoneNumber, String passwordHash,
                                 String firstName, String lastName, Role initialRole) {
        User user = new User();
        user.email = email.toLowerCase().trim();
        user.phoneNumber = phoneNumber;
        user.password = passwordHash;
        user.name = firstName + " " + lastName;
        if (initialRole == Role.PROPERTY_OWNER) {
            user.role = UserRole.SELLER;
        } else if (initialRole == Role.ADMINISTRATOR) {
            user.role = UserRole.ADMIN;
        } else {
            user.role = UserRole.BUYER;
        }
        user.status = UserStatus.PENDING_VERIFICATION;
        user.roles = new HashSet<>(Set.of(initialRole));
        user.profile = new UserProfile();
        user.profile.setFirstName(firstName);
        user.profile.setLastName(lastName);

        user.registerEvent(new UserRegisteredEvent(user.getId(), user.email, user.profile.getFullName()));
        return user;
    }

    // ── Business Behaviour ───────────────────────────────────────────────────

    public void activate() {
        if (this.status == UserStatus.ACTIVE) return;
        this.status = UserStatus.ACTIVE;
        this.emailVerified = true;
        registerEvent(new UserStatusChangedEvent(getId(), UserStatus.PENDING_VERIFICATION, UserStatus.ACTIVE));
    }

    public void suspend(String reason) {
        if (this.status == UserStatus.DEACTIVATED) {
            throw new BusinessRuleViolationException("Cannot suspend a deactivated account");
        }
        this.status = UserStatus.SUSPENDED;
        registerEvent(new UserStatusChangedEvent(getId(), UserStatus.ACTIVE, UserStatus.SUSPENDED));
    }

    public void deactivate() {
        this.status = UserStatus.DEACTIVATED;
        registerEvent(new UserStatusChangedEvent(getId(), this.status, UserStatus.DEACTIVATED));
    }

    public void reactivate() {
        if (this.status != UserStatus.SUSPENDED) {
            throw new BusinessRuleViolationException("Only suspended accounts can be reactivated");
        }
        this.status = UserStatus.ACTIVE;
        registerEvent(new UserStatusChangedEvent(getId(), UserStatus.SUSPENDED, UserStatus.ACTIVE));
    }

    public void assignRole(Role role) {
        if (!this.roles.contains(role)) {
            this.roles.add(role);
            registerEvent(new UserRoleChangedEvent(getId(), role, true));
        }
    }

    public void removeRole(Role role) {
        if (this.roles.size() <= 1) {
            throw new BusinessRuleViolationException("User must have at least one role");
        }
        this.roles.remove(role);
        registerEvent(new UserRoleChangedEvent(getId(), role, false));
    }

    public void recordSuccessfulLogin() {
        this.lastLoginAt = Instant.now();
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
    }

    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.lockedUntil = Instant.now().plusSeconds(1800); // 30 min lockout
        }
    }

    public boolean isLocked() {
        return lockedUntil != null && Instant.now().isBefore(lockedUntil);
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public void updateProfile(UserProfile newProfile) {
        this.profile = newProfile;
        if (newProfile != null) {
            this.name = newProfile.getFullName();
        }
    }

    public void updateProfile(String name) {
        this.name = name;
    }

    public void updatePassword(String newPasswordHash) {
        this.password = newPasswordHash;
    }

    public void register() {
        registerEvent(new UserRegisteredEvent(getId(), email, name));
    }

    public void login() {
        recordSuccessfulLogin();
    }

    public void verifyPhone() {
        this.phoneVerified = true;
    }

    public String getPasswordHash() {
        return this.password;
    }
}
