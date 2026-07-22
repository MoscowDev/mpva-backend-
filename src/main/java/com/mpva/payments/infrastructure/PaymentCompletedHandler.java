package com.mpva.payments.infrastructure;

import com.mpva.claims.application.dto.ClaimDtos;
import com.mpva.claims.application.service.ClaimsService;
import com.mpva.claims.domain.event.ClaimApprovedEvent;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.insurance.application.dto.InsuranceDtos;
import com.mpva.insurance.application.service.InsuranceService;
import com.mpva.payments.application.dto.PaymentDtos;
import com.mpva.payments.application.service.PaymentService;
import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.domain.event.PaymentCompletedEvent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class PaymentCompletedHandler {

    private final InsuranceService insuranceService;
    private final ClaimsService claimsService;
    private final PaymentService paymentService;
    private final UserRepository userRepository;
    public PaymentCompletedHandler(InsuranceService insuranceService,
                                   ClaimsService claimsService,
                                   PaymentService paymentService,
                                   UserRepository userRepository) {
        this.insuranceService = insuranceService;
        this.claimsService = claimsService;
        this.paymentService = paymentService;
        this.userRepository = userRepository;
    }

    @Async
    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("[PAYMENT EVENT] Payment completed: {} | purpose={}", event.getPaymentReference(), event.getPurpose());
        
        if (event.getPurpose() == PaymentPurpose.INSURANCE_PREMIUM && event.getEntityId() != null) {
            try {
                insuranceService.activatePolicy(event.getEntityId(),
                        new InsuranceDtos.ActivatePolicyRequest(event.getPaymentReference()));
                log.info("[PAYMENT EVENT] Insurance policy activated for entityId={}", event.getEntityId());
            } catch (Exception e) {
                log.error("[PAYMENT EVENT] Failed to activate policy for entityId={}: {}", event.getEntityId(), e.getMessage());
            }
        } 
        
        else if (event.getPurpose() == PaymentPurpose.CLAIM_SETTLEMENT && event.getEntityId() != null) {
            try {
                claimsService.settle(event.getEntityId(), 
                        new ClaimDtos.SettlementRequest(event.getPaymentReference()));
                log.info("[PAYMENT EVENT] Claim settled successfully for claimId={}", event.getEntityId());
            } catch (Exception e) {
                log.error("[PAYMENT EVENT] Failed to mark claim as settled for claimId={}: {}", event.getEntityId(), e.getMessage());
            }
        }

    }

    @Async
    @EventListener
    @Transactional
    public void onClaimApproved(ClaimApprovedEvent event) {
        log.info("[PAYMENT EVENT] Claim approved: {}. Initiating compensation payout of {}", 
                event.getClaimNumber(), event.getApprovedAmount());
        
        try {
            User user = userRepository.findByIdAndDeletedFalse(event.getOwnerId())
                    .orElseThrow(() -> new RuntimeException("Owner user not found: " + event.getOwnerId()));
            
            PaymentDtos.InitiatePaymentRequest payoutRequest = new PaymentDtos.InitiatePaymentRequest(
                    event.getOwnerId(),
                    event.getAggregateId(), // Claim ID is entityId
                    PaymentPurpose.CLAIM_SETTLEMENT,
                    event.getApprovedAmount(),
                    user.getEmail(),
                    "paystack" // Payout gateway provider
            );
            
            PaymentDtos.PaymentResponse payment = paymentService.initiatePayment(payoutRequest);
            log.info("[PAYMENT EVENT] Compensation payout transaction initiated: Ref={}", payment.paymentReference());
        } catch (Exception e) {
            log.error("[PAYMENT EVENT] Failed to initiate claim payout: {}", e.getMessage());
        }
    }
}
