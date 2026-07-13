package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.plants.UpgradeSpec;

public interface PlantAction {

    void executeAction(Plant plant);
    //این میتونه بعدا ارگومان های متفاوت بده یا حتی ریتزن تایپ متفاوت داشته باشه
    String update(Plant plant);

    default void applyBuff(String buffType) {
        // به صورت پیش‌فرض کاری نمی‌کند تا بقیه اکشن‌ها ارور ندهند
    }

    /**
     * اعمال تغییرات «یک لول ارتقا» روی فیلدهای داخلی اکشن.
     * فقط dmg_chg، interval_chg و special_modifier اینجا معنا دارند؛
     * hp_chg / cost_chg / recharge_chg در خود Plant اعمال می‌شوند.
     * مثل applyBuff یک متد default است تا اکشن‌هایی که فیلد وابسته به لول ندارند مجبور به پیاده‌سازی نباشند.
     */
    // با مردن گیاه صدا زده می‌شود (Explode-o-nut / Torchwood AoE on Death)
    default void onPlantDeath(Plant plant) {
    }

    default void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        // پیش‌فرض: این اکشن فیلد وابسته به لول ندارد
    }
}
