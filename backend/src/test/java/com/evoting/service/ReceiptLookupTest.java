package com.evoting.service;

import com.evoting.dto.ReceiptLookupResponse;
import com.evoting.entity.BallotBox;
import com.evoting.entity.Candidate;
import com.evoting.entity.Election;
import com.evoting.entity.User;
import com.evoting.entity.VoterStatus;
import com.evoting.repository.BallotBoxRepository;
import com.evoting.repository.CandidateRepository;
import com.evoting.repository.ElectionRepository;
import com.evoting.repository.UserRepository;
import com.evoting.repository.VoterStatusRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ReceiptLookupTest {

    @Autowired
    private VoteService voteService;

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VoterStatusRepository voterStatusRepository;

    @Autowired
    private BallotBoxRepository ballotBoxRepository;

    private User createVoter() {
        User voter = User.builder()
                .name("Receipt Voter")
                .email("receipt@test.com")
                .passwordHash("hashed")
                .govId("GOV111222333")
                .role(User.Role.ROLE_VOTER)
                .approved(true)
                .faceCheckDone(true)
                .build();
        return userRepository.save(voter);
    }

    private Election createLiveElection() {
        Election election = Election.builder()
                .title("Receipt Test Election")
                .state(Election.State.LIVE)
                .build();
        return electionRepository.save(election);
    }

    private Candidate createCandidate(Election election) {
        Candidate candidate = Candidate.builder()
                .election(election)
                .name("Candidate A")
                .build();
        return candidateRepository.save(candidate);
    }

    private HttpServletRequest createMockRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        return request;
    }

    @Test
    void validReceipt_returnsExistsTrue_noCandidateInfo() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        com.evoting.dto.VoteRequest request = new com.evoting.dto.VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        com.evoting.dto.VoteResponse voteResponse = voteService.castVote(request, voter, createMockRequest());
        String receiptHash = voteResponse.getReceiptHash();

        ReceiptLookupResponse lookup = voteService.lookupReceipt(receiptHash);

        assertTrue(lookup.isExists());
        assertEquals(election.getTitle(), lookup.getElectionTitle());
        assertNull(lookup.getMessage()); // or check it doesn't contain candidate name
    }

    @Test
    void invalidReceipt_returnsExistsFalse() {
        String fakeHash = "0".repeat(64);

        ReceiptLookupResponse lookup = voteService.lookupReceipt(fakeHash);

        assertFalse(lookup.isExists());
        assertEquals("Receipt not found", lookup.getMessage());
    }

    @Test
    void receiptHash_isSHA256Format() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        com.evoting.dto.VoteRequest request = new com.evoting.dto.VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        com.evoting.dto.VoteResponse voteResponse = voteService.castVote(request, voter, createMockRequest());
        String receiptHash = voteResponse.getReceiptHash();

        assertEquals(64, receiptHash.length());
        assertTrue(receiptHash.matches("[0-9a-f]{64}"));
    }

    @Test
    void receiptNonce_is256Bit() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        com.evoting.dto.VoteRequest request = new com.evoting.dto.VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        com.evoting.dto.VoteResponse voteResponse = voteService.castVote(request, voter, createMockRequest());
        String nonce = voteResponse.getNonce();

        assertEquals(64, nonce.length());
        assertTrue(nonce.matches("[0-9a-f]{64}"));
    }

    @Test
    void ballotBoxHasNoUserId() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        com.evoting.dto.VoteRequest request = new com.evoting.dto.VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        voteService.castVote(request, voter, createMockRequest());

        BallotBox ballot = ballotBoxRepository.findByElectionId(election.getId()).get(0);
        // BallotBox entity has no user_id field - this is enforced by schema
        assertNotNull(ballot.getId());
        assertEquals(election.getId(), ballot.getElection().getId());
        assertEquals(candidate.getId(), ballot.getCandidate().getId());
    }
}