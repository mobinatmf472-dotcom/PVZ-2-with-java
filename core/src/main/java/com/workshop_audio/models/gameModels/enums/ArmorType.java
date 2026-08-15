package com.workshop.models.gameModels.enums;

public enum ArmorType {
    CONE(370, false),
    BUCKET(1100, true),
    BLOCK(2200, false),
    CHAIN_MAIL(1600, true),
    HELMET(1600, true),
    NEWSPAPER(800, false),
    BARREL(700, false),
    ARCADE_MACHINE(1290, false),
    ICE_BLOCK(700, false);

    private final int hp;
    private final boolean isMetallic;

    ArmorType(int hp, boolean isMetallic) {
        this.hp = hp;
        this.isMetallic = isMetallic;
    }

    public int getHp() {
        return hp;
    }

    public boolean isMetallic() {
        return isMetallic;
    }
}
