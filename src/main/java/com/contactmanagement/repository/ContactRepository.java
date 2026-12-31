package com.contactmanagement.repository;

import com.contactmanagement.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data Access Layer (Repository) for the Contact entity.
 *
 * By extending JpaRepository<Contact, Long>, Spring Data JPA automatically provides
 * ready-to-use CRUD methods such as save(), findById(), findAll(), deleteById(), and count().
 * Custom query methods below are generated automatically from their method names.
 */
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Checks if any contact already uses this email (case-insensitive)
    boolean existsByEmailIgnoreCase(String email);

    // Checks if another contact (different ID) already uses this email (used during updates)
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Searches contacts whose name contains the given text (case-insensitive)
    List<Contact> findByNameContainingIgnoreCase(String name);

    // Searches contacts whose email contains the given text (case-insensitive)
    List<Contact> findByEmailContainingIgnoreCase(String email);
}
