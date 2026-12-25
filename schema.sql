USE evoting;

DROP TABLE IF EXISTS votes;
DROP TABLE IF EXISTS candidates;
DROP TABLE IF EXISTS voters;

CREATE TABLE users (
    id BINARY(16) NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    gov_id VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    approved BOOLEAN NOT NULL,
    face_check_done BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    UNIQUE KEY uk_users_gov_id (gov_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE elections (
    id BINARY(16) NOT NULL,
    title VARCHAR(500) NOT NULL,
    state VARCHAR(10) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE candidates (
    id BINARY(16) NOT NULL,
    election_id BINARY(16) NOT NULL,
    name VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_candidates_election
        FOREIGN KEY (election_id) REFERENCES elections (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE voter_status (
    id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    election_id BINARY(16) NOT NULL,
    has_voted BOOLEAN NOT NULL,
    voted_at DATE NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_voter_status_user_election UNIQUE (user_id, election_id),
    CONSTRAINT fk_voter_status_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT fk_voter_status_election
        FOREIGN KEY (election_id) REFERENCES elections (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ballot_box (
    id BINARY(16) NOT NULL,
    election_id BINARY(16) NOT NULL,
    candidate_id BINARY(16) NOT NULL,
    encrypted_vote_hash VARCHAR(64) NOT NULL,
    `timestamp` TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ballot_box_encrypted_vote_hash (encrypted_vote_hash),
    CONSTRAINT fk_ballot_box_election
        FOREIGN KEY (election_id) REFERENCES elections (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT fk_ballot_box_candidate
        FOREIGN KEY (candidate_id) REFERENCES candidates (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_log (
    id BINARY(16) NOT NULL,
    actor VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    ip VARCHAR(45) NULL,
    `timestamp` TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mock_gov_ids (
    id BINARY(16) NOT NULL,
    id_number VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_mock_gov_ids_id_number (id_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
