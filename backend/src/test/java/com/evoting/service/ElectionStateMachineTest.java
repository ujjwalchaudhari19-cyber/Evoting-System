package com.evoting.service;

import com.evoting.entity.Election;
import com.evoting.exception.InvalidElectionStateException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ElectionStateMachineTest {

    private final ElectionStateMachine stateMachine = new ElectionStateMachine();

    @Test
    void validTransitions_fromDraft() {
        assertDoesNotThrow(() -> stateMachine.validateTransition(Election.State.DRAFT, Election.State.LIVE));
    }

    @Test
    void validTransitions_fromLive() {
        assertDoesNotThrow(() -> stateMachine.validateTransition(Election.State.LIVE, Election.State.PAUSED));
        assertDoesNotThrow(() -> stateMachine.validateTransition(Election.State.LIVE, Election.State.CLOSED));
    }

    @Test
    void validTransitions_fromPaused() {
        assertDoesNotThrow(() -> stateMachine.validateTransition(Election.State.PAUSED, Election.State.LIVE));
        assertDoesNotThrow(() -> stateMachine.validateTransition(Election.State.PAUSED, Election.State.CLOSED));
    }

    @Test
    void invalidTransitions_fromDraft() {
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.DRAFT, Election.State.PAUSED));
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.DRAFT, Election.State.CLOSED));
    }

    @Test
    void invalidTransitions_fromLive() {
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.LIVE, Election.State.DRAFT));
    }

    @Test
    void invalidTransitions_fromPaused() {
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.PAUSED, Election.State.DRAFT));
    }

    @Test
    void invalidTransitions_fromClosed() {
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.CLOSED, Election.State.DRAFT));
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.CLOSED, Election.State.LIVE));
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.CLOSED, Election.State.PAUSED));
    }

    @Test
    void sameState_throws() {
        assertThrows(InvalidElectionStateException.class, () -> stateMachine.validateTransition(Election.State.LIVE, Election.State.LIVE));
    }

    @Test
    void canVote_onlyLive() {
        assertTrue(stateMachine.canVote(Election.State.LIVE));
        assertFalse(stateMachine.canVote(Election.State.DRAFT));
        assertFalse(stateMachine.canVote(Election.State.PAUSED));
        assertFalse(stateMachine.canVote(Election.State.CLOSED));
    }

    @Test
    void isFinalState_onlyClosed() {
        assertTrue(stateMachine.isFinalState(Election.State.CLOSED));
        assertFalse(stateMachine.isFinalState(Election.State.DRAFT));
        assertFalse(stateMachine.isFinalState(Election.State.LIVE));
        assertFalse(stateMachine.isFinalState(Election.State.PAUSED));
    }
}