package com.evoting.controller;

import com.evoting.dto.ReceiptLookupResponse;
import com.evoting.dto.VoteRequest;
import com.evoting.dto.VoteResponse;
import com.evoting.entity.User;
import com.evoting.security.CustomUserDetailsService;
import com.evoting.service.VoteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    @PreAuthorize("hasRole('VOTER')")
    public ResponseEntity<VoteResponse> castVote(
            @Valid @RequestBody VoteRequest request,
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            HttpServletRequest httpRequest
    ) {
        if (userDetails == null) {
            throw com.evoting.exception.ApiException.unauthorized("UNAUTHORIZED", "Authentication required");
        }

        VoteResponse response = voteService.castVote(request, userDetails.user(), httpRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/receipt")
    public ResponseEntity<ReceiptLookupResponse> lookupReceipt(@RequestParam String hash) {
        ReceiptLookupResponse response = voteService.lookupReceipt(hash);
        return ResponseEntity.ok(response);
    }
}