package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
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
class TutoringOfferServiceTest {

    @Mock
    private TutoringOfferRepository offerRepository;

    @Mock
    private TutorProfileRepository profileRepository;

    @InjectMocks
    private TutoringOfferService offerService;

    @Test
    void createChecksOwnerExistsAndMapsResponse() {
        TutorProfile owner = new TutorProfile("Asha Rao", "asha@example.test", "Teaches Java to beginners", List.of("java"));
        owner.setId(1L);

        TutoringOfferCreateRequest request = new TutoringOfferCreateRequest();
        request.setTitle("Java collections practice");
        request.setDescription("Beginner exercises on lists and maps");
        request.setTags(List.of("collections"));
        request.setOwnerId(1L);

        TutoringOffer saved = new TutoringOffer(
                "Java collections practice", "Beginner exercises on lists and maps", List.of("collections"), owner
        );
        saved.setId(10L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(offerRepository.save(any(TutoringOffer.class))).thenReturn(saved);

        TutoringOfferResponse response = offerService.create(request);
        assertEquals(10L, response.getId());
        assertEquals(1L, response.getOwnerId());
        assertEquals("Java collections practice", response.getTitle());

        request.setOwnerId(999L);
        when(profileRepository.findById(999L)).thenReturn(Optional.empty());
        ResponseStatusException notFound = assertThrows(ResponseStatusException.class, () -> offerService.create(request));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    @Test
    void patchPreservesUnchangedFieldsAndRejectsBlankTitle() {
        TutorProfile owner = new TutorProfile("Asha Rao", "asha@example.test", "Bio", List.of("java"));
        owner.setId(1L);
        TutoringOffer existing = new TutoringOffer(
                "Java collections practice", "Beginner exercises on lists and maps", List.of("collections"), owner
        );
        existing.setId(10L);

        when(offerRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(offerRepository.save(any(TutoringOffer.class))).thenAnswer(inv -> inv.getArgument(0));

        TutoringOfferPatchRequest patch = new TutoringOfferPatchRequest();
        patch.setDescription("Updated exercises on ArrayList and HashMap");

        TutoringOfferResponse updated = offerService.patch(10L, patch);
        assertEquals(10L, updated.getId());
        assertEquals("Java collections practice", updated.getTitle());
        assertEquals("Updated exercises on ArrayList and HashMap", updated.getDescription());
        assertEquals(List.of("collections"), updated.getTags());
        assertEquals(1L, updated.getOwnerId());

        TutoringOfferPatchRequest invalidPatch = new TutoringOfferPatchRequest();
        invalidPatch.setTitle("   ");
        ResponseStatusException badRequest = assertThrows(ResponseStatusException.class, () -> offerService.patch(10L, invalidPatch));
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
    }

    @Test
    void findByOwnerIdChecksProfileExistsFirst() {
        TutorProfile owner = new TutorProfile("Asha Rao", "asha@example.test", "Bio", List.of("java"));
        owner.setId(1L);
        TutoringOffer offer = new TutoringOffer(
                "Java collections practice", "Beginner exercises on lists and maps", List.of("collections"), owner
        );
        offer.setId(10L);

        when(profileRepository.existsById(1L)).thenReturn(true);
        when(offerRepository.findByOwner_Id(1L)).thenReturn(List.of(offer));

        List<TutoringOfferResponse> results = offerService.findByOwnerId(1L);
        assertEquals(1, results.size());
        assertEquals(10L, results.get(0).getId());

        when(profileRepository.existsById(99L)).thenReturn(false);
        ResponseStatusException notFound = assertThrows(ResponseStatusException.class, () -> offerService.findByOwnerId(99L));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }
}
