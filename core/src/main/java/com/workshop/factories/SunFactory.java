package com.workshop.factories;

import com.workshop.models.gameModels.entities.Sun;

public class SunFactory {


    public static Sun createRawSunForLoad() {
        return new Sun();
    }
}
