package com.evoting.repository;

import com.evoting.entity.MockGovId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MockGovIdRepository extends JpaRepository<MockGovId, UUID> {

    Optional<MockGovId> findByIdNumber(String idNumber);

    boolean existsByIdNumber(String idNumber);
}