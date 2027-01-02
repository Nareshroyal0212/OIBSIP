package com.oasis.exam;

import java.util.Arrays;
import java.util.List;

public class ExamSession {
    private final List<Question> questions;
    private final int[] selectedAnswers;
    private final int totalSeconds;
    private int remainingSeconds;
    private int elapsedSeconds;
    private boolean autoSubmitted;

    public ExamSession(List<Question> questions, int durationMinutes) {
        this.questions = questions;
        this.selectedAnswers = new int[questions.size()];
        Arrays.fill(this.selectedAnswers, -1);
        this.totalSeconds = durationMinutes * 60;
        this.remainingSeconds = this.totalSeconds;
        this.elapsedSeconds = 0;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public int getQuestionCount() {
        return questions.size();
    }

    public void setAnswer(int questionIndex, int optionIndex) {
        selectedAnswers[questionIndex] = optionIndex;
    }

    public int getAnswer(int questionIndex) {
        return selectedAnswers[questionIndex];
    }

    public int getAnsweredCount() {
        int count = 0;
        for (int ans : selectedAnswers) {
            if (ans >= 0) {
                count++;
            }
        }
        return count;
    }

    public int getUnansweredCount() {
        return questions.size() - getAnsweredCount();
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean tickOneSecond() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            elapsedSeconds++;
        }
        return remainingSeconds <= 0;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public boolean isAutoSubmitted() {
        return autoSubmitted;
    }

    public void markAutoSubmitted() {
        this.autoSubmitted = true;
    }

    public int getCorrectCount() {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswers[i] == questions.get(i).getCorrectIndex()) {
                correct++;
            }
        }
        return correct;
    }

    public int getIncorrectCount() {
        int wrong = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswers[i] >= 0 && selectedAnswers[i] != questions.get(i).getCorrectIndex()) {
                wrong++;
            }
        }
        return wrong;
    }

    public static String formatSeconds(int seconds) {
        int clamped = Math.max(0, seconds);
        int mins = clamped / 60;
        int secs = clamped % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
