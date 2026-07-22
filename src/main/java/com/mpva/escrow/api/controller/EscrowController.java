package com.mpva.escrow.api.controller;

import com.mpva.escrow.application.dto.EscrowDtos.EscrowResponse;
import com.mpva.escrow.application.service.EscrowService;
import com.mpva.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/escrow")
@Tag(name = "Escrow API", description = "Endpoints for managing escrow transactions")
public class EscrowController {

    private final EscrowService escrowService;

    public EscrowController(EscrowService escrowService) {
        this.escrowService = escrowService;
    }

    @Operation(summary = "Get Escrow by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EscrowResponse>> getEscrow(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Escrow fetched successfully", escrowService.getEscrowResponse(id)));
    }
    
    @Operation(summary = "Get Escrow by Property ID")
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<EscrowResponse>> getEscrowByProperty(@PathVariable String propertyId) {
        return ResponseEntity.ok(ApiResponse.success("Escrow fetched successfully", escrowService.getEscrowByPropertyId(propertyId)));
    }

    @Operation(summary = "Release Escrow Funds to Seller")
    @PreAuthorize("hasAuthority('PERMISSION_ESCROW_RELEASE')")
    @PostMapping("/{id}/release")
    public ResponseEntity<ApiResponse<EscrowResponse>> releaseFunds(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Funds released successfully", escrowService.releaseFunds(id)));
    }
    
    @Operation(summary = "Refund Escrow to Buyer")
    @PreAuthorize("hasAuthority('PERMISSION_ESCROW_RELEASE')")
    @PostMapping("/{id}/refund")
    public ResponseEntity<ApiResponse<EscrowResponse>> refundEscrow(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Escrow refunded successfully", escrowService.refundEscrow(id)));
    }
}
