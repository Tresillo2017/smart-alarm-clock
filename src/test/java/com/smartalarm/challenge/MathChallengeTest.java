package com.smartalarm.challenge;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MathChallengeTest {

    @Test
    void correctAnswerVerifies() {
        MathChallenge challenge = new MathChallenge(3, 4, '+');
        assertTrue(challenge.verify(7));
    }

    @Test
    void wrongAnswerFails() {
        MathChallenge challenge = new MathChallenge(3, 4, '+');
        assertFalse(challenge.verify(8));
    }

    @Test
    void attemptCountIncrementsOnWrongAnswer() {
        MathChallenge challenge = new MathChallenge(3, 4, '+');
        challenge.verify(0);
        challenge.verify(0);
        assertEquals(2, challenge.getAttempts());
    }

    @Test
    void isSolvedAfterCorrectAnswer() {
        MathChallenge challenge = new MathChallenge(3, 4, '+');
        challenge.verify(7);
        assertTrue(challenge.isSolved());
    }

    @Test
    void isFailedAfterMaxAttempts() {
        MathChallenge challenge = new MathChallenge(3, 4, '+');
        challenge.verify(0);
        challenge.verify(0);
        challenge.verify(0);
        assertTrue(challenge.isFailed());
    }

    @Test
    void subtractionChallenge() {
        MathChallenge challenge = new MathChallenge(10, 4, '-');
        assertTrue(challenge.verify(6));
    }

    @Test
    void multiplicationChallenge() {
        MathChallenge challenge = new MathChallenge(6, 7, '*');
        assertTrue(challenge.verify(42));
    }

    @Test
    void generatorCreatesEasyChallenge() {
        ChallengeGenerator gen = new ChallengeGenerator();
        MathChallenge challenge = gen.generate(Difficulty.EASY);
        assertNotNull(challenge);
        assertNotNull(challenge.getDescription());
    }
}
