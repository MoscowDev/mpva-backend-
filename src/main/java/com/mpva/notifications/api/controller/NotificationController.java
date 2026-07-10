package com.mpva.notifications.api.controller;

import com.mpva.user.application.service.UserService;
import com.mpva.notifications.application.dto.NotificationDtos;
import com.mpva.notifications.application.service.NotificationService;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Notifications", description = "Query notification logs and delivery statuses")
@RestController
@RequestMapping("/api/v1/notifications")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @Operation(summary = "Get notification history for current user")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<NotificationDtos.NotificationResponse>>> getMyNotifications(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        
        String userId = userService.findByEmail(principal.getUsername()).id();
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PagedResponse<NotificationDtos.NotificationResponse> result = 
                notificationService.getRecipientNotifications(userId, PageRequest.of(page, size, sort));
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Get specific notification detail (admin or recipient)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_NOTIFICATION_MANAGE') or authentication.name != null")
    public ResponseEntity<ApiResponse<NotificationDtos.NotificationResponse>> getNotification(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getNotification(id)));
    }
}
