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

    /** کانستراکتور: زامبیِ صاحب ability موقع ساخت پاس داده می‌شود */
    public KnightZombies(Zombie self) {
        this.self = self;
        this.coolDown = 100;
        this.lastTickOfDoingIt = -100;
    }

    private void knighting(int range, Vec2 position) {
        //?????
        if (position == null) return;
        for (Zombie zombie : CurrentGameData.getCurrentGameData().getZombies()) {
            if (zombie != self &&
                zombie.getType() == models.gameModels.enums.ZombieType.DEFAULT &&
                zombie.getArmors().isEmpty() &&
                zombie.getPosition() != null &&
                (position.distanceTo(zombie.getPosition()) < range * 100)) { // فاصله بر حسب پیکسل
                zombie.getArmors().add(ArmorType.CHAIN_MAIL);
                zombie.getArmors().add(ArmorType.HELMET);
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
