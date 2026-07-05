package models.gameModels.entities.zombies.zombieAbilities;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;

import java.util.Vector;

import static models.gameModels.CurrentGameData.getCurrentGameData;

public class KnightZombies implements ZombieAbility {
    private int coolDown;
    private Zombie self;
    private int lastTickOfDoingIt;

    private static final int KNIGHTING_DURATION_TICKS = 10;
    private boolean isKnighting = false;
    private int durationCounter = 0;

    private void knighting(int range, Vec2 position) {
        //?????
        for (Zombie zombie : CurrentGameData.getCurrentGameData().getZombies()) {
            if (zombie.getType().equals("simple") &&
                (position.distanceTo(zombie.getPosition()) < range)) {
                zombie.getArmors().add(ArmorType.CHAIN_MAIL);
                zombie.getArmors().add(ArmorType.HELMET);
                zombie.setType("");
                break;
            }
        }
    }

    @Override
    public void update() {
        int currentTick = getCurrentGameData().getElapsedTick();

        if (!isKnighting) {
            if (currentTick - lastTickOfDoingIt >= coolDown) {
                isKnighting = true;
                durationCounter = 0;
                lastTickOfDoingIt = currentTick;
            }

            return;
        }

        durationCounter++;

        if (durationCounter >= KNIGHTING_DURATION_TICKS) {
            knighting(2, self.getPosition());

            isKnighting = false;
            durationCounter = 0;
        }
    }
}

/*package models.gameModels.entities.zombies.zombieAbilities;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;

import java.util.Vector;

import static models.gameModels.CurrentGameData.getCurrentGameData;

public class KnightZombies implements ZombieAbility{
    private int coolDown;
    private Zombie self;
    private int lastTickOfDoingIt;//final

    private void knighting(int range, Vec2 position){
        //?????
            for(Zombie zombie: CurrentGameData.getCurrentGameData().getZombies()) {
                if(zombie.getType().equals("simple")&&
                        (position.distanceTo(zombie.getPosition())< range)){
                    zombie.getArmors().add(ArmorType.CHAIN_MAIL);
                    zombie.getArmors().add(ArmorType.HELMET);
                    zombie.setType("");
                    break;
                }
        }
    }

    @Override
    public void update() {
        if(getCurrentGameData().getElapsedTick() - lastTickOfDoingIt >= coolDown){
            knighting(2,self.getPosition());
        }

    }


}

 */
