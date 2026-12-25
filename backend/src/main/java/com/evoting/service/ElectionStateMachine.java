package com.evoting.service;

import com.evoting.entity.Election;
import com.evoting.exception.InvalidElectionStateException;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class ElectionStateMachine {

    private static final Set<Election.State> VALID_TRANSITIONS_FROM_DRAFT = EnumSet.of(Election.State.LIVE);
    private static final Set<Election.State> VALID_TRANSITIONS_FROM_LIVE = EnumSet.of(Election.State.PAUSED, Election.State.CLOSED);
    private static final Set<Election.State> VALID_TRANSITIONS_FROM_PAUSED = EnumSet.of(Election.State.LIVE, Election.State.CLOSED);
    private static final Set<Election.State> VALID_TRANSITIONS_FROM_CLOSED = EnumSet.noneOf(Election.State.class);

    public void validateTransition(Election.State from, Election.State to) {
        if (from == to) {
            throw new InvalidElectionStateException("Election is already in " + to + " state");
        }

        Set<Election.State> validTransitions = switch (from) {
            case DRAFT -> VALID_TRANSITIONS_FROM_DRAFT;
            case LIVE -> VALID_TRANSITIONS_FROM_LIVE;
            case PAUSED -> VALID_TRANSITIONS_FROM_PAUSED;
            case CLOSED -> VALID_TRANSITIONS_FROM_CLOSED;
        };

        if (!validTransitions.contains(to)) {
            throw new InvalidElectionStateException(
                    String.format("Invalid state transition: %s -> %s. Valid transitions from %s: %s",
                            from, to, from, validTransitions)
            );
        }
    }

    public boolean canVote(Election.State state) {
        return state == Election.State.LIVE;
    }

    public boolean isFinalState(Election.State state) {
        return state == Election.State.CLOSED;
    }
}