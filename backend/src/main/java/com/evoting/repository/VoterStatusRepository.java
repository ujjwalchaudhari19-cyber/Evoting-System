package com.evoting.repository;

import com.evoting.entity.VoterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoterStatusRepository extends JpaRepository<VoterStatus, UUID> {

    Optional<VoterStatus> findByUserIdAndElectionId(UUID userId, UUID electionId);

    boolean existsByUserIdAndElectionId(UUID userId, UUID electionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT vs FROM VoterStatus vs WHERE vs.user.id = :userId AND vs.election.id = :electionId")
    Optional<VoterStatus> findByUserIdAndElectionIdForUpdate(@Param("userId") UUID userId, @Param("electionId") UUID electionId);

    long countByElectionIdAndHasVotedTrue(UUID electionId);

    long countByElectionId(UUID electionId);

    void deleteByUserIdIn(java.util.List<UUID> userIds);
}