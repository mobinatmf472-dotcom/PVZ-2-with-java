package com.workshop.models;

public class Pot {
    private boolean isActive = false;
    private String plantName = null;
    private long lastTakeIn;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public long getLastTakeIn() {
        return lastTakeIn;
    }

    public void setLastTakeIn(long lastTakeIn) {
        this.lastTakeIn = lastTakeIn;
    }
}
