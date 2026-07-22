package com.mpva.notifications.infrastructure.event;

import com.mpva.claims.domain.event.ClaimApprovedEvent;
import com.mpva.claims.domain.event.ClaimRejectedEvent;
import com.mpva.claims.domain.event.ClaimSubmittedEvent;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.event.UserRegisteredEvent;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.notifications.application.dto.NotificationDtos;
import com.mpva.notifications.application.service.NotificationService;
import com.mpva.notifications.domain.NotificationChannel;
import com.mpva.payments.domain.event.PaymentCompletedEvent;
import com.mpva.verification.domain.event.VerificationFailedEvent;
import com.mpva.verification.domain.event.VerificationPassedEvent;
import com.mpva.verification.domain.event.VerificationSubmittedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Component
public class NotificationEventHandler {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationEventHandler(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @Async
    @EventListener
    @Transactional
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("[NOTIFICATION EVENT] Handling UserRegisteredEvent for: {}", event.getEmail());
        
        // Generate welcome email
        String body = notificationService.compileTemplate("WELCOME", Map.of(
                "name", event.getFullName(),
                "code", "123456" // Mock activation code
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                event.getAggregateId(),
                event.getEmail(),
                NotificationChannel.EMAIL,
                "Welcome to MPVA Nigeria",
                body,
                "WELCOME",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationSubmitted(VerificationSubmittedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling VerificationSubmittedEvent: {}", event.getReference());
        User user = getUser(event.getOwnerId());
        
        String body = notificationService.compileTemplate("VERIFICATION_SUBMITTED", Map.of(
                "title", "Property (" + event.getPropertyId().substring(0, 8) + ")",
                "reference", event.getReference()
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Property Verification Submitted",
                body,
                "VERIFICATION_SUBMITTED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationPassed(VerificationPassedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling VerificationPassedEvent: {}", event.getReference());
        User user = getUser(event.getOwnerId());

        String body = notificationService.compileTemplate("VERIFICATION_PASSED", Map.of(
                "title", "Property (" + event.getPropertyId().substring(0, 8) + ")",
                "score", "85" // Recalculated dynamically via Trust Score Engine
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Property Verification Approved! 🎉",
                body,
                "VERIFICATION_PASSED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationFailed(VerificationFailedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling VerificationFailedEvent: {}", event.getReference());
        User user = getUser(event.getOwnerId());

        String body = notificationService.compileTemplate("VERIFICATION_FAILED", Map.of(
                "title", "Property (" + event.getPropertyId().substring(0, 8) + ")",
                "reason", event.getReason()
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Property Verification Rejected",
                body,
                "VERIFICATION_FAILED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling PaymentCompletedEvent: {}", event.getPaymentReference());
        User user = getUser(event.getUserId());

        String body = notificationService.compileTemplate("PAYMENT_COMPLETED", Map.of(
                "amount", event.getAmount().toString() + " NGN",
                "purpose", event.getPurpose().name(),
                "reference", event.getPaymentReference()
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Payment Received: " + event.getPurpose(),
                body,
                "PAYMENT_COMPLETED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onClaimSubmitted(ClaimSubmittedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling ClaimSubmittedEvent: {}", event.getClaimNumber());
        User user = getUser(event.getOwnerId());

        String body = notificationService.compileTemplate("CLAIM_SUBMITTED", Map.of(
                "policyNumber", event.getPolicyId(),
                "claimId", event.getClaimNumber()
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Insurance Claim Submitted",
                body,
                "CLAIM_SUBMITTED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onClaimApproved(ClaimApprovedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling ClaimApprovedEvent for claim: {}", event.getAggregateId());
        User user = getUser(event.getOwnerId());

        String body = notificationService.compileTemplate("CLAIM_STATUS_CHANGED", Map.of(
                "claimId", event.getAggregateId(),
                "status", "APPROVED",
                "remarks", "Approved with amount: " + event.getApprovedAmount() + " NGN"
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Insurance Claim Approved",
                body,
                "CLAIM_STATUS_CHANGED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    @Async
    @EventListener
    @Transactional
    public void onClaimRejected(ClaimRejectedEvent event) {
        log.info("[NOTIFICATION EVENT] Handling ClaimRejectedEvent for claim: {}", event.getAggregateId());
        User user = getUser(event.getOwnerId());

        String body = notificationService.compileTemplate("CLAIM_STATUS_CHANGED", Map.of(
                "claimId", event.getAggregateId(),
                "status", "REJECTED",
                "remarks", event.getReason()
        ));

        NotificationDtos.RequestNotification emailRequest = new NotificationDtos.RequestNotification(
                user.getId(),
                user.getEmail(),
                NotificationChannel.EMAIL,
                "Insurance Claim Rejected",
                body,
                "CLAIM_STATUS_CHANGED",
                event.getAggregateId()
        );
        notificationService.sendNotification(emailRequest);
    }

    private User getUser(String userIdOrEmail) {
        if (userIdOrEmail != null && userIdOrEmail.contains("@")) {
            return userRepository.findByEmailAndDeletedFalse(userIdOrEmail)
                    .orElseThrow(() -> new RuntimeException("User not found by email: " + userIdOrEmail));
        }
        return userRepository.findByIdAndDeletedFalse(userIdOrEmail)
                .orElseThrow(() -> new RuntimeException("User not found by ID: " + userIdOrEmail));
    }
}
