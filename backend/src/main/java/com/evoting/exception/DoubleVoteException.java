package com.evoting.exception;

import org.springframework.http.HttpStatus;

public class DoubleVoteException extends ApiException {

    public DoubleVoteException(String message) {
        super(HttpStatus.CONFLICT, "DOUBLE_VOTE", message);
    }

    public DoubleVoteException() {
        this("You have already voted in this election");
    }
}