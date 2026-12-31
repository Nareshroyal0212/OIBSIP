package com.oasis.guessing;

public class RoundResult {
    private final int roundNumber;
    private final Difficulty difficulty;
    private final int targetNumber;
    private final int attemptsUsed;
    private final boolean won;

    public RoundResult(int roundNumber, Difficulty difficulty, int targetNumber,
                       int attemptsUsed, boolean won) {
        this.roundNumber = roundNumber;
        this.difficulty = difficulty;
        this.targetNumber = targetNumber;
        this.attemptsUsed = attemptsUsed;
        this.won = won;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getTargetNumber() {
        return targetNumber;
    }

    public int getAttemptsUsed() {
        return attemptsUsed;
    }

    public boolean isWon() {
        return won;
    }

    public String toSummary() {
        if (won) {
            String unit = attemptsUsed == 1 ? "attempt" : "attempts";
            return "Round " + roundNumber + " — guessed in " + attemptsUsed + " " + unit
                    + " [" + difficulty.getLabel() + "]";
        }
        return "Round " + roundNumber + " — lost (number was " + targetNumber + ")"
                + " [" + difficulty.getLabel() + "]";
    }
}
