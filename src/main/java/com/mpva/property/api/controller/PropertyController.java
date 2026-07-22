package com.mpva.property.api.controller;

import com.mpva.property.application.dto.PropertyDtos;
import com.mpva.property.application.service.PropertyService;
import com.mpva.property.domain.entity.DocumentType;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "Properties", description = "Property registration, management and document uploads")
@RestController
@RequestMapping("/api/v1/properties")
@SecurityRequirement(name = "Bearer Authentication")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @Operation(summary = "Create a new property")
    @PostMapping
    public ResponseEntity<ApiResponse<PropertyDtos.PropertyResponse>> createProperty(
            @Valid @RequestBody PropertyDtos.CreatePropertyRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        PropertyDtos.PropertyResponse property = propertyService.createProperty(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(property));
    }

    @Operation(summary = "Get property by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyDtos.PropertyResponse>> getProperty(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(propertyService.findById(id)));
    }

    @Operation(summary = "Get all properties for the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<PropertyDtos.PropertyResponse>>> getMyProperties(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<PropertyDtos.PropertyResponse> properties =
                propertyService.findByOwner(principal.getUsername(), PageRequest.of(page, size,
                        Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success(properties));
    }

    @Operation(summary = "List verified properties")
    @GetMapping("/verified")
    public ResponseEntity<ApiResponse<PagedResponse<PropertyDtos.PropertyResponse>>> getVerifiedProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        PropertyDtos.PropertySearchRequest searchRequest = new PropertyDtos.PropertySearchRequest(
                com.mpva.property.domain.aggregate.PropertyStatus.LISTED, null, null, null
        );
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.searchProperties(searchRequest, PageRequest.of(page, size))));
    }

    @Operation(summary = "List properties")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<PropertyDtos.PropertyResponse>>> getAllProperties(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PropertyDtos.PropertySearchRequest searchRequest = new PropertyDtos.PropertySearchRequest(
                (status != null && !status.isBlank()) ? com.mpva.property.domain.aggregate.PropertyStatus.valueOf(status) : null,
                (propertyType != null && !propertyType.isBlank()) ? com.mpva.property.domain.aggregate.PropertyType.valueOf(propertyType) : null,
                state, ownerId
        );
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.searchProperties(searchRequest, PageRequest.of(page, size))));
    }

    @Operation(summary = "Search properties (admin/officer)")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<PropertyDtos.PropertyResponse>>> searchProperties(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PropertyDtos.PropertySearchRequest searchRequest = new PropertyDtos.PropertySearchRequest(
                (status != null && !status.isBlank()) ? com.mpva.property.domain.aggregate.PropertyStatus.valueOf(status) : null,
                (propertyType != null && !propertyType.isBlank()) ? com.mpva.property.domain.aggregate.PropertyType.valueOf(propertyType) : null,
                state, ownerId
        );
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.searchProperties(searchRequest, PageRequest.of(page, size))));
    }

    @Operation(summary = "Update property details")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyDtos.PropertyResponse>> updateProperty(
            @PathVariable String id,
            @Valid @RequestBody PropertyDtos.UpdatePropertyRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Property updated",
                propertyService.updateProperty(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Submit property for verification")
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<PropertyDtos.PropertyResponse>> submitProperty(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Property submitted for verification",
                propertyService.submitProperty(id, principal.getUsername())));
    }

    @Operation(summary = "Upload an ownership document")
    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<PropertyDtos.DocumentResponse>> uploadDocument(
            @PathVariable String id,
            @RequestParam DocumentType documentType,
            @RequestParam String documentName,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails principal) throws IOException {
        PropertyDtos.DocumentResponse doc =
                propertyService.uploadDocument(id, principal.getUsername(), documentType, documentName, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(doc));
    }

    @Operation(summary = "Delete a property document")
    @DeleteMapping("/{id}/documents/{documentId}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable String id,
            @PathVariable String documentId,
            @AuthenticationPrincipal UserDetails principal) {
        propertyService.deleteDocument(id, documentId, principal.getUsername());
        return ResponseEntity.ok(ApiResponse.noContent());
    }

    @Operation(summary = "Soft-delete a property")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProperty(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails principal) {
        propertyService.deleteProperty(id, principal.getUsername());
        return ResponseEntity.ok(ApiResponse.noContent());
    }

    @Operation(summary = "Get property document types")
    @GetMapping("/document-types")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<List<String>>> getDocumentTypes() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.property.domain.entity.DocumentType.values())
                        .map(Enum::name)
                        .toList()
        ));
    }

    @Operation(summary = "Get property types")
    @GetMapping("/property-types")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<List<String>>> getPropertyTypes() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.property.domain.aggregate.PropertyType.values())
                        .map(Enum::name)
                        .toList()
        ));
    }

    @Operation(summary = "Get property statuses")
    @GetMapping("/statuses")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<List<String>>> getPropertyStatuses() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.property.domain.aggregate.PropertyStatus.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
