package com.contactmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) returned to clients whenever contact details are sent back.
 * Implemented as a Java record because response payloads are immutable.
 */
@Schema(description = "Contact details returned by the API")
public record ContactResponse(
        @Schema(description = "Auto-generated unique identifier", example = "1")
        Long id,

        @Schema(description = "Full name of the contact", example = "Aarav Sharma")
        String name,

        @Schema(description = "Unique email address of the contact", example = "aarav.sharma@example.com")
        String email,

        @Schema(description = "Phone number of the contact", example = "+91-9876543210")
        String phone,

        @Schema(description = "Optional address of the contact", example = "42 MG Road, Bengaluru")
        String address,

        @Schema(description = "Timestamp when the contact was created")
        LocalDateTime createdAt,

        @Schema(description = "Timestamp when the contact was last updated")
        LocalDateTime updatedAt
) {
}
