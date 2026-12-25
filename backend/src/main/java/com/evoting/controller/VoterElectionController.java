package com.evoting.controller;

import com.evoting.dto.ElectionResponse;
import com.evoting.dto.VoterElectionStatusResponse;
import com.evoting.security.CustomUserDetailsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.evoting.service.ElectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/elections")
@RequiredArgsConstructor
public class VoterElectionController {

    private final ElectionService electionService;

    @GetMapping
    public ResponseEntity<Page<ElectionResponse>> getLiveElections(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(electionService.getLiveElections(pageable));
    }

    @GetMapping("/{electionId}")
    public ResponseEntity<ElectionResponse> getElection(@PathVariable UUID electionId) {
        return ResponseEntity.ok(electionService.getElection(electionId));
    }

    @GetMapping("/{electionId}/status")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('VOTER')")
    public ResponseEntity<VoterElectionStatusResponse> getVoterStatus(
            @PathVariable UUID electionId,
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw com.evoting.exception.ApiException.unauthorized("UNAUTHORIZED", "Authentication required");
        }
        return ResponseEntity.ok(electionService.getVoterStatus(electionId, userDetails.getId()));
    }
}