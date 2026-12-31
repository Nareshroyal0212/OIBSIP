package com.oasis.guessing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameEngine {
    public enum GuessStatus {
        TOO_HIGH,
        TOO_LOW,
        CORRECT,
        LOST
    }

    public static final class GuessOutcome {
        private final GuessStatus status;
        private final String message;
        private final int targetNumber;

        GuessOutcome(GuessStatus status, String message, int targetNumber) {
            this.status = status;
            this.message = message;
            this.targetNumber = targetNumber;
        }

        public GuessStatus getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public int getTargetNumber() {
            return targetNumber;
        }
    }

    private final Random random = new Random();
    private final List<Integer> currentGuesses = new ArrayList<>();
    private final List<RoundResult> history = new ArrayList<>();

    private Difficulty difficulty = Difficulty.MEDIUM;
    private int roundNumber = 0;
    private int targetNumber;
    private int attemptsUsed;
    private boolean roundActive;

    public GameEngine() {
        startNewRound(Difficulty.MEDIUM);
    }

    public void startNewRound(Difficulty selectedDifficulty) {
        this.difficulty = selectedDifficulty;
        this.roundNumber++;
        this.targetNumber = difficulty.getMin()
                + random.nextInt(difficulty.getMax() - difficulty.getMin() + 1);
        this.attemptsUsed = 0;
        this.currentGuesses.clear();
        this.roundActive = true;
    }

    public GuessOutcome submitGuess(int guess) {
        if (!roundActive) {
            throw new IllegalStateException("No active round. Start a new round first.");
        }
        attemptsUsed++;
        currentGuesses.add(guess);

        if (guess == targetNumber) {
            roundActive = false;
            history.add(new RoundResult(roundNumber, difficulty, targetNumber, attemptsUsed, true));
            return new GuessOutcome(GuessStatus.CORRECT, "Correct!", targetNumber);
        }

        if (attemptsUsed >= difficulty.getMaxAttempts()) {
            roundActive = false;
            history.add(new RoundResult(roundNumber, difficulty, targetNumber, attemptsUsed, false));
            return new GuessOutcome(
                    GuessStatus.LOST,
                    "You Lost! The number was " + targetNumber + ".",
                    targetNumber
            );
        }

        if (guess > targetNumber) {
            return new GuessOutcome(GuessStatus.TOO_HIGH, "Too High!", targetNumber);
        }
        return new GuessOutcome(GuessStatus.TOO_LOW, "Too Low!", targetNumber);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getAttemptsUsed() {
        return attemptsUsed;
    }

    public int getRemainingAttempts() {
        return difficulty.getMaxAttempts() - attemptsUsed;
    }

    public int getMaxAttempts() {
        return difficulty.getMaxAttempts();
    }

    public boolean isRoundActive() {
        return roundActive;
    }

    public List<Integer> getCurrentGuesses() {
        return Collections.unmodifiableList(currentGuesses);
    }

    public List<RoundResult> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public int getWins() {
        int wins = 0;
        for (RoundResult r : history) {
            if (r.isWon()) {
                wins++;
            }
        }
        return wins;
    }

    public Integer getBestAttempts() {
        Integer best = null;
        for (RoundResult r : history) {
            if (r.isWon() && (best == null || r.getAttemptsUsed() < best)) {
                best = r.getAttemptsUsed();
            }
        }
        return best;
    }
}
