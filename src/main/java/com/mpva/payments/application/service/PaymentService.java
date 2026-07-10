package com.mpva.payments.application.service;

import com.mpva.payments.application.dto.PaymentDtos;
import com.mpva.payments.domain.aggregate.Payment;
import com.mpva.payments.infrastructure.persistence.PaymentRepository;
import com.mpva.payments.mapper.PaymentMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class PaymentService {

    private static final int PAYMENT_TIMEOUT_MINUTES = 30;

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final DomainEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepository, PaymentMapper paymentMapper,
                           DomainEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_PAYMENT_PROCESS')")
    public PaymentDtos.PaymentResponse initiatePayment(PaymentDtos.InitiatePaymentRequest request) {
        String provider = request.provider() != null ? request.provider() : "paystack";
        Payment payment = Payment.initiate(
                request.userId(), request.entityId(), request.purpose(),
                request.amount(), request.customerEmail(), provider, PAYMENT_TIMEOUT_MINUTES
        );
        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentDtos.PaymentResponse findByReference(String paymentReference) {
        return paymentMapper.toResponse(
                paymentRepository.findByPaymentReferenceAndDeletedFalse(paymentReference)
                        .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentReference))
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<PaymentDtos.PaymentResponse> findByUser(String userId, Pageable pageable) {
        return PagedResponse.from(
                paymentRepository.findAllByUserIdAndDeletedFalse(userId, pageable)
                        .map(paymentMapper::toResponse)
        );
    }

    /**
     * Processes incoming webhooks from payment providers (Paystack, Flutterwave, etc.)
     * The signature verification should be done at the controller/filter level before this is called.
     */
    public void processWebhook(PaymentDtos.WebhookPayload payload) {
        Payment payment = paymentRepository.findByPaymentReferenceAndDeletedFalse(payload.reference())
                .orElseGet(() ->
                        paymentRepository.findByProviderReferenceAndDeletedFalse(payload.providerReference())
                                .orElseThrow(() -> new ResourceNotFoundException("Payment", payload.reference()))
                );

        switch (payload.event().toLowerCase()) {
            case "charge.success", "payment.success" -> {
                payment.markCompleted(payload.providerReference(), payload.channel());
                log.info("[PAYMENT] Completed: {} via {}", payload.reference(), payload.channel());
            }
            case "charge.failed", "payment.failed" -> {
                payment.markFailed(payload.reason());
                log.warn("[PAYMENT] Failed: {} reason={}", payload.reference(), payload.reason());
            }
            default -> log.debug("[PAYMENT] Ignored webhook event: {}", payload.event());
        }

        Payment saved = paymentRepository.save(payment);
        eventPublisher.publishAll(saved);
    }

    @PreAuthorize("hasAuthority('PERMISSION_PAYMENT_REFUND')")
    public PaymentDtos.PaymentResponse processRefund(String paymentId, PaymentDtos.RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        payment.processRefund(request.refundAmount(), request.reason());
        Payment saved = paymentRepository.save(payment);
        eventPublisher.publishAll(saved);
        return paymentMapper.toResponse(saved);
    }

    @Scheduled(cron = "0 */15 * * * *") // every 15 minutes
    @Transactional
    public void expireTimedOutPayments() {
        paymentRepository.findExpiredPendingPayments(java.time.Instant.now()).forEach(payment -> {
            payment.markFailed("Payment session expired");
            paymentRepository.save(payment);
            eventPublisher.publishAll(payment);
            log.info("[PAYMENT] Expired payment: {}", payment.getPaymentReference());
        });
    }
}
