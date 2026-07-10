package com.mpva.notifications.application.dto;

import com.mpva.notifications.domain.NotificationChannel;
import com.mpva.notifications.domain.NotificationStatus;

import java.time.Instant;

public class NotificationDtos {

    public record NotificationResponse(
            String id,
            String recipientId,
            String recipientAddress,
            NotificationChannel channel,
            NotificationStatus status,
            String subject,
            String body,
            Instant sentAt,
            String failureReason,
            int retryCount,
            Instant createdAt
    ) {}

    public record RequestNotification(
            String recipientId,
            String recipientAddress,
            NotificationChannel channel,
            String subject,
            String body,
            String templateKey,
            String referenceId
    ) {}
}
