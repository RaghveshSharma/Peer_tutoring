package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService offerService;

    public TutoringOfferController(TutoringOfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        TutoringOfferResponse response = offerService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TutoringOfferResponse>> findAll() {
        return ResponseEntity.ok(offerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request
    ) {
        return ResponseEntity.ok(offerService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> patch(
            @PathVariable Long id,
            @RequestBody TutoringOfferPatchRequest request
    ) {
        return ResponseEntity.ok(offerService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TutoringOfferResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(offerService.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<TutoringOfferResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(offerService.findByOwnerId(ownerId));
    }
}
