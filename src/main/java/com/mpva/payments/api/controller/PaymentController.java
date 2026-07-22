package com.mpva.payments.api.controller;

import com.mpva.payments.application.dto.PaymentDtos;
import com.mpva.payments.application.service.PaymentService;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "Payments", description = "Payment processing, webhooks, refunds and transaction history")
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Initiate a payment")
    @PostMapping
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PaymentDtos.PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentDtos.InitiatePaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(paymentService.initiatePayment(request)));
    }

    @Operation(summary = "Get payment by reference")
    @GetMapping("/{reference}")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PaymentDtos.PaymentResponse>> getPayment(
            @PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.findByReference(reference)));
    }

    @Operation(summary = "Get current user's payment history")
    @GetMapping("/history")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentDtos.PaymentResponse>>> getHistory(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.findByUser(principal.getUsername(),
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @Operation(summary = "Process payment provider webhook — no auth required, verify by signature")
    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(
            @RequestBody PaymentDtos.WebhookPayload payload,
            @RequestHeader(value = "X-Paystack-Signature", required = false) String paystackSig) {
        log.info("[WEBHOOK] Received event: {} for reference: {}", payload.event(), payload.reference());
        paymentService.processWebhook(payload);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Process a refund for a completed payment")
    @PostMapping("/{id}/refund")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<PaymentDtos.PaymentResponse>> processRefund(
            @PathVariable String id,
            @Valid @RequestBody PaymentDtos.RefundRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Refund processed", paymentService.processRefund(id, request)));
    }

    @Operation(summary = "Get payment purposes")
    @GetMapping("/purposes")
    @org.springframework.security.access.prepost.PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getPaymentPurposes() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.payments.domain.aggregate.PaymentPurpose.values())
                        .map(Enum::name)
                        .toList()
        ));
    }

    @Operation(summary = "Get payment statuses")
    @GetMapping("/statuses")
    @org.springframework.security.access.prepost.PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getPaymentStatuses() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.payments.domain.aggregate.PaymentStatus.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
