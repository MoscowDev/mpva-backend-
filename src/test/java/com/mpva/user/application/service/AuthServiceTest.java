package com.mpva.user.application.service;

import com.mpva.user.application.dto.AuthDtos;
import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.user.domain.entity.EmailVerificationToken;
import com.mpva.user.infrastructure.persistence.*;
import com.mpva.user.mapper.UserMapper;
import com.mpva.security.JwtProperties;
import com.mpva.security.JwtService;
import com.mpva.security.Role;
import com.mpva.security.TokenBlacklistService;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.DuplicateResourceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private EmailVerificationTokenRepository emailVerificationTokenRepository;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private JwtService jwtService;
    @Mock private JwtProperties jwtProperties;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserDetailsService userDetailsService;
    @Mock private TokenBlacklistService tokenBlacklistService;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(
                userRepository, refreshTokenRepository, emailVerificationTokenRepository, passwordResetTokenRepository,
                jwtService, jwtProperties, authenticationManager, passwordEncoder, userDetailsService,
                tokenBlacklistService, eventPublisher, userMapper
        );
    }

    @Test
    void testRegisterSuccess() {
        // Arrange
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
                "test@mpva.ng",
                "+2348012345678",
                "StrongPassword123!",
                "John",
                "Doe",
                "PROPERTY_OWNER"
        );

        when(userRepository.existsByEmailAndDeletedFalse(request.email())).thenReturn(false);
        when(userRepository.existsByPhoneNumberAndDeletedFalse(request.phoneNumber())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashedPassword");
        
        User savedUser = User.register(
                request.email(), request.phoneNumber(), "hashedPassword",
                request.firstName(), request.lastName(), Role.PROPERTY_OWNER
        );
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        UserResponse responseDto = new UserResponse(
                "user-id-123", request.email(), "John Doe", request.phoneNumber(),
                UserStatus.PENDING_VERIFICATION, java.util.Set.of(Role.PROPERTY_OWNER),
                null, "John", "Doe", "John Doe",
                LocalDate.now(), "M", false, false, null, java.time.Instant.now()
        );
        when(userMapper.toResponse(any(User.class))).thenReturn(responseDto);

        // Act
        UserResponse result = authService.register(request);

        // Assert
        assertNotNull(result);
        assertEquals("test@mpva.ng", result.email());
        assertEquals("user-id-123", result.id());
        
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailVerificationTokenRepository, times(1)).save(any(EmailVerificationToken.class));
        verify(eventPublisher, times(1)).publishAll(any(User.class));
    }

    @Test
    void testRegisterDuplicateEmail() {
        // Arrange
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
                "test@mpva.ng",
                "+2348012345678",
                "StrongPassword123!",
                "John",
                "Doe",
                "PROPERTY_OWNER"
        );
        when(userRepository.existsByEmailAndDeletedFalse(request.email())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }
}
