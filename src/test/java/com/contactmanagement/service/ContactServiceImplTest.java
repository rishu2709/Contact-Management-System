package com.contactmanagement.service;

import com.contactmanagement.dto.ContactRequest;
import com.contactmanagement.dto.ContactResponse;
import com.contactmanagement.entity.Contact;
import com.contactmanagement.exception.DuplicateResourceException;
import com.contactmanagement.exception.ResourceNotFoundException;
import com.contactmanagement.repository.ContactRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ContactServiceImpl using Mockito (no database needed).
 */
@ExtendWith(MockitoExtension.class)
class ContactServiceImplTest {

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactServiceImpl contactService;

    @Test
    void createContact_savesNormalizedContact() {
        ContactRequest request = new ContactRequest("  Aarav Sharma  ", "  AARAV@Example.COM ", " +91-9876543210 ", "   ");
        Contact saved = sampleContact(1L, "Aarav Sharma", "aarav@example.com", "+91-9876543210", null);

        when(contactRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(contactRepository.save(any(Contact.class))).thenReturn(saved);

        ContactResponse response = contactService.createContact(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Aarav Sharma");
        assertThat(response.email()).isEqualTo("aarav@example.com");
        assertThat(response.address()).isNull();
    }

    @Test
    void createContact_throwsDuplicateExceptionWhenEmailExists() {
        ContactRequest request = new ContactRequest("Aarav", "aarav@example.com", "+91-9876543210", null);
        when(contactRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThatThrownBy(() -> contactService.createContact(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("aarav@example.com");
    }

    @Test
    void getContactById_throwsNotFoundWhenMissing() {
        when(contactRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.getContactById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateContact_throwsDuplicateExceptionWhenAnotherContactUsesEmail() {
        Contact existing = sampleContact(1L, "Aarav", "aarav@example.com", "+91-9876543210", null);
        ContactRequest request = new ContactRequest("Aarav", "taken@example.com", "+91-9876543210", null);

        when(contactRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contactRepository.existsByEmailIgnoreCaseAndIdNot("taken@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> contactService.updateContact(1L, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("taken@example.com");
    }

    @Test
    void deleteContact_deletesExistingContact() {
        Contact existing = sampleContact(1L, "Aarav", "aarav@example.com", "+91-9876543210", null);
        when(contactRepository.findById(1L)).thenReturn(Optional.of(existing));

        contactService.deleteContact(1L);

        verify(contactRepository).delete(existing);
    }

    @Test
    void searchContactsByName_returnsMatches() {
        Contact match = sampleContact(1L, "Aarav Sharma", "aarav@example.com", "+91-9876543210", "Bengaluru");
        when(contactRepository.findByNameContainingIgnoreCase("aarav")).thenReturn(List.of(match));

        List<ContactResponse> results = contactService.searchContactsByName(" aarav ");

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().name()).isEqualTo("Aarav Sharma");
    }

    private Contact sampleContact(Long id, String name, String email, String phone, String address) {
        Contact contact = new Contact(name, email, phone, address);
        contact.setId(id);
        LocalDateTime now = LocalDateTime.of(2026, 12, 28, 10, 0);
        contact.setCreatedAt(now);
        contact.setUpdatedAt(now);
        return contact;
    }
}
