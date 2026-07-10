package com.mpva.user.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.application.service.SellerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Sellers", description = "Seller management APIs")
@RestController
@RequestMapping("/api/v1/sellers")
@SecurityRequirement(name = "Bearer Authentication")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @Operation(summary = "Register a new seller")
    @PostMapping
    public ResponseEntity<ApiResponse<SellerDtos.SellerResponse>> registerSeller(
            @Valid @RequestBody SellerDtos.CreateSellerRequest request) {
        SellerDtos.SellerResponse response = sellerService.registerSeller(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @Operation(summary = "Get seller by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SellerDtos.SellerResponse>> getSellerById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(sellerService.getSellerById(id)));
    }

    @Operation(summary = "List all sellers")
    @GetMapping
    public ResponseEntity<ApiResponse<List<SellerDtos.SellerResponse>>> getAllSellers() {
        return ResponseEntity.ok(ApiResponse.success(sellerService.getAllSellers()));
    }
}
