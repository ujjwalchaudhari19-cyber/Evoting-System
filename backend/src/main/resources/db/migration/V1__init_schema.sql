-- E-Voting System Database Schema
-- Flyway Migration V1
-- MySQL 8+

CREATE TABLE users (
    id BINARY(16) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    gov_id VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_VOTER',
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    face_check_done BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE TABLE mock_gov_ids (
    id BINARY(16) PRIMARY KEY,
    id_number VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE elections (
    id BINARY(16) PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    state VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE TABLE candidates (
    id BINARY(16) PRIMARY KEY,
    election_id BINARY(16) NOT NULL,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT fk_candidates_election
        FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE
);

CREATE TABLE voter_status (
    id BINARY(16) PRIMARY KEY,
    user_id BINARY(16) NOT NULL,
    election_id BINARY(16) NOT NULL,
    has_voted BOOLEAN NOT NULL DEFAULT FALSE,
    voted_at DATE,
    CONSTRAINT uk_voter_status_user_election UNIQUE (user_id, election_id),
    CONSTRAINT fk_voter_status_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_voter_status_election
        FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE
);

CREATE TABLE ballot_box (
    id BINARY(16) PRIMARY KEY,
    election_id BINARY(16) NOT NULL,
    candidate_id BINARY(16) NOT NULL,
    encrypted_vote_hash VARCHAR(64) NOT NULL UNIQUE,
    timestamp TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_ballot_box_election
        FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE,
    CONSTRAINT fk_ballot_box_candidate
        FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);

CREATE TABLE audit_log (
    id BINARY(16) PRIMARY KEY,
    actor VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    ip VARCHAR(45),
    timestamp TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_gov_id ON users(gov_id);
CREATE INDEX idx_candidates_election_id ON candidates(election_id);
CREATE INDEX idx_voter_status_user_election ON voter_status(user_id, election_id);
CREATE INDEX idx_ballot_box_election_id ON ballot_box(election_id);
CREATE INDEX idx_ballot_box_encrypted_vote_hash ON ballot_box(encrypted_vote_hash);
CREATE INDEX idx_audit_log_timestamp ON audit_log(timestamp);

INSERT INTO mock_gov_ids (id, id_number) VALUES
(UUID_TO_BIN(UUID()), 'GOV123456789'),
(UUID_TO_BIN(UUID()), 'GOV987654321'),
(UUID_TO_BIN(UUID()), 'GOV111222333'),
(UUID_TO_BIN(UUID()), 'GOV444555666'),
(UUID_TO_BIN(UUID()), 'GOV777888999'),
(UUID_TO_BIN(UUID()), 'GOV000111222'),
(UUID_TO_BIN(UUID()), 'GOV333444555'),
(UUID_TO_BIN(UUID()), 'GOV666777888'),
(UUID_TO_BIN(UUID()), 'GOV999000111'),
(UUID_TO_BIN(UUID()), 'GOV222333444');
