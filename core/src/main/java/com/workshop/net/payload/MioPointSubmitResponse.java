package com.workshop.net.payload;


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
