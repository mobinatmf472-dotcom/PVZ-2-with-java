package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.CombatLivings;

public class Octopus extends Effect{
    private final float gotOctopusedSeconds; // was gotOctopused (tick)
    private static final float DURATION_SECONDS = 5f; // was 50 ticks

    public Octopus(float gotOctopusedSeconds) {
        this.gotOctopusedSeconds = gotOctopusedSeconds;
    }

    @Override
    public void update(CombatLivings effected, float delta) {
         if (CurrentGameData.getCurrentGameData().getElapsedTime() - gotOctopusedSeconds >= DURATION_SECONDS)
             effected.removeEffect(this);
    }
}
