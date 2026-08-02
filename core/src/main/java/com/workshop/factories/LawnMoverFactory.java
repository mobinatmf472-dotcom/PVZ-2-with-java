package com.workshop.factories;

import models.gameModels.entities.LawnMover;

public class LawnMoverFactory {


     // ساخت یک ماشین چمن‌زنی خام برای یک لاین مشخص.

    public static LawnMover createLawnMover(int line, double speed) {
        return new LawnMover(line, speed);
    }
}
