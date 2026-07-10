package com.mpva.user.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.application.service.BuyerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Buyers", description = "Buyer management APIs")
@RestController
@RequestMapping("/api/v1/buyers")
@SecurityRequirement(name = "Bearer Authentication")
public class BuyerController {

    private final BuyerService buyerService;

    public BuyerController(BuyerService buyerService) {
        this.buyerService = buyerService;
    }

    @Operation(summary = "Register a new buyer")
    @PostMapping
    public ResponseEntity<ApiResponse<BuyerDtos.BuyerResponse>> registerBuyer(
            @Valid @RequestBody BuyerDtos.CreateBuyerRequest request) {
        BuyerDtos.BuyerResponse response = buyerService.registerBuyer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @Operation(summary = "Get buyer by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuyerDtos.BuyerResponse>> getBuyerById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(buyerService.getBuyerById(id)));
    }

    @Operation(summary = "List all buyers")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BuyerDtos.BuyerResponse>>> getAllBuyers() {
        return ResponseEntity.ok(ApiResponse.success(buyerService.getAllBuyers()));
    }
}
