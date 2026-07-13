package factories;

import models.gameModels.entities.Sun;

public class SunFactory {

    /**
     * ساخت یک شیء خورشید کاملاً خام و اولیه برای سیستم لود.
     * این متد به دلیل فراخوانی داخلی registerSelf، خود را در لیست بازی ثبت می‌کند.
     */
    public static Sun createRawSunForLoad() {
        return new Sun();
    }
}
