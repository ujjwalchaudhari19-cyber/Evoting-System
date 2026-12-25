package com.evoting.controller;

import com.evoting.dto.AuthResponse;
import com.evoting.dto.AdminVoterResponse;
import com.evoting.entity.User;
import com.evoting.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/voters/pending")
    public ResponseEntity<Page<AdminVoterResponse>> getPendingVoters(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getPendingVoters(pageable));
    }

    @GetMapping("/voters")
    public ResponseEntity<Page<AdminVoterResponse>> getAllVoters(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getAllVoters(pageable));
    }

    @PostMapping("/voters/{userId}/approve")
    public ResponseEntity<AuthResponse.UserInfo> approveVoter(@PathVariable UUID userId) {
        User user = adminService.approveVoter(userId);
        return ResponseEntity.ok(AuthResponse.UserInfo.from(user));
    }

    @DeleteMapping("/voters/{userId}/reject")
    public ResponseEntity<Void> rejectVoter(@PathVariable UUID userId, HttpServletRequest request) {
        adminService.deleteVoter(userId, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/voters/cleanup/{electionId}")
    public ResponseEntity<Void> deleteAllVotersAfterResults(
            @PathVariable UUID electionId,
            HttpServletRequest request
    ) {
        adminService.deleteAllVotersAfterResults(electionId, request);
        return ResponseEntity.noContent().build();
    }
}