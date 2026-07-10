package com.mpva.notifications.mapper;

import com.mpva.notifications.application.dto.NotificationDtos;
import com.mpva.notifications.domain.Notification;
import com.mpva.notifications.domain.NotificationChannel;
import com.mpva.notifications.domain.NotificationStatus;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class NotificationMapperImpl implements NotificationMapper {

    @Override
    public NotificationDtos.NotificationResponse toResponse(Notification notification) {
        if ( notification == null ) {
            return null;
        }

        String id = null;
        String recipientId = null;
        String recipientAddress = null;
        NotificationChannel channel = null;
        NotificationStatus status = null;
        String subject = null;
        String body = null;
        Instant sentAt = null;
        String failureReason = null;
        int retryCount = 0;
        Instant createdAt = null;

        id = notification.getId();
        recipientId = notification.getRecipientId();
        recipientAddress = notification.getRecipientAddress();
        channel = notification.getChannel();
        status = notification.getStatus();
        subject = notification.getSubject();
        body = notification.getBody();
        sentAt = notification.getSentAt();
        failureReason = notification.getFailureReason();
        retryCount = notification.getRetryCount();
        createdAt = notification.getCreatedAt();

        NotificationDtos.NotificationResponse notificationResponse = new NotificationDtos.NotificationResponse( id, recipientId, recipientAddress, channel, status, subject, body, sentAt, failureReason, retryCount, createdAt );

        return notificationResponse;
    }
}
