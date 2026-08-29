package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class PlayPiano implements ZombieAbility {

    private final Zombie self;
    private final float coolDownSeconds;
    private float lastPerformedSeconds = 0;

    private static final float PLAY_DURATION_SECONDS = 2.0f;

    private boolean isPlaying = false;
    private float durationCounter = 0;

    public PlayPiano(Zombie self, int coolDownTicks) {
        this.self = self;
        this.coolDownSeconds = coolDownTicks / 10.0f;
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
    public void update(float delta) {
        float currentSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

        if (!isPlaying) {
            if (currentSeconds - lastPerformedSeconds >= coolDownSeconds) {
                isPlaying = true;
                durationCounter = 0;
                if (self != null) self.triggerAbilityAnimation(PLAY_DURATION_SECONDS);
            }
            return;
        }

        durationCounter += delta;

        if (durationCounter >= PLAY_DURATION_SECONDS) {
            changeRowsOfZombies();
            isPlaying = false;
            durationCounter = 0;
            lastPerformedSeconds = currentSeconds;
        }
    }
}
