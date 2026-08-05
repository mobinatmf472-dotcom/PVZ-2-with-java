package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class CatCurse extends Effect{
    private final Zombie wizard;

    public CatCurse(Zombie wizard) {
        this.wizard = wizard;
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (!wizard.isAlive())
            effected.removeEffect(this);
    }
}
