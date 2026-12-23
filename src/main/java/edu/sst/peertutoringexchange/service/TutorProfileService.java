package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class TutorProfileService {

    private final TutorProfileRepository profileRepository;

    public TutorProfileService(TutorProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile(
                request.getName().trim(),
                email,
                request.getBio(),
                TagHelper.cleanTags(request.getTags())
        );

        TutorProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return toResponseList(profileRepository.findAll());
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        TutorProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfileOrThrow(id);
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, id);

        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio());
        profile.setTags(TagHelper.cleanTags(request.getTags()));

        TutorProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfileOrThrow(id);

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
            }
            profile.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }
            String email = request.getEmail().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        if (request.getTags() != null) {
            profile.setTags(TagHelper.cleanTags(request.getTags()));
        }

        TutorProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag query parameter is required");
        }
        return toResponseList(profileRepository.findDistinctByTag(tag.trim()));
    }

    private TutorProfile getProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
    }

    private List<TutorProfileResponse> toResponseList(List<TutorProfile> profiles) {
        List<TutorProfileResponse> result = new ArrayList<>();
        for (TutorProfile profile : profiles) {
            result.add(toResponse(profile));
        }
        return result;
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new ArrayList<>(profile.getTags())
        );
    }
}
