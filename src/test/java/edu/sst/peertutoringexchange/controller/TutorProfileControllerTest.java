package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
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

@WebMvcTest(TutorProfileController.class)
class TutorProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutorProfileService profileService;

    @Test
    void createReturns201WithResponseDto() throws Exception {
        TutorProfileResponse response = new TutorProfileResponse(
                1L, "Asha Rao", "asha@example.test", "Teaches Java to beginners", List.of("java")
        );
        when(profileService.create(any(TutorProfileCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha@example.test",
                                  "bio": "Teaches Java to beginners",
                                  "tags": ["java"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void createReturns400OnInvalidInput() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns409OnDuplicateEmail() throws Exception {
        when(profileService.create(any(TutorProfileCreateRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "email": "asha@example.test",
                                  "bio": "Teaches Java to beginners",
                                  "tags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void findAllFindByIdAndSearchWork() throws Exception {
        TutorProfileResponse response = new TutorProfileResponse(
                1L, "Asha Rao", "asha@example.test", "Teaches Java to beginners", List.of("java")
        );
        when(profileService.findAll()).thenReturn(List.of(response));
        when(profileService.findById(1L)).thenReturn(response);
        when(profileService.searchByTag("JAVA")).thenReturn(List.of(response));
        when(profileService.searchByTag("python")).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/profiles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha Rao"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("asha@example.test"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void findByIdReturns404WhenMissing() throws Exception {
        when(profileService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));

        mockMvc.perform(get("/api/profiles/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceAndPatchReturn200() throws Exception {
        TutorProfileResponse replaced = new TutorProfileResponse(
                1L, "Asha R.", "asha.r@example.test", "Updated bio", List.of("java", "spring")
        );
        when(profileService.replace(eq(1L), any(TutorProfileReplaceRequest.class))).thenReturn(replaced);

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha R.",
                                  "email": "asha.r@example.test",
                                  "bio": "Updated bio",
                                  "tags": ["java", "spring"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha R."));

        TutorProfileResponse patched = new TutorProfileResponse(
                1L, "Asha R.", "asha.r@example.test", "Patched bio", List.of("java", "spring")
        );
        when(profileService.patch(eq(1L), any(TutorProfilePatchRequest.class))).thenReturn(patched);

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Patched bio"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Patched bio"));
    }
}
