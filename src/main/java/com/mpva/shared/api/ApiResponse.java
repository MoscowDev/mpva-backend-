package com.mpva.shared.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        String traceId,
        String path,
        Instant timestamp
) {

    private static String currentPath() {
        try {
            return ServletUriComponentsBuilder.fromCurrentRequest().build().getPath();
        } catch (Exception e) {
            return "unknown";
        }
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data, null, currentPath(), Instant.now());
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null, currentPath(), Instant.now());
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(true, "Created successfully", data, null, currentPath(), Instant.now());
    }

    public static <T> ApiResponse<T> noContent() {
        return new ApiResponse<>(true, "Operation completed", null, null, currentPath(), Instant.now());
    }

    public static <T> ApiResponse<T> error(String message, String traceId) {
        return new ApiResponse<>(false, message, null, traceId, currentPath(), Instant.now());
    }
}
