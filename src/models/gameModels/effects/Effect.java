package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;

public abstract  class Effect {
    public abstract void update(CombatLivings effected);

    public String getInfoLabel(int currentTick) {
        return getClass().getSimpleName().toLowerCase();
    }
}
