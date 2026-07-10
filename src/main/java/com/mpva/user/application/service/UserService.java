package com.mpva.user.application.service;

import com.mpva.user.application.dto.UpdateProfileRequest;
import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserProfile;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.user.mapper.UserMapper;
import com.mpva.security.Role;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserResponse findById(String id) {
        return userMapper.toResponse(getActiveUser(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('PERMISSION_USER_READ')")
    public PagedResponse<UserResponse> findAll(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAllByDeletedFalse(pageable)
                .map(userMapper::toResponse);
        return PagedResponse.from(page);
    }

    public UserResponse updateProfile(String userId, UpdateProfileRequest request) {
        User user = getActiveUser(userId);
        UserProfile profile = user.getProfile();
        if (profile == null) profile = new UserProfile();

        if (request.firstName() != null) profile.setFirstName(request.firstName());
        if (request.lastName() != null) profile.setLastName(request.lastName());
        if (request.middleName() != null) profile.setMiddleName(request.middleName());
        if (request.dateOfBirth() != null) profile.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) profile.setGender(request.gender());
        if (request.streetAddress() != null) profile.setStreetAddress(request.streetAddress());
        if (request.city() != null) profile.setCity(request.city());
        if (request.localGovernmentArea() != null) profile.setLocalGovernmentArea(request.localGovernmentArea());
        if (request.state() != null) profile.setState(request.state());

        user.updateProfile(profile);
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public UserResponse suspendUser(String userId, String reason) {
        User user = getActiveUser(userId);
        user.suspend(reason);
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public UserResponse reactivateUser(String userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.reactivate();
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasAuthority('PERMISSION_ROLE_MANAGE')")
    public UserResponse assignRole(String userId, Role role) {
        User user = getActiveUser(userId);
        user.assignRole(role);
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasAuthority('PERMISSION_ROLE_MANAGE')")
    public UserResponse removeRole(String userId, Role role) {
        User user = getActiveUser(userId);
        user.removeRole(role);
        return userMapper.toResponse(userRepository.save(user));
    }

    @PreAuthorize("hasAuthority('PERMISSION_USER_DELETE')")
    public void deleteUser(String userId, String deletedBy) {
        User user = getActiveUser(userId);
        user.softDelete(deletedBy);
        userRepository.save(user);
        log.info("User {} soft-deleted by {}", userId, deletedBy);
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return userMapper.toResponse(user);
    }

    public UserResponse updateProfileByEmail(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return updateProfile(user.getId(), request);
    }

    private User getActiveUser(String userId) {
        return userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
