package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;

public abstract  class Effect {
    // delta: seconds elapsed since the previous frame (replaces the old per-tick call).
    public abstract void update(CombatLivings effected, float delta);

    // currentTimeSeconds: total elapsed game time in seconds (replaces the old currentTick).
    public String getInfoLabel(float currentTimeSeconds) {
        return getClass().getSimpleName().toLowerCase();
    }
}
