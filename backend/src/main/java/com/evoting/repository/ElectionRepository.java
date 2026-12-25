package com.evoting.repository;

import com.evoting.entity.Election;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ElectionRepository extends JpaRepository<Election, UUID> {

    List<Election> findByState(Election.State state);

    Page<Election> findByState(Election.State state, Pageable pageable);

    @Query("SELECT e FROM Election e WHERE e.state IN :states")
    List<Election> findByStateIn(@Param("states") List<Election.State> states);

    Optional<Election> findByIdAndState(UUID id, Election.State state);
}