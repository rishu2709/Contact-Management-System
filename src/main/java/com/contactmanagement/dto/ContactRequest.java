package com.contactmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object (DTO) used to receive and validate contact data
 * in POST (create) and PUT (update) request bodies.
 *
 * Keeping DTOs separate from the @Entity class prevents clients from accidentally
 * setting internal fields like id, createdAt, or updatedAt.
 */
@Schema(description = "Request payload for creating or updating a contact")
public class ContactRequest {

    @Schema(description = "Full name of the contact", example = "Aarav Sharma")
    @NotBlank(message = "Name is required and cannot be empty")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Schema(description = "Unique email address of the contact", example = "aarav.sharma@example.com")
    @NotBlank(message = "Email is required and cannot be empty")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Schema(description = "Valid phone number (7 to 20 characters, optional leading +)", example = "+91-9876543210")
    @NotBlank(message = "Phone number is required and cannot be empty")
    @Pattern(
            regexp = "^\\+?[0-9][0-9\\s\\-()]{6,19}$",
            message = "Please provide a valid phone number (7 to 20 digits/characters, optional leading +)"
    )
    private String phone;

    @Schema(description = "Optional postal address of the contact", example = "42 MG Road, Bengaluru")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    public ContactRequest() {
    }

    public ContactRequest(String name, String email, String phone, String address) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
