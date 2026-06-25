package models.enums;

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

    // متد کمکی برای پیدا کردن سوال بر اساس شماره ورودی کاربر
    public static SecurityQuestion getByNumber(int number) {
        for (SecurityQuestion q : values()) {
            if (q.getNumber() == number) return q;
        }
        return null; // اگر شماره نامعتبر بود
    }
}
