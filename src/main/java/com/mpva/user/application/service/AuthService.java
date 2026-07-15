package com.mpva.user.application.service;

import com.mpva.user.application.dto.AuthDtos;
import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.entity.EmailVerificationToken;
import com.mpva.user.domain.entity.PasswordResetToken;
import com.mpva.user.domain.entity.RefreshToken;
import com.mpva.user.domain.policy.PasswordPolicy;
import com.mpva.user.infrastructure.persistence.*;
import com.mpva.user.mapper.UserMapper;
import com.mpva.security.JwtProperties;
import com.mpva.security.JwtService;
import com.mpva.security.Role;
import com.mpva.security.TokenBlacklistService;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.DuplicateResourceException;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.shared.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;
    private final DomainEventPublisher eventPublisher;
    private final UserMapper userMapper;
    private final PasswordPolicy passwordPolicy = new PasswordPolicy();

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       EmailVerificationTokenRepository emailVerificationTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       JwtService jwtService, JwtProperties jwtProperties,
                       AuthenticationManager authenticationManager,
                       PasswordEncoder passwordEncoder,
                       UserDetailsService userDetailsService,
                       TokenBlacklistService tokenBlacklistService,
                       DomainEventPublisher eventPublisher,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.eventPublisher = eventPublisher;
        this.userMapper = userMapper;
    }

    public UserResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmailAndDeletedFalse(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }
        if (userRepository.existsByPhoneNumberAndDeletedFalse(request.phoneNumber())) {
            throw new DuplicateResourceException("User", "phone", request.phoneNumber());
        }

        passwordPolicy.validate(request.password());

        User user = User.register(
                request.email(),
                request.phoneNumber(),
                passwordEncoder.encode(request.password()),
                request.firstName(),
                request.lastName(),
                Role.PROPERTY_OWNER
        );

        user = userRepository.save(user);
        eventPublisher.publishAll(user);

        // Send verification token
        EmailVerificationToken verificationToken = EmailVerificationToken.create(user.getId());
        emailVerificationTokenRepository.save(verificationToken);

        log.info("User registered: {}", user.getEmail());
        return userMapper.toResponse(user);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public String createStaff(com.mpva.user.application.dto.CreateStaffRequest request) {
        if (userRepository.existsByEmailAndDeletedFalse(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }
        if (userRepository.existsByPhoneNumberAndDeletedFalse(request.phoneNumber())) {
            throw new DuplicateResourceException("User", "phone", request.phoneNumber());
        }

        passwordPolicy.validate(request.password());

        User user = User.register(
                request.email(),
                request.phoneNumber(),
                passwordEncoder.encode(request.password()),
                request.firstName(),
                request.lastName(),
                request.role()
        );
        user.activate(); // Staff don't need email verification link

        userRepository.save(user);
        eventPublisher.publishAll(user);

        log.info("Staff account created: {}", user.getEmail());
        return request.password();
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request, String deviceInfo, String ipAddress) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (user.isLocked()) {
            throw new BusinessRuleViolationException("Account is temporarily locked due to multiple failed login attempts");
        }

        user.recordSuccessfulLogin();
        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

        String accessToken = jwtService.generateAccessToken(userDetails);
        String rawRefreshToken = jwtService.generateRefreshToken(user.getEmail());

        RefreshToken refreshToken = RefreshToken.create(
                user.getId(), rawRefreshToken,
                Instant.now().plusSeconds(jwtProperties.getRefreshTokenExpiration()),
                deviceInfo, ipAddress
        );
        refreshTokenRepository.save(refreshToken);

        return AuthDtos.TokenResponse.of(accessToken, rawRefreshToken,
                jwtProperties.getAccessTokenExpiration(), jwtProperties.getRefreshTokenExpiration(), userMapper.toResponse(user));
    }

    public AuthDtos.TokenResponse refresh(AuthDtos.RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!stored.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        User user = userRepository.findByIdAndDeletedFalse(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Rotate: revoke old, issue new
        stored.revoke();
        refreshTokenRepository.save(stored);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String newAccessToken = jwtService.generateAccessToken(userDetails);
        String newRefreshTokenStr = jwtService.generateRefreshToken(user.getEmail());

        RefreshToken newRefreshToken = RefreshToken.create(
                user.getId(), newRefreshTokenStr,
                Instant.now().plusSeconds(jwtProperties.getRefreshTokenExpiration()),
                stored.getDeviceInfo(), stored.getIpAddress()
        );
        refreshTokenRepository.save(newRefreshToken);

        return AuthDtos.TokenResponse.of(newAccessToken, newRefreshTokenStr,
                jwtProperties.getAccessTokenExpiration(), jwtProperties.getRefreshTokenExpiration(), userMapper.toResponse(user));
    }

    public void logout(String accessToken) {
        tokenBlacklistService.blacklist(accessToken);
        try {
            String email = jwtService.extractSubject(accessToken);
            userRepository.findByEmailAndDeletedFalse(email).ifPresent(user ->
                    refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now())
            );
        } catch (Exception e) {
            log.warn("Could not extract subject during logout (likely expired token): {}", e.getMessage());
        }
    }

    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = emailVerificationTokenRepository
                .findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new BusinessRuleViolationException("Invalid or expired verification token"));

        if (!verificationToken.isValid()) {
            throw new BusinessRuleViolationException("Verification token has expired. Please request a new one.");
        }

        User user = userRepository.findByIdAndDeletedFalse(verificationToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", verificationToken.getUserId()));

        user.activate();
        verificationToken.markUsed();

        userRepository.save(user);
        emailVerificationTokenRepository.save(verificationToken);
        eventPublisher.publishAll(user);
    }

    public void forgotPassword(AuthDtos.ForgotPasswordRequest request) {
        userRepository.findByEmailAndDeletedFalse(request.email()).ifPresent(user -> {
            PasswordResetToken resetToken = PasswordResetToken.create(user.getId());
            passwordResetTokenRepository.save(resetToken);
            // Event triggers notification module
            log.info("Password reset token created for user: {}", user.getEmail());
        });
        // Always returns success to prevent user enumeration
    }

    public void resetPassword(AuthDtos.ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenAndUsedFalse(request.token())
                .orElseThrow(() -> new BusinessRuleViolationException("Invalid or expired reset token"));

        if (!resetToken.isValid()) {
            throw new BusinessRuleViolationException("Password reset token has expired");
        }

        User user = userRepository.findByIdAndDeletedFalse(resetToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", resetToken.getUserId()));

        passwordPolicy.validate(request.newPassword());
        user.updatePassword(passwordEncoder.encode(request.newPassword()));
        resetToken.markUsed();

        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);

        // Revoke all existing refresh tokens for security
        refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
    }
}
