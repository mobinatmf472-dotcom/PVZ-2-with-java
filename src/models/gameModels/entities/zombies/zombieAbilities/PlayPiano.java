package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovingServices;

public class PlayPiano implements ZombieAbility {

    private final Zombie self;
    private final int coolDown;
    private int lastPerformedTick = 0;

    private static final int PLAY_DURATION_TICKS = 20;

    private boolean isPlaying = false;
    private int durationCounter = 0;

    public PlayPiano(Zombie self, int coolDown) {
        this.self = self;
        this.coolDown = coolDown;
    }

    private void changeRowsOfZombies() {
        for (int i = 0; i < CurrentGameData.getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity x = CurrentGameData.getCurrentGameData().getCurrentLivingThings().get(i);

            if (x instanceof Zombie && x != self) {
                ((Zombie) x).shiftLane(); // proper lane swap (old helper left speed.y=40 forever and never updated row)
            }
        }
    }

    @Override
    public void update() {
        int tick = CurrentGameData.getCurrentGameData().getElapsedTick();

        if (!isPlaying) {
            if (tick - lastPerformedTick >= coolDown) {
                isPlaying = true;
                durationCounter = 0;
            }
            return;
        }

        durationCounter++;

        if (durationCounter >= PLAY_DURATION_TICKS) {
            changeRowsOfZombies();
            isPlaying = false;
            durationCounter = 0;
            lastPerformedTick = tick;
        }
    }
}


/*package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovingServices;

import java.util.Currency;

public class PlayPiano implements ZombieAbility{
    private int coolDown;//final
    //خودش هم عوض میشه؟

    private void changeRowsOfZombies(){
        for (int i = 0; i < CurrentGameData.getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity x = CurrentGameData.getCurrentGameData().getCurrentLivingThings().get(i);

            if (x instanceof Zombie) {
                MovingServices.normalLaneChanging((Zombie) x);
            }
        }
    }

    @Override
    public void update() {

    }
}

 */
