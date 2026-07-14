package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.EffectType;

public abstract  class Effect {
    public abstract void update(CombatLivings effected);
      private EffectType effectType;

    public EffectType getEffectType() {
        return effectType;
    }

    public void setEffectType(EffectType effectType) {
        this.effectType = effectType;
    }

    /**
     * برچسب نمایشی افکت برای دستور zombies info
     * (نام افکت + زمان باقی‌مانده در افکت‌های زمان‌دار).
     */
    public String getInfoLabel(int currentTick) {
        return getClass().getSimpleName().toLowerCase();
    }
}
