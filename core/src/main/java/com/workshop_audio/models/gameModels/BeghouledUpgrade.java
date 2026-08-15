package com.workshop.models.gameModels;

import com.workshop.models.gameModels.enums.PlantType;

public class BeghouledUpgrade {

    private final PlantType from;
    private final PlantType to;
    private final int sunCost;

    public BeghouledUpgrade(PlantType from, PlantType to, int sunCost) {
        this.from = from;
        this.to = to;
        this.sunCost = sunCost;
    }

    public PlantType getFrom() {
        return from;
    }

    public PlantType getTo() {
        return to;
    }

    public int getSunCost() {
        return sunCost;
    }
}
