package com.workshop.models.gameStrategies;

import com.workshop.models.gameModels.entities.plants.Plant;

public interface GameStrategy {

    public void setUpSurrounding();
    public String spawnZombies();
    public boolean checkWining();
    public String sunMaking();
    public void onTick(float delta);
    public void handleSurroundingEffect(float delta);

    default String checkLosing() {
        return null;
    }

    default void onPlantDying(Plant plant) {
    }

    // پیامِ «موج اول/آخر داره میاد» را (اگر همین فریم تولید شده باشد) برمی‌گرداند
    // و آن را مصرف‌شده علامت می‌زند؛ تنها این پیام مجاز است در گرافیک روی صفحه
    // نشان داده شود، نه بقیه‌ی پیام‌های ریزِ هر فریم که میراثِ نسخه‌ی ترمینالی بودند.
    default String consumeWaveAnnouncement() {
        return null;
    }

}
