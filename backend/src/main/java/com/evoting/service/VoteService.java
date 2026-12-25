package com.evoting.service;

import com.evoting.dto.ReceiptLookupResponse;
import com.evoting.dto.VoteRequest;
import com.evoting.dto.VoteResponse;
import com.evoting.entity.BallotBox;
import com.evoting.entity.Candidate;
import com.evoting.entity.Election;
import com.evoting.entity.User;
import com.evoting.entity.VoterStatus;
import com.evoting.exception.ApiException;
import com.evoting.exception.DoubleVoteException;
import com.evoting.exception.InvalidElectionStateException;
import com.evoting.repository.BallotBoxRepository;
import com.evoting.repository.CandidateRepository;
import com.evoting.repository.ElectionRepository;
import com.evoting.repository.UserRepository;
import com.evoting.repository.VoterStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoteService {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoterStatusRepository voterStatusRepository;
    private final BallotBoxRepository ballotBoxRepository;
    private final UserRepository userRepository;
    private final ElectionStateMachine stateMachine;
    private final AuditService auditService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String SHA_256 = "SHA-256";

    /**
     * Vote flow implementation (single @Transactional method):
     * 1. Authenticated voter, approved, face_check_done = true, election state == LIVE
     * 2. SELECT voter_status row with @Lock(LockModeType.PESSIMISTIC_WRITE)
     * 3. If has_voted == true -> throw DoubleVoteException -> HTTP 409
     * 4. Set has_voted = true
     * 5. Insert into ballot_box (no user reference)
     * 6. Generate receipt as specified
     * 7. Commit, release lock, return receipt
     */
    @Transactional
    public VoteResponse castVote(VoteRequest request, User voter, HttpServletRequest httpRequest) {
        User managedVoter = userRepository.findById(voter.getId())
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "Voter not found"));

        // 1. Validate voter eligibility
        validateVoterEligibility(managedVoter);

        // 2. Validate election and candidate
        Election election = electionRepository.findById(request.getElectionId())
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        if (!stateMachine.canVote(election.getState())) {
            throw new InvalidElectionStateException(election.getState(), Election.State.LIVE);
        }

        Candidate candidate = candidateRepository.findById(request.getCandidateId())
                .orElseThrow(() -> ApiException.notFound("CANDIDATE_NOT_FOUND", "Candidate not found"));

        if (!candidate.getElection().getId().equals(election.getId())) {
            throw ApiException.badRequest("CANDIDATE_MISMATCH", "Candidate does not belong to this election");
        }

        // 3. Lock voter_status row with PESSIMISTIC_WRITE
        Optional<VoterStatus> voterStatusOpt = voterStatusRepository.findByUserIdAndElectionIdForUpdate(
                managedVoter.getId(), election.getId());

        VoterStatus voterStatus = voterStatusOpt.orElseGet(() -> {
            VoterStatus vs = VoterStatus.builder()
                    .user(managedVoter)
                    .election(election)
                    .hasVoted(false)
                    .build();
            return voterStatusRepository.save(vs);
        });

        // 4. Check double vote
        if (voterStatus.getHasVoted()) {
            throw new DoubleVoteException();
        }

        // 5. Mark as voted (voted_at truncated to DAY for privacy - prevents timing correlation)
        voterStatus.setHasVoted(true);
        voterStatus.setVotedAt(java.time.LocalDate.now()); // Truncated to DAY
        voterStatusRepository.save(voterStatus);

        // 6. Generate receipt
        String nonce = generateNonce();
        String receiptHash = generateReceiptHash(nonce, election.getId(), candidate.getId());

        // 7. Insert into ballot_box (no user reference, timestamp truncated to HOUR for privacy)
        BallotBox ballot = BallotBox.builder()
                .election(election)
                .candidate(candidate)
                .encryptedVoteHash(receiptHash)
                .timestamp(OffsetDateTime.now().truncatedTo(ChronoUnit.HOURS))
                .build();
        ballotBoxRepository.save(ballot);

        // 8. Audit log (no candidate info in vote event per privacy requirements)
        auditService.logVote(election.getId(), httpRequest);

        log.info("Vote cast successfully: election={}", election.getId());

        return VoteResponse.builder()
                .receiptHash(receiptHash)
                .nonce(nonce) // Show nonce to voter ONCE
                .timestamp(OffsetDateTime.now())
                .message("Vote cast successfully. Save your receipt nonce: " + nonce)
                .build();
    }

    /**
     * Generates a cryptographically secure random 256-bit nonce.
     * Receipt = SHA-256(nonce || election_id || candidate_id)
     * Only the hash is stored in ballot_box.encrypted_vote_hash.
     * The nonce is shown to the voter ONCE.
     * Public lookup: voter provides receipt hash, system verifies existence.
     */
    private String generateNonce() {
        byte[] nonceBytes = new byte[32]; // 256 bits
        SECURE_RANDOM.nextBytes(nonceBytes);
        return bytesToHex(nonceBytes);
    }

    private String generateReceiptHash(String nonce, UUID electionId, UUID candidateId) {
        String input = nonce + electionId.toString() + candidateId.toString();
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA_256);
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void validateVoterEligibility(User voter) {
        if (!voter.getApproved()) {
            throw ApiException.forbidden("NOT_APPROVED", "Voter registration not approved by admin");
        }
        if (!voter.getFaceCheckDone()) {
            throw ApiException.forbidden("FACE_CHECK_REQUIRED", "Face check not completed");
        }
        if (voter.getRole() != User.Role.ROLE_VOTER) {
            throw ApiException.forbidden("NOT_A_VOTER", "Only voters can cast votes");
        }
    }

    /**
     * Public receipt lookup - no authentication required.
     * Verifies if a receipt hash exists in the ballot box.
     * Returns only existence and election title, NO candidate information.
     */
    @Transactional(readOnly = true)
    public ReceiptLookupResponse lookupReceipt(String receiptHash) {
        Optional<BallotBox> ballotOpt = ballotBoxRepository.findByEncryptedVoteHash(receiptHash);

        if (ballotOpt.isEmpty()) {
            return ReceiptLookupResponse.builder()
                    .exists(false)
                    .message("Receipt not found")
                    .build();
        }

        BallotBox ballot = ballotOpt.get();
        return ReceiptLookupResponse.builder()
                .exists(true)
                .electionTitle(ballot.getElection().getTitle())
                .message(null)
                .build();
    }

    /**
     * Get election results for live dashboard.
     * Tallies are hidden until election is CLOSED.
     * Turnout can be shown live.
     */
    public com.evoting.dto.ElectionResultsResponse getResults(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        long totalVotes = ballotBoxRepository.countByElectionId(electionId);
        long totalEligible = userRepository.countByRoleAndApprovedTrue(User.Role.ROLE_VOTER);

        double turnoutPercentage = totalEligible > 0 ? (double) totalVotes / totalEligible * 100 : 0;

        boolean talliesVisible = election.getState() == Election.State.CLOSED;

        var candidateResults = candidateRepository.findByElectionId(electionId).stream()
                .map(candidate -> {
                    long votes = ballotBoxRepository.countByElectionIdAndCandidateId(electionId, candidate.getId());
                    double percentage = totalVotes > 0 ? (double) votes / totalVotes * 100 : 0;
                    return com.evoting.dto.ElectionResultsResponse.CandidateResult.builder()
                            .candidateId(candidate.getId())
                            .candidateName(candidate.getName())
                            .votes(talliesVisible ? votes : 0) // Hide tallies until CLOSED
                            .percentage(talliesVisible ? percentage : 0)
                            .build();
                })
                .toList();

        return com.evoting.dto.ElectionResultsResponse.builder()
                .electionId(election.getId())
                .electionTitle(election.getTitle())
                .state(election.getState())
                .totalVotes(totalVotes)
                .eligibleVoters(totalEligible)
                .turnoutPercentage(turnoutPercentage)
                .candidates(candidateResults)
                .talliesVisible(talliesVisible)
                .build();
    }
}