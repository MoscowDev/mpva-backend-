package com.mpva.document.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.document.application.dto.DocumentDtos;
import com.mpva.document.application.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Document", description = "Document management and verification APIs")
@RestController
@RequestMapping("/api/v1/documents")
@SecurityRequirement(name = "Bearer Authentication")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @Operation(summary = "Upload and register a new document")
    @PostMapping
    public ResponseEntity<ApiResponse<DocumentDtos.DocumentResponse>> createDocument(
            @Valid @RequestBody DocumentDtos.CreateDocumentRequest request) {
        DocumentDtos.DocumentResponse response = documentService.createDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @Operation(summary = "Get a document by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentDtos.DocumentResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getDocumentById(id)));
    }

    @Operation(summary = "Get documents attached to a property")
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<List<DocumentDtos.DocumentResponse>>> getByProperty(@PathVariable String propertyId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getDocumentsByProperty(propertyId)));
    }

    @Operation(summary = "Get documents attached to a verification request")
    @GetMapping("/verification/{verificationRequestId}")
    public ResponseEntity<ApiResponse<List<DocumentDtos.DocumentResponse>>> getByVerification(@PathVariable String verificationRequestId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getDocumentsByVerification(verificationRequestId)));
    }

    @Operation(summary = "Get documents attached to a seller")
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<ApiResponse<List<DocumentDtos.DocumentResponse>>> getBySeller(@PathVariable String sellerId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getDocumentsBySeller(sellerId)));
    }

    @Operation(summary = "Verify a document")
    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<DocumentDtos.DocumentResponse>> verify(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Document verified successfully", documentService.verifyDocument(id)));
    }

    @Operation(summary = "Get all documents")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentDtos.DocumentResponse>>> getAllDocuments() {
        return ResponseEntity.ok(ApiResponse.success(documentService.getAllDocuments()));
    }

    @Operation(summary = "Get document types")
    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<String>>> getDocumentTypes() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.document.domain.entity.DocumentType.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
