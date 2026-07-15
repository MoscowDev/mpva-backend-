package com.mpva.user.api.controller;

import com.mpva.user.application.dto.UpdateProfileRequest;
import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.application.service.UserService;
import com.mpva.security.Role;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "User profile and admin user management")
@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;
    private final com.mpva.user.application.service.AuthService authService;

    public UserController(UserService userService, com.mpva.user.application.service.AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @Operation(summary = "Create staff account (admin)")
    @PostMapping
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public ResponseEntity<ApiResponse<String>> createStaff(
            @Valid @RequestBody com.mpva.user.application.dto.CreateStaffRequest request) {
        String tempPassword = authService.createStaff(request);
        return ResponseEntity.ok(ApiResponse.success("Staff account created successfully. Temporary password: " + tempPassword, tempPassword));
    }

    @Operation(summary = "Get current authenticated user's profile")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(@AuthenticationPrincipal UserDetails principal) {
        // Principal username is email; we resolve by email in service
        return ResponseEntity.ok(ApiResponse.success(userService.findByEmail(principal.getUsername())));
    }

    @Operation(summary = "Update current user's profile")
    @PutMapping("/me/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserResponse updated = userService.updateProfileByEmail(principal.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", updated));
    }

    @Operation(summary = "Get user by ID (admin)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_USER_READ')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(userService.findById(id)));
    }

    @Operation(summary = "List all users (admin)")
    @GetMapping
    @PreAuthorize("hasAuthority('PERMISSION_USER_READ')")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PagedResponse<UserResponse> users = userService.findAll(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @Operation(summary = "Assign a role to a user")
    @PostMapping("/{id}/roles/{role}")
    @PreAuthorize("hasAuthority('PERMISSION_ROLE_MANAGE')")
    public ResponseEntity<ApiResponse<UserResponse>> assignRole(@PathVariable String id, @PathVariable Role role) {
        return ResponseEntity.ok(ApiResponse.success("Role assigned", userService.assignRole(id, role)));
    }

    @Operation(summary = "Remove a role from a user")
    @DeleteMapping("/{id}/roles/{role}")
    @PreAuthorize("hasAuthority('PERMISSION_ROLE_MANAGE')")
    public ResponseEntity<ApiResponse<UserResponse>> removeRole(@PathVariable String id, @PathVariable Role role) {
        return ResponseEntity.ok(ApiResponse.success("Role removed", userService.removeRole(id, role)));
    }

    @Operation(summary = "Suspend a user account")
    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public ResponseEntity<ApiResponse<UserResponse>> suspendUser(@PathVariable String id,
                                                                  @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success("User suspended", userService.suspendUser(id, reason)));
    }

    @Operation(summary = "Reactivate a suspended user")
    @PostMapping("/{id}/reactivate")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_USER_MANAGEMENT')")
    public ResponseEntity<ApiResponse<UserResponse>> reactivateUser(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("User reactivated", userService.reactivateUser(id)));
    }

    @Operation(summary = "Soft-delete a user (admin)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_USER_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id,
                                                         @AuthenticationPrincipal UserDetails principal) {
        userService.deleteUser(id, principal.getUsername());
        return ResponseEntity.ok(ApiResponse.noContent());
    }
}
