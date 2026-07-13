package models.gameModels.entities.plants.foodEffects;

import models.gameModels.entities.plants.Plant;

public interface PlantFoodEffect {
    void executeEffect(Plant plant);
    String  update(Plant plant);
    boolean isFinished();
    void reset();

    /**
     * افزایش مدت/خروجی افکت بر حسب تیک (آپگرید لول ۲ مینت‌ها: Duration +1s).
     * پیش‌فرض: بدون اثر (برای افکت‌های لحظه‌ای).
     */
    default void extendDuration(int ticks) {}
}