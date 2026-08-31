package com.workshop.models.gameModels.enums;

public enum PlantProjectileType {
    PEA(false),
    SNOW_PEA(false),
    FIRE_PEA(false),
    POISON_PEA(false),
    SPIKE(false),
    SPORE(false),
    FUME(false),
    PLASMA(false),
    BULB(false),
    BULB_FOOD_EFFECT(false),
    BULB_BLUE(false),
    BULB_ORANGE(false),
    SPLIT_PEA(false),
    THREE_PEA(false),
    STAR(false),
    DIAGONAL_PEA(false),
    GRAPE(false),

    CABBAGE(true),
    KERNEL(true),
    BUTTER(true),
    MELON(true),
    WINTER_MELON(true),
    PEPPER(true),
    MAGIC(true),
    LIGHTNING(true),
    HOMING_SPIKE(true),
    CHOMPER_BITE(true);

    private final boolean isLobbed;

    PlantProjectileType(boolean isLobbed) {
        this.isLobbed = isLobbed;
    }

    public boolean isLobbed() {
        return isLobbed;
    }

    public boolean isStraightShooter() {
        switch (this) {
            case PEA:
            case SNOW_PEA:
            case FIRE_PEA:
            case POISON_PEA:
            case SPLIT_PEA:
            case THREE_PEA:
            case STAR:
            case DIAGONAL_PEA:
            case PLASMA:
            case BULB:
            case BULB_FOOD_EFFECT:
            case BULB_BLUE:
            case BULB_ORANGE:
            case SPORE:
                return true;
            default:
                return false;
        }
    }
}
