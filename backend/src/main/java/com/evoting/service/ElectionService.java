package com.evoting.service;

import com.evoting.dto.CandidateRequest;
import com.evoting.dto.CandidateResponse;
import com.evoting.dto.ElectionRequest;
import com.evoting.dto.ElectionResponse;
import com.evoting.dto.VoterElectionStatusResponse;
import com.evoting.entity.Candidate;
import com.evoting.entity.Election;
import com.evoting.exception.ApiException;
import com.evoting.exception.InvalidElectionStateException;
import com.evoting.repository.CandidateRepository;
import com.evoting.repository.ElectionRepository;
import com.evoting.repository.VoterStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoterStatusRepository voterStatusRepository;
    private final ElectionStateMachine stateMachine;
    private final AuditService auditService;

    @Transactional
    public ElectionResponse createElection(ElectionRequest request, HttpServletRequest httpRequest) {
        Election election = Election.builder()
                .title(request.getTitle())
                .state(Election.State.DRAFT)
                .build();
        electionRepository.save(election);

        auditService.log("ADMIN", "ELECTION_CREATED id=" + election.getId() + " title=" + request.getTitle(), httpRequest);

        return ElectionResponse.from(election, 0, 0, List.of());
    }

    public Page<ElectionResponse> getAllElections(Pageable pageable) {
        return electionRepository.findAll(pageable)
                .map(e -> {
                    List<CandidateResponse> candidates = e.getState() == Election.State.LIVE
                            ? candidateRepository.findByElectionId(e.getId()).stream()
                                    .map(c -> CandidateResponse.from(c, 0))
                                    .toList()
                            : null;
                    return ElectionResponse.from(e,
                            candidateRepository.countByElectionId(e.getId()),
                            voterStatusRepository.countByElectionIdAndHasVotedTrue(e.getId()),
                            candidates
                    );
                });
    }

    public ElectionResponse getElection(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        List<CandidateResponse> candidates = candidateRepository.findByElectionId(electionId).stream()
                .map(c -> CandidateResponse.from(c, 0))
                .toList();

        return ElectionResponse.from(election,
                candidateRepository.countByElectionId(electionId),
                voterStatusRepository.countByElectionIdAndHasVotedTrue(electionId),
                candidates
        );
    }

    @Transactional(readOnly = true)
    public VoterElectionStatusResponse getVoterStatus(UUID electionId, UUID userId) {
        electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));
        boolean hasVoted = voterStatusRepository.findByUserIdAndElectionId(userId, electionId)
                .map(status -> Boolean.TRUE.equals(status.getHasVoted()))
                .orElse(false);
        return VoterElectionStatusResponse.builder()
                .electionId(electionId)
                .hasVoted(hasVoted)
                .build();
    }

    @Transactional
    public ElectionResponse updateElectionState(UUID electionId, Election.State newState, HttpServletRequest httpRequest) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        Election.State oldState = election.getState();
        stateMachine.validateTransition(oldState, newState);

        election.setState(newState);
        electionRepository.save(election);

        auditService.log("ADMIN", String.format("ELECTION_STATE_CHANGED id=%s %s->%s", electionId, oldState, newState), httpRequest);

        List<CandidateResponse> candidates = candidateRepository.findByElectionId(electionId).stream()
                .map(c -> CandidateResponse.from(c, 0))
                .toList();

        return ElectionResponse.from(election,
                candidateRepository.countByElectionId(electionId),
                voterStatusRepository.countByElectionIdAndHasVotedTrue(electionId),
                candidates
        );
    }

    @Transactional
    public CandidateResponse addCandidate(UUID electionId, CandidateRequest request, HttpServletRequest httpRequest) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        if (election.getState() != Election.State.DRAFT) {
            throw new InvalidElectionStateException("Can only add candidates in DRAFT state");
        }

        Candidate candidate = Candidate.builder()
                .election(election)
                .name(request.getName())
                .build();
        candidateRepository.save(candidate);

        auditService.log("ADMIN", String.format("CANDIDATE_ADDED election=%s candidate=%s name=%s",
                electionId, candidate.getId(), request.getName()), httpRequest);

        return CandidateResponse.from(candidate, 0);
    }

    public List<CandidateResponse> getCandidates(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        return candidateRepository.findByElectionId(electionId).stream()
                .map(c -> CandidateResponse.from(c, 0))
                .toList();
    }

    @Transactional
    public void deleteCandidate(UUID electionId, UUID candidateId, HttpServletRequest httpRequest) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        if (election.getState() != Election.State.DRAFT) {
            throw new InvalidElectionStateException("Can only delete candidates in DRAFT state");
        }

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> ApiException.notFound("CANDIDATE_NOT_FOUND", "Candidate not found"));

        if (!candidate.getElection().getId().equals(electionId)) {
            throw ApiException.badRequest("CANDIDATE_MISMATCH", "Candidate does not belong to this election");
        }

        candidateRepository.delete(candidate);

        auditService.log("ADMIN", String.format("CANDIDATE_DELETED election=%s candidate=%s", electionId, candidateId), httpRequest);
    }

    public boolean isElectionLive(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));
        return stateMachine.canVote(election.getState());
    }

    public Page<ElectionResponse> getLiveElections(Pageable pageable) {
        return electionRepository.findByState(Election.State.LIVE, pageable)
                .map(e -> {
                    List<CandidateResponse> candidates = candidateRepository.findByElectionId(e.getId()).stream()
                            .map(c -> CandidateResponse.from(c, 0))
                            .toList();
                    return ElectionResponse.from(e,
                            candidateRepository.countByElectionId(e.getId()),
                            voterStatusRepository.countByElectionIdAndHasVotedTrue(e.getId()),
                            candidates
                    );
                });
    }
}