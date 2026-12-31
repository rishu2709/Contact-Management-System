package com.contactmanagement.service;

import com.contactmanagement.dto.ContactRequest;
import com.contactmanagement.dto.ContactResponse;
import com.contactmanagement.entity.Contact;
import com.contactmanagement.exception.DuplicateResourceException;
import com.contactmanagement.exception.ResourceNotFoundException;
import com.contactmanagement.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of ContactService containing the business logic of the application.
 *
 * Uses constructor-based dependency injection to receive ContactRepository.
 * Note: When a class has a single constructor, Spring injects its dependencies automatically.
 */
@Service
@Transactional(readOnly = true)
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;

    public ContactServiceImpl(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Override
    @Transactional
    public ContactResponse createContact(ContactRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        // Enforce email uniqueness with a clear 409 Conflict error message
        if (contactRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("A contact with email '" + normalizedEmail + "' already exists");
        }

        Contact contact = new Contact(
                request.getName().trim(),
                normalizedEmail,
                request.getPhone().trim(),
                normalizeAddress(request.getAddress())
        );

        Contact savedContact = contactRepository.save(contact);
        return toResponse(savedContact);
    }

    @Override
    public List<ContactResponse> getAllContacts() {
        return contactRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ContactResponse getContactById(Long id) {
        Contact contact = findContactOrThrow(id);
        return toResponse(contact);
    }

    @Override
    @Transactional
    public ContactResponse updateContact(Long id, ContactRequest request) {
        Contact existingContact = findContactOrThrow(id);
        String normalizedEmail = normalizeEmail(request.getEmail());

        // Allow keeping the same email for the same contact, but block duplicates on other contacts
        if (contactRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("Another contact already uses email '" + normalizedEmail + "'");
        }

        existingContact.setName(request.getName().trim());
        existingContact.setEmail(normalizedEmail);
        existingContact.setPhone(request.getPhone().trim());
        existingContact.setAddress(normalizeAddress(request.getAddress()));

        Contact updatedContact = contactRepository.save(existingContact);
        return toResponse(updatedContact);
    }

    @Override
    @Transactional
    public void deleteContact(Long id) {
        Contact contact = findContactOrThrow(id);
        contactRepository.delete(contact);
    }

    @Override
    public List<ContactResponse> searchContactsByName(String name) {
        return contactRepository.findByNameContainingIgnoreCase(name.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ContactResponse> searchContactsByEmail(String email) {
        return contactRepository.findByEmailContainingIgnoreCase(email.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Contact findContactOrThrow(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeAddress(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }
        return address.trim();
    }

    // Converts the internal JPA entity to an outward-facing response DTO
    private ContactResponse toResponse(Contact contact) {
        return new ContactResponse(
                contact.getId(),
                contact.getName(),
                contact.getEmail(),
                contact.getPhone(),
                contact.getAddress(),
                contact.getCreatedAt(),
                contact.getUpdatedAt()
        );
    }
}
