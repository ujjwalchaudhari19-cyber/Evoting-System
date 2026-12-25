package com.evoting.service;

import com.evoting.dto.AuthResponse;
import com.evoting.dto.AdminVoterResponse;
import com.evoting.entity.User;
import com.evoting.entity.Election;
import com.evoting.repository.ElectionRepository;
import jakarta.servlet.http.HttpServletRequest;
import com.evoting.exception.ApiException;
import com.evoting.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ElectionRepository electionRepository;
    private final com.evoting.repository.VoterStatusRepository voterStatusRepository;
    private final AuditService auditService;

    public Page<AdminVoterResponse> getPendingVoters(Pageable pageable) {
        return userRepository.findByRoleAndApprovedFalse(User.Role.ROLE_VOTER, pageable)
                .map(AdminVoterResponse::from);
    }

    public Page<AdminVoterResponse> getAllVoters(Pageable pageable) {
        return userRepository.findByRole(User.Role.ROLE_VOTER, pageable)
                .map(AdminVoterResponse::from);
    }

    @Transactional
    public User approveVoter(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));

        if (user.getRole() != User.Role.ROLE_VOTER) {
            throw ApiException.badRequest("NOT_A_VOTER", "User is not a voter");
        }

        if (user.getApproved()) {
            throw ApiException.badRequest("ALREADY_APPROVED", "Voter already approved");
        }

        if (!user.getFaceCheckDone()) {
            throw ApiException.badRequest("FACE_CHECK_REQUIRED", "Voter must complete face check before approval");
        }

        user.setApproved(true);
        return userRepository.save(user);
    }

    @Transactional
    public User deleteVoter(UUID userId, HttpServletRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));

        if (user.getRole() != User.Role.ROLE_VOTER) {
            throw ApiException.badRequest("NOT_A_VOTER", "User is not a voter");
        }

        userRepository.delete(user);
        auditService.log("ADMIN", "VOTER_DELETED id=" + userId, request);
        return user;
    }

    @Transactional
    public int deleteAllVotersAfterResults(UUID electionId, HttpServletRequest request) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));
        if (election.getState() != Election.State.CLOSED) {
            throw ApiException.badRequest("RESULTS_NOT_FINAL", "Voter cleanup is available only after the election is CLOSED and results are available");
        }

        var voters = userRepository.findByRole(User.Role.ROLE_VOTER, Pageable.unpaged()).getContent();
        if (!voters.isEmpty()) {
            java.util.List<UUID> voterIds = voters.stream().map(User::getId).toList();
            voterStatusRepository.deleteByUserIdIn(voterIds);
            userRepository.deleteAll(voters);
        }
        auditService.log("ADMIN", "ALL_VOTERS_DELETED_AFTER_RESULTS election=" + electionId + " count=" + voters.size(), request);
        return voters.size();
    }
}