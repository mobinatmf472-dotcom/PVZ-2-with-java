package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;

public abstract  class Effect {
    public abstract void update(CombatLivings effected, float delta);

    public String getInfoLabel(float currentTimeSeconds) {
        return getClass().getSimpleName().toLowerCase();
    }
}
