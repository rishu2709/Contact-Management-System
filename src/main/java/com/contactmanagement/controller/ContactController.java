package com.contactmanagement.controller;

import com.contactmanagement.dto.ApiResponse;
import com.contactmanagement.dto.ContactRequest;
import com.contactmanagement.dto.ContactResponse;
import com.contactmanagement.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Presentation Layer (REST Controller) handling incoming HTTP requests for contacts.
 *
 * Uses constructor-based dependency injection to communicate with ContactService.
 * Every endpoint returns a consistent ApiResponse<T> JSON payload.
 */
@RestController
@RequestMapping("/api/contacts")
@Tag(name = "Contacts", description = "CRUD and search endpoints for managing contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @Operation(summary = "Add a new contact", description = "Creates a new contact with a unique email address")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Contact created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ContactResponse>> createContact(
            @Valid @RequestBody ContactRequest request
    ) {
        ContactResponse created = contactService.createContact(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "Contact created successfully", created));
    }

    @Operation(summary = "Get all contacts", description = "Retrieves the list of all saved contacts")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contacts retrieved successfully")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ContactResponse>>> getAllContacts() {
        List<ContactResponse> contacts = contactService.getAllContacts();
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contacts retrieved successfully", contacts)
        );
    }

    @Operation(summary = "Get a contact by ID", description = "Retrieves a single contact by its unique ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contact retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid ID format"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Contact not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactResponse>> getContactById(
            @Parameter(description = "ID of the contact", example = "1")
            @PathVariable Long id
    ) {
        ContactResponse contact = contactService.getContactById(id);
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contact retrieved successfully", contact)
        );
    }

    @Operation(summary = "Update an existing contact", description = "Updates name, email, phone, and address for an existing contact")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contact updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Contact not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists on another contact")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactResponse>> updateContact(
            @Parameter(description = "ID of the contact to update", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request
    ) {
        ContactResponse updated = contactService.updateContact(id, request);
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contact updated successfully", updated)
        );
    }

    @Operation(summary = "Delete a contact", description = "Deletes an existing contact by its ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contact deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Contact not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteContact(
            @Parameter(description = "ID of the contact to delete", example = "1")
            @PathVariable Long id
    ) {
        contactService.deleteContact(id);
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contact deleted successfully", null)
        );
    }

    @Operation(summary = "Search contacts by name", description = "Performs a case-insensitive partial match on contact names")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search completed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Search term is missing or blank")
    })
    @GetMapping("/search/name")
    public ResponseEntity<ApiResponse<List<ContactResponse>>> searchByName(
            @Parameter(description = "Full or partial name to search for", example = "aarav")
            @RequestParam @NotBlank(message = "Name query parameter cannot be empty") String name
    ) {
        List<ContactResponse> results = contactService.searchContactsByName(name);
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contacts matching name retrieved successfully", results)
        );
    }

    @Operation(summary = "Search contacts by email", description = "Performs a case-insensitive partial match on contact emails")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search completed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Search term is missing or blank")
    })
    @GetMapping("/search/email")
    public ResponseEntity<ApiResponse<List<ContactResponse>>> searchByEmail(
            @Parameter(description = "Full or partial email to search for", example = "example.com")
            @RequestParam @NotBlank(message = "Email query parameter cannot be empty") String email
    ) {
        List<ContactResponse> results = contactService.searchContactsByEmail(email);
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK.value(), "Contacts matching email retrieved successfully", results)
        );
    }
}
