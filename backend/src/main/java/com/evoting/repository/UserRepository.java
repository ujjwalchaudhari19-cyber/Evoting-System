package com.evoting.repository;

import com.evoting.entity.User;
import com.evoting.entity.VoterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByGovId(String govId);

    boolean existsByEmail(String email);

    boolean existsByGovId(String govId);

    Page<User> findByRoleAndApprovedFalse(User.Role role, Pageable pageable);

    Page<User> findByRole(User.Role role, Pageable pageable);

    long countByRoleAndApprovedTrue(User.Role role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT vs FROM VoterStatus vs WHERE vs.user.id = :userId AND vs.election.id = :electionId")
    Optional<VoterStatus> findVoterStatusForUpdate(@Param("userId") UUID userId, @Param("electionId") UUID electionId);
}