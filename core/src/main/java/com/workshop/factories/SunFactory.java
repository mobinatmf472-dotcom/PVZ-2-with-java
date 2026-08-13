package com.workshop.factories;

import com.workshop.models.gameModels.entities.Sun;

public class SunFactory {


     // این متد به دلیل فراخوانی داخلی registerSelf، خود را در لیست بازی ثبت می‌کند.

    public static Sun createRawSunForLoad() {
        return new Sun();
    }
}
