package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository, TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = getOwnerOrThrow(request.getOwnerId());

        TutoringOffer offer = new TutoringOffer(
                request.getTitle().trim(),
                request.getDescription().trim(),
                TagHelper.cleanTags(request.getTags()),
                owner
        );

        TutoringOffer saved = offerRepository.save(offer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return toResponseList(offerRepository.findAll());
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        TutoringOffer offer = getOfferOrThrow(id);
        return toResponse(offer);
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);
        TutorProfile owner = getOwnerOrThrow(request.getOwnerId());

        offer.setTitle(request.getTitle().trim());
        offer.setDescription(request.getDescription().trim());
        offer.setTags(TagHelper.cleanTags(request.getTags()));
        offer.setOwner(owner);

        TutoringOffer saved = offerRepository.save(offer);
        return toResponse(saved);
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }
            offer.setTitle(request.getTitle().trim());
        }

        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be blank");
            }
            offer.setDescription(request.getDescription().trim());
        }

        if (request.getTags() != null) {
            offer.setTags(TagHelper.cleanTags(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            offer.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        TutoringOffer saved = offerRepository.save(offer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag query parameter is required");
        }
        return toResponseList(offerRepository.findDistinctByTag(tag.trim()));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found");
        }
        return toResponseList(offerRepository.findByOwner_Id(ownerId));
    }

    private TutoringOffer getOfferOrThrow(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutoring offer not found"));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }

    private List<TutoringOfferResponse> toResponseList(List<TutoringOffer> offers) {
        List<TutoringOfferResponse> result = new ArrayList<>();
        for (TutoringOffer offer : offers) {
            result.add(toResponse(offer));
        }
        return result;
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                new ArrayList<>(offer.getTags()),
                offer.getOwner().getId()
        );
    }
}
