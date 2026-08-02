package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

public class Hypnotized extends Effect {

    private boolean isApplied = false;

    public Hypnotized() {
    }

    @Override
    public void update(CombatLivings effected) {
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
