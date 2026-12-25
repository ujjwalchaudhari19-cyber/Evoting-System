package com.evoting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "mock_gov_ids")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MockGovId {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "id_number", nullable = false, unique = true, length = 100)
    private String idNumber;
}