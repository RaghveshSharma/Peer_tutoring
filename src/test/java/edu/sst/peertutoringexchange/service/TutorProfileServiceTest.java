package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TutorProfileServiceTest {

    @Mock
    private TutorProfileRepository profileRepository;

    @InjectMocks
    private TutorProfileService profileService;

    @Test
    void createMapsDtoAndRejectsDuplicateEmail() {
        TutorProfileCreateRequest request = new TutorProfileCreateRequest();
        request.setName("Asha Rao");
        request.setEmail("asha@example.test");
        request.setBio("Teaches Java to beginners");
        request.setTags(List.of("java"));

        TutorProfile saved = new TutorProfile("Asha Rao", "asha@example.test", "Teaches Java to beginners", List.of("java"));
        saved.setId(1L);

        when(profileRepository.findByEmailIgnoreCase("asha@example.test")).thenReturn(Optional.empty());
        when(profileRepository.save(any(TutorProfile.class))).thenReturn(saved);

        TutorProfileResponse response = profileService.create(request);
        assertEquals(1L, response.getId());
        assertEquals("Asha Rao", response.getName());
        assertEquals(List.of("java"), response.getTags());

        when(profileRepository.findByEmailIgnoreCase("asha@example.test")).thenReturn(Optional.of(saved));
        ResponseStatusException conflict = assertThrows(ResponseStatusException.class, () -> profileService.create(request));
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
    }

    @Test
    void patchPreservesUnchangedAndExplicitNullFields() {
        TutorProfile existing = new TutorProfile("Asha Rao", "asha@example.test", "Teaches Java to beginners", List.of("java"));
        existing.setId(1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any(TutorProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        TutorProfilePatchRequest patch = new TutorProfilePatchRequest();
        patch.setName(null);
        patch.setBio("Teaches Java and collections");
        patch.setTags(null);

        TutorProfileResponse updated = profileService.patch(1L, patch);
        assertEquals(1L, updated.getId());
        assertEquals("Asha Rao", updated.getName());
        assertEquals("asha@example.test", updated.getEmail());
        assertEquals("Teaches Java and collections", updated.getBio());
        assertEquals(List.of("java"), updated.getTags());
    }

    @Test
    void replacePreservesIdAndRejectsMissingRecord() {
        TutorProfile existing = new TutorProfile("Asha Rao", "asha@example.test", "Bio", List.of("java"));
        existing.setId(1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.findByEmailIgnoreCase("new@example.test")).thenReturn(Optional.empty());
        when(profileRepository.save(any(TutorProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        TutorProfileReplaceRequest replace = new TutorProfileReplaceRequest();
        replace.setName("Asha R.");
        replace.setEmail("new@example.test");
        replace.setBio("New bio");
        replace.setTags(List.of("spring"));

        TutorProfileResponse response = profileService.replace(1L, replace);
        assertEquals(1L, response.getId());
        assertEquals("Asha R.", response.getName());
        assertEquals(List.of("spring"), response.getTags());

        when(profileRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException notFound = assertThrows(ResponseStatusException.class, () -> profileService.findById(99L));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    @Test
    void searchRejectsBlankTag() {
        ResponseStatusException badRequest = assertThrows(ResponseStatusException.class, () -> profileService.searchByTag("  "));
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
    }
}
