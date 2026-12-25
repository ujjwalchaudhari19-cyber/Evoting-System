package com.evoting.repository;

import com.evoting.entity.BallotBox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BallotBoxRepository extends JpaRepository<BallotBox, UUID> {

    List<BallotBox> findByElectionId(UUID electionId);

    long countByElectionId(UUID electionId);

    long countByElectionIdAndCandidateId(UUID electionId, UUID candidateId);

    Optional<BallotBox> findByEncryptedVoteHash(String encryptedVoteHash);

    @Query("SELECT COUNT(bb) FROM BallotBox bb WHERE bb.election.id = :electionId AND bb.candidate.id = :candidateId")
    long countVotesForCandidate(@Param("electionId") UUID electionId, @Param("candidateId") UUID candidateId);
}