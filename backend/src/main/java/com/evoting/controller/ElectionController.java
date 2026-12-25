package com.evoting.controller;

import com.evoting.dto.CandidateRequest;
import com.evoting.dto.CandidateResponse;
import com.evoting.dto.ElectionRequest;
import com.evoting.dto.ElectionResponse;
import com.evoting.entity.Election;
import com.evoting.service.ElectionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/elections")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ElectionController {

    private final ElectionService electionService;

    @PostMapping
    public ResponseEntity<ElectionResponse> createElection(
            @Valid @RequestBody ElectionRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(electionService.createElection(request, httpRequest));
    }

    @GetMapping
    public ResponseEntity<Page<ElectionResponse>> getAllElections(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(electionService.getAllElections(pageable));
    }

    @GetMapping("/{electionId}")
    public ResponseEntity<ElectionResponse> getElection(@PathVariable UUID electionId) {
        return ResponseEntity.ok(electionService.getElection(electionId));
    }

    @PatchMapping("/{electionId}/state")
    public ResponseEntity<ElectionResponse> updateElectionState(
            @PathVariable UUID electionId,
            @RequestParam Election.State state,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(electionService.updateElectionState(electionId, state, httpRequest));
    }

    @PostMapping("/{electionId}/candidates")
    public ResponseEntity<CandidateResponse> addCandidate(
            @PathVariable UUID electionId,
            @Valid @RequestBody CandidateRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(electionService.addCandidate(electionId, request, httpRequest));
    }

    @GetMapping("/{electionId}/candidates")
    public ResponseEntity<List<CandidateResponse>> getCandidates(@PathVariable UUID electionId) {
        return ResponseEntity.ok(electionService.getCandidates(electionId));
    }

    @DeleteMapping("/{electionId}/candidates/{candidateId}")
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable UUID electionId,
            @PathVariable UUID candidateId,
            HttpServletRequest httpRequest
    ) {
        electionService.deleteCandidate(electionId, candidateId, httpRequest);
        return ResponseEntity.noContent().build();
    }
}