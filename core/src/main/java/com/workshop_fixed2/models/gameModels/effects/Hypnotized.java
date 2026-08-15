package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Hypnotized extends Effect {

    private boolean isApplied = false;

    public Hypnotized() {
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = Math.abs(zombie.getSpeed().x);
                }

                isApplied = true;
            }
        }
    }
}
