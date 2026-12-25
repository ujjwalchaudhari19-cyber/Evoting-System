package com.evoting.controller;

import com.evoting.dto.ElectionResultsResponse;
import com.evoting.service.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/results")
@RequiredArgsConstructor
public class ResultsController {

    private final VoteService voteService;

    @GetMapping("/{electionId}")
    public ResponseEntity<ElectionResultsResponse> getResults(@PathVariable UUID electionId) {
        ElectionResultsResponse response = voteService.getResults(electionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/{electionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ElectionResultsResponse> getAdminResults(@PathVariable UUID electionId) {
        ElectionResultsResponse response = voteService.getResults(electionId);
        return ResponseEntity.ok(response);
    }
}