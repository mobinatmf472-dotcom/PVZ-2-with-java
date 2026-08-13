package com.workshop.models.enums.messages;

public enum GameMechanismErrors {
    NO_PLANT("plant doesn't exist!"),
    NOT_CHOSEN("plant hasn't been chosen!"),
    TILE_IS_FULL("you can't plant hear, tile is full!"),
    INVALID_LOCATION("this location is out of plant vs zombie world! "),
    NOT_ENOUGH_SUN("you don't have enough sun to plant this!"),
    PLANT_ON_COOLDOWN("this plant is still recharging, wait a bit!");

    private final String string;

    GameMechanismErrors(String string) {
        this.string = string;
    }

    public String getString() {
        return string;
    }
}
