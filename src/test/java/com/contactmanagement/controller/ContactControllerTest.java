package com.contactmanagement.controller;

import com.contactmanagement.dto.ContactResponse;
import com.contactmanagement.exception.DuplicateResourceException;
import com.contactmanagement.exception.ResourceNotFoundException;
import com.contactmanagement.service.ContactService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests verifying HTTP status codes, validation rules, and ApiResponse JSON structure
 * for all endpoints in ContactController.
 */
@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactService contactService;

    private final ContactResponse sampleResponse = new ContactResponse(
            1L,
            "Aarav Sharma",
            "aarav.sharma@example.com",
            "+91-9876543210",
            "42 MG Road, Bengaluru",
            LocalDateTime.of(2026, 12, 28, 10, 0),
            LocalDateTime.of(2026, 12, 28, 10, 0)
    );

    @Test
    void createContact_returns201Created() throws Exception {
        when(contactService.createContact(any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Sharma",
                                  "email": "aarav.sharma@example.com",
                                  "phone": "+91-9876543210",
                                  "address": "42 MG Road, Bengaluru"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.email").value("aarav.sharma@example.com"));
    }

    @Test
    void createContact_returns400ForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "phone": "abc"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.data.name").exists())
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.phone").exists());
    }

    @Test
    void createContact_returns409ForDuplicateEmail() throws Exception {
        when(contactService.createContact(any()))
                .thenThrow(new DuplicateResourceException("A contact with email 'aarav.sharma@example.com' already exists"));

        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Sharma",
                                  "email": "aarav.sharma@example.com",
                                  "phone": "+91-9876543210"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getAllContacts_returns200Ok() throws Exception {
        when(contactService.getAllContacts()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].name").value("Aarav Sharma"));
    }

    @Test
    void getContactById_returns404WhenNotFound() throws Exception {
        when(contactService.getContactById(99L))
                .thenThrow(new ResourceNotFoundException("Contact not found with id: 99"));

        mockMvc.perform(get("/api/contacts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void updateContact_returns200Ok() throws Exception {
        when(contactService.updateContact(eq(1L), any())).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/contacts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Sharma",
                                  "email": "aarav.sharma@example.com",
                                  "phone": "+91-9876543210",
                                  "address": "42 MG Road, Bengaluru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void deleteContact_returns200Ok() throws Exception {
        doNothing().when(contactService).deleteContact(1L);

        mockMvc.perform(delete("/api/contacts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Contact deleted successfully"));
    }

    @Test
    void searchByName_returns200Ok() throws Exception {
        when(contactService.searchContactsByName("aarav")).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/contacts/search/name").param("name", "aarav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    void searchByName_returns400WhenBlank() throws Exception {
        mockMvc.perform(get("/api/contacts/search/name").param("name", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void searchByEmail_returns200Ok() throws Exception {
        when(contactService.searchContactsByEmail("example.com")).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/contacts/search/email").param("email", "example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].email").value("aarav.sharma@example.com"));
    }
}
