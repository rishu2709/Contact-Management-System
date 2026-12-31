package com.contactmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Consistent JSON wrapper returned by every API endpoint (both success and error responses).
 *
 * @param <T> type of the response payload inside "data"
 */
@Schema(description = "Standard API response wrapper")
public record ApiResponse<T>(
        @Schema(description = "Indicates whether the request succeeded", example = "true")
        boolean success,

        @Schema(description = "HTTP status code", example = "200")
        int status,

        @Schema(description = "Human-readable message describing the outcome", example = "Contact retrieved successfully")
        String message,

        @Schema(description = "Response payload (or error details map for validation errors; null when empty)")
        T data,

        @Schema(description = "Server timestamp when the response was generated")
        LocalDateTime timestamp
) {

    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(false, status, message, data, LocalDateTime.now());
    }
}
