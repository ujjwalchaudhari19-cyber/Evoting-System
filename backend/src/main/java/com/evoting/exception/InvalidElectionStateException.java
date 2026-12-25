package com.evoting.exception;

import com.evoting.entity.Election;
import org.springframework.http.HttpStatus;

public class InvalidElectionStateException extends ApiException {

    public InvalidElectionStateException(String message) {
        super(HttpStatus.BAD_REQUEST, "INVALID_ELECTION_STATE", message);
    }

    public InvalidElectionStateException(Election.State currentState, Election.State requiredState) {
        this(String.format("Election is in %s state, required %s", currentState, requiredState));
    }
}