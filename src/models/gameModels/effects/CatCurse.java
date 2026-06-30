package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class CatCurse implements Effect{
    private final Zombie wizard;

    public CatCurse(Zombie wizard) {
        this.wizard = wizard;
    }

    @Override
    public void update(CombatLivings effected) {
        if (!wizard.isAlive())
            effected.removeEffect(this);
    }
}
