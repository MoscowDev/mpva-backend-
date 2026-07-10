package com.mpva.notifications.application.service;

import com.mpva.notifications.application.dto.NotificationDtos;
import com.mpva.notifications.domain.Notification;
import com.mpva.notifications.domain.NotificationChannel;
import com.mpva.notifications.domain.NotificationStatus;
import com.mpva.notifications.infrastructure.NotificationRepository;
import com.mpva.notifications.mapper.NotificationMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.exception.ResourceNotFoundException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final JavaMailSender mailSender;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationMapper notificationMapper,
                               @Autowired(required = false) JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
        this.mailSender = mailSender;
    }

    public NotificationDtos.NotificationResponse sendNotification(NotificationDtos.RequestNotification request) {
        Notification notification = Notification.create(
                request.recipientId(),
                request.recipientAddress(),
                request.channel(),
                request.subject(),
                request.body(),
                request.templateKey(),
                request.referenceId()
        );

        notification = notificationRepository.save(notification);
        dispatch(notification);
        return notificationMapper.toResponse(notification);
    }

    @Async
    public void sendNotificationAsync(NotificationDtos.RequestNotification request) {
        sendNotification(request);
    }

    @Transactional(readOnly = true)
    public PagedResponse<NotificationDtos.NotificationResponse> getRecipientNotifications(String recipientId, Pageable pageable) {
        Page<NotificationDtos.NotificationResponse> page = notificationRepository
                .findAllByRecipientIdOrderByCreatedAtDesc(recipientId, pageable)
                .map(notificationMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public NotificationDtos.NotificationResponse getNotification(String id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
        return notificationMapper.toResponse(n);
    }

    @Scheduled(fixedDelay = 60000) // retry every minute
    public void retryFailedNotifications() {
        List<Notification> failed = notificationRepository.findRetryable();
        if (failed.isEmpty()) return;

        log.info("[NOTIFICATION] Retrying {} failed notifications", failed.size());
        for (Notification n : failed) {
            dispatch(n);
        }
    }

    public String compileTemplate(String templateKey, Map<String, String> variables) {
        String template = getTemplate(templateKey);
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            template = template.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return template;
    }

    private void dispatch(Notification notification) {
        try {
            if (notification.getChannel() == NotificationChannel.EMAIL) {
                sendEmail(notification.getRecipientAddress(), notification.getSubject(), notification.getBody());
            } else if (notification.getChannel() == NotificationChannel.SMS) {
                sendSms(notification.getRecipientAddress(), notification.getBody());
            } else {
                sendPush(notification.getRecipientAddress(), notification.getSubject(), notification.getBody());
            }
            notification.markSent();
        } catch (Exception e) {
            log.error("[NOTIFICATION] Failed to send notification {}: {}", notification.getId(), e.getMessage());
            notification.markFailed(e.getMessage());
        }
        notificationRepository.save(notification);
    }

    private void sendEmail(String to, String subject, String body) throws Exception {
        if (mailSender == null) {
            log.warn("[EMAIL MOCK] To: {}, Subject: {}, Body: {}", to, subject, body);
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true);
        mailSender.send(message);
        log.info("[EMAIL] Sent successfully to {}", to);
    }

    private void sendSms(String phoneNumber, String message) {
        // SMS Integration (e.g., Termii, Twilio)
        log.info("[SMS MOCK] To: {}, Message: {}", phoneNumber, message);
    }

    private void sendPush(String token, String title, String body) {
        log.info("[PUSH MOCK] Token: {}, Title: {}, Body: {}", token, title, body);
    }

    private String getTemplate(String templateKey) {
        return switch (templateKey) {
            case "WELCOME" -> 
                "<h3>Welcome to MPVA Nigeria, {{name}}!</h3><p>Your account has been registered. Please verify your email with code: <strong>{{code}}</strong></p>";
            case "VERIFICATION_SUBMITTED" -> 
                "<h3>Property Verification Submitted</h3><p>Your property: <strong>{{title}}</strong> has been submitted. Ref: {{reference}}</p>";
            case "VERIFICATION_PASSED" -> 
                "<h3>Verification Passed! 🎉</h3><p>Property: <strong>{{title}}</strong> has passed all checks. Trust Score: {{score}}. You can now generate your report or purchase insurance.</p>";
            case "VERIFICATION_FAILED" -> 
                "<h3>Verification Rejected ❌</h3><p>Property: <strong>{{title}}</strong> failed verification. Reason: {{reason}}</p>";
            case "PAYMENT_COMPLETED" -> 
                "<h3>Payment Received</h3><p>We received payment of {{amount}} for {{purpose}}. Ref: {{reference}}</p>";
            case "CLAIM_SUBMITTED" ->
                "<h3>Insurance Claim Submitted</h3><p>Claim for policy {{policyNumber}} is under review. Ref: {{claimId}}</p>";
            case "CLAIM_STATUS_CHANGED" ->
                "<h3>Claim Update</h3><p>Your claim {{claimId}} status has changed to: <strong>{{status}}</strong>. Remarks: {{remarks}}</p>";
            default -> 
                "<h3>MPVA Update</h3><p>{{body}}</p>";
        };
    }
}
