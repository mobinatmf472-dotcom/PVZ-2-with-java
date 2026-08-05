package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.zombies.Zombie;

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
        for (int index = 0; index < CurrentGameData.getCurrentGameData().getCurrentLivingThings().size(); index++) {
            Entity entity = CurrentGameData.getCurrentGameData().getCurrentLivingThings().get(index);

            if (entity instanceof Zombie && entity != self) {
                ((Zombie) entity).shiftLane();
            }
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("piano zombie changed zombies row"));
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
