package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TutoringOfferController.class)
class TutoringOfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutoringOfferService offerService;

    @Test
    void createReturns201() throws Exception {
        TutoringOfferResponse response = new TutoringOfferResponse(
                10L, "Java collections practice", "Beginner exercises on lists and maps", List.of("collections"), 1L
        );
        when(offerService.create(any(TutoringOfferCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "tags": ["collections"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void createReturns400OnMissingFields() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void readsSearchAndByOwnerWork() throws Exception {
        TutoringOfferResponse response = new TutoringOfferResponse(
                10L, "Java collections practice", "Beginner exercises on lists and maps", List.of("collections"), 1L
        );
        when(offerService.findAll()).thenReturn(List.of(response));
        when(offerService.findById(10L)).thenReturn(response);
        when(offerService.searchByTag("Collections")).thenReturn(List.of(response));
        when(offerService.findByOwnerId(1L)).thenReturn(List.of(response));
        when(offerService.findByOwnerId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));

        mockMvc.perform(get("/api/listings/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(1));

        mockMvc.perform(get("/api/listings/search").param("tag", "Collections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tags[0]").value("collections"));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java collections practice"));

        mockMvc.perform(get("/api/listings/by-owner/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceAndPatchReturn200() throws Exception {
        TutoringOfferResponse replaced = new TutoringOfferResponse(
                10L, "Advanced Java", "Streams and lambdas for intermediate learners", List.of("streams"), 1L
        );
        when(offerService.replace(eq(10L), any(TutoringOfferReplaceRequest.class))).thenReturn(replaced);

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Advanced Java",
                                  "description": "Streams and lambdas for intermediate learners",
                                  "tags": ["streams"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Advanced Java"));

        TutoringOfferResponse patched = new TutoringOfferResponse(
                10L, "Advanced Java", "Updated description", List.of("streams"), 1L
        );
        when(offerService.patch(eq(10L), any(TutoringOfferPatchRequest.class))).thenReturn(patched);

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated description"));
    }
}
