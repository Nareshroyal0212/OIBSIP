package com.oasis.exam;

public class Question {
    private final int number;
    private final String topic;
    private final String prompt;
    private final String[] options;
    private final int correctIndex;

    public Question(int number, String topic, String prompt, String[] options, int correctIndex) {
        this.number = number;
        this.topic = topic;
        this.prompt = prompt;
        this.options = options.clone();
        this.correctIndex = correctIndex;
    }

    public int getNumber() {
        return number;
    }

    public String getTopic() {
        return topic;
    }

    public String getPrompt() {
        return prompt;
    }

    public String[] getOptions() {
        return options.clone();
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getOptionText(int index) {
        if (index < 0 || index >= options.length) {
            return "Not answered";
        }
        return options[index];
    }
}
