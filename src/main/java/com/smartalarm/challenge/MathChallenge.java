package com.smartalarm.challenge;

public class MathChallenge {

    private static final int MAX_ATTEMPTS = 3;

    private final int operandA;
    private final int operandB;
    private final char operator;
    private final int correctAnswer;
    private int attempts;
    private boolean solved;

    public MathChallenge(int operandA, int operandB, char operator) {
        this.operandA = operandA;
        this.operandB = operandB;
        this.operator = operator;
        this.correctAnswer = compute(operandA, operandB, operator);
        this.attempts = 0;
        this.solved = false;
    }

    private int compute(int a, int b, char op) {
        return switch (op) {
            case '+' -> a + b;
            case '-' -> a - b;
            case '*' -> a * b;
            default -> throw new IllegalArgumentException("Unknown operator: " + op);
        };
    }

    public boolean verify(int answer) {
        if (solved || isFailed()) return false;
        attempts++;
        if (answer == correctAnswer) {
            solved = true;
            return true;
        }
        return false;
    }

    public boolean isSolved() { return solved; }
    public boolean isFailed() { return !solved && attempts >= MAX_ATTEMPTS; }
    public int getAttempts() { return attempts; }

    public String getDescription() {
        return operandA + " " + operator + " " + operandB + " = ?";
    }
}
