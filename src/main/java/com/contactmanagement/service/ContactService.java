package com.contactmanagement.service;

import com.contactmanagement.dto.ContactRequest;
import com.contactmanagement.dto.ContactResponse;

import java.util.List;

/**
 * Service Layer contract defining all business operations for managing contacts.
 *
 * Separating the interface from its implementation promotes loose coupling
 * and makes unit testing and future enhancements easier.
 */
public interface ContactService {

    ContactResponse createContact(ContactRequest request);

    List<ContactResponse> getAllContacts();

    ContactResponse getContactById(Long id);

    ContactResponse updateContact(Long id, ContactRequest request);

    void deleteContact(Long id);

    List<ContactResponse> searchContactsByName(String name);

    List<ContactResponse> searchContactsByEmail(String email);
}
