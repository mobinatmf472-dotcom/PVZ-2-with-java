package models;

import models.gameModels.entities.plants.Plant;

public class Pot {
    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isActive() {
        return isActive;
    }

    private boolean isActive = false;
    private Plant plant = null;
    private long lastTakeIn; // زمان کاشته شدن به صورت ثانیه مطلق (Epoch)
    private int lastTakingAway;

    public Plant getPlant() {
        return plant;
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
    }

    public long getLastTakeIn() {
        return lastTakeIn;
    }

    public void setLastTakeIn(long lastTakeIn) {
        this.lastTakeIn = lastTakeIn;
    }

    public String show() {
        return "Plant Type: " + (plant == null ? "Empty" : plant.getPlantType());
    }
}