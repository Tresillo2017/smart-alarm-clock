package com.smartalarm.challenge;

import java.util.Random;

public class ChallengeGenerator {

    private final Random random = new Random();
    private static final char[] OPERATORS = {'+', '-', '*'};

    public MathChallenge generate(Difficulty difficulty) {
        int max = switch (difficulty) {
            case EASY -> 10;
            case MEDIUM -> 50;
            case HARD -> 100;
        };
        int a = random.nextInt(max) + 1;
        int b = random.nextInt(max) + 1;
        char op = OPERATORS[random.nextInt(OPERATORS.length)];
        if (op == '-' && b > a) { int tmp = a; a = b; b = tmp; }
        return new MathChallenge(a, b, op);
    }
}
