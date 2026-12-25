package com.evoting.service;

import com.evoting.dto.VoteRequest;
import com.evoting.dto.VoteResponse;
import com.evoting.entity.BallotBox;
import com.evoting.entity.Candidate;
import com.evoting.entity.Election;
import com.evoting.entity.User;
import com.evoting.entity.VoterStatus;
import com.evoting.exception.DoubleVoteException;
import com.evoting.exception.InvalidElectionStateException;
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
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class VoteServiceTest {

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
        String randomSuffix = UUID.randomUUID().toString().substring(0, 8);
        User voter = User.builder()
                .name("Test Voter " + randomSuffix)
                .email("voter_" + randomSuffix + "@test.com")
                .passwordHash("hashed")
                .govId("GOV" + System.nanoTime())
                .role(User.Role.ROLE_VOTER)
                .approved(true)
                .faceCheckDone(true)
                .build();
        return userRepository.save(voter);
    }

    private Election createLiveElection() {
        Election election = Election.builder()
                .title("Test Election")
                .state(Election.State.LIVE)
                .build();
        return electionRepository.save(election);
    }

    private Candidate createCandidate(Election election) {
        Candidate candidate = Candidate.builder()
                .election(election)
                .name("Candidate 1")
                .build();
        return candidateRepository.save(candidate);
    }

    private HttpServletRequest createMockRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        return request;
    }

    @Test
    void castVote_successful_returnsReceipt() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        VoteRequest request = new VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        VoteResponse response = voteService.castVote(request, voter, createMockRequest());

        assertNotNull(response.getReceiptHash());
        assertNotNull(response.getNonce());
        assertEquals(64, response.getReceiptHash().length()); // SHA-256 hex
        assertEquals(64, response.getNonce().length()); // 256-bit hex

        // Verify ballot box entry
        assertEquals(1, ballotBoxRepository.countByElectionId(election.getId()));
    }

    @Test
    void castVote_twice_throwsDoubleVoteException() {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        VoteRequest request = new VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        // First vote succeeds
        voteService.castVote(request, voter, createMockRequest());

        // Second vote should fail
        assertThrows(DoubleVoteException.class, () -> {
            voteService.castVote(request, voter, createMockRequest());
        });

        // Only one ballot should exist
        assertEquals(1, ballotBoxRepository.countByElectionId(election.getId()));
    }

    @Test
    void castVote_concurrent50Requests_exactlyOneSucceeds() throws InterruptedException {
        User voter = createVoter();
        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        VoteRequest request = new VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        int threadCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        AtomicInteger otherErrorCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    voteService.castVote(request, voter, createMockRequest());
                    successCount.incrementAndGet();
                } catch (DoubleVoteException e) {
                    conflictCount.incrementAndGet();
                } catch (Exception e) {
                    otherErrorCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        endLatch.await();
        executor.shutdown();

        assertEquals(1, successCount.get(), "Exactly one vote should succeed");
        assertEquals(threadCount - 1, conflictCount.get(), "All other requests should get conflict");
        assertEquals(0, otherErrorCount.get(), "No other errors expected");

        // Verify database state
        assertEquals(1, ballotBoxRepository.countByElectionId(election.getId()));
    }

    @Test
    void castVote_electionNotLive_throwsInvalidState() {
        User voter = createVoter();
        Election election = Election.builder()
                .title("Draft Election")
                .state(Election.State.DRAFT)
                .build();
        electionRepository.save(election);
        Candidate candidate = createCandidate(election);

        VoteRequest request = new VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        assertThrows(InvalidElectionStateException.class, () -> {
            voteService.castVote(request, voter, createMockRequest());
        });
    }

    @Test
    void castVote_unapprovedVoter_throwsForbidden() {
        User voter = User.builder()
                .name("Unapproved")
                .email("unapproved@test.com")
                .passwordHash("hashed")
                .govId("GOV222333444")
                .role(User.Role.ROLE_VOTER)
                .approved(false)
                .faceCheckDone(true)
                .build();
        userRepository.save(voter);

        Election election = createLiveElection();
        Candidate candidate = createCandidate(election);

        VoteRequest request = new VoteRequest();
        request.setElectionId(election.getId());
        request.setCandidateId(candidate.getId());

        assertThrows(com.evoting.exception.ApiException.class, () -> {
            voteService.castVote(request, voter, createMockRequest());
        });
    }
}