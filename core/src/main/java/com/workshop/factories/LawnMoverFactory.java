package com.workshop.factories;

import com.workshop.models.gameModels.entities.LawnMover;

public class LawnMoverFactory {


    public static LawnMover createLawnMover(int line, double speed) {
        return new LawnMover(line, speed);
    }
}
