package com.workshop.models.enums;

public enum SecurityQuestion {
    FATHER_NAME(1, "What is your father's name?"),
    FIRST_PET(2, "What was your first pet's name?"),
    BORN_CITY(3, "Which city were you born in?");

    private final int number;
    private final String questionText;

    SecurityQuestion(int number, String questionText) {
        this.number = number;
        this.questionText = questionText;
    }

    public int getNumber() { return number; }
    public String getQuestionText() { return questionText; }

    public static SecurityQuestion getByNumber(int number) {
        for (SecurityQuestion securityQuestion : values()) {
            if (securityQuestion.getNumber() == number) return securityQuestion;
        }
        return null;
    }
}
