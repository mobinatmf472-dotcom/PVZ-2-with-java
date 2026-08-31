package com.workshop.net.payload;

/**
 * جواب ثبت امتیاز MioPoint: رکورد معتبری که سرور نگه می‌دارد + رکورد قبلی +
 * اینکه این دور رکورد را شکست یا نه. سرور فقط وقتی رکورد را به‌روز می‌کند که
 * امتیاز جدید بیشتر از رکورد قبلی باشد (طبق سند فاز ۳).
 */
public class MioPointSubmitResponse {
    public int bestScore;
    public int previousBest;
    public boolean newRecord;

    public MioPointSubmitResponse() {
    }

    public MioPointSubmitResponse(int bestScore, int previousBest, boolean newRecord) {
        this.bestScore = bestScore;
        this.previousBest = previousBest;
        this.newRecord = newRecord;
    }
}
