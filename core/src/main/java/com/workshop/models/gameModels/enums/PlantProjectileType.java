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
    HOMING_SPIKE(true);

    private final boolean isLobbed;

    PlantProjectileType(boolean isLobbed) {
        this.isLobbed = isLobbed;
    }

    public boolean isLobbed() {
        return isLobbed;
    }
}
