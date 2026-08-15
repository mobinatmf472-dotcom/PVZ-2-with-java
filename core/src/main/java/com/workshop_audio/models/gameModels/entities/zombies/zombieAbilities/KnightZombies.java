package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;


import static com.workshop.models.gameModels.CurrentGameData.getCurrentGameData;

public class KnightZombies implements ZombieAbility {
    private float coolDownSeconds;
    private Zombie self;
    private float lastTimeOfDoingIt;

    private static final float KNIGHTING_DURATION_SECONDS = 1.0f;
    private boolean isKnighting = false;
    private float durationCounter = 0;

    public KnightZombies(Zombie self) {
        this.self = self;
        this.coolDownSeconds = 10.0f;
        this.lastTimeOfDoingIt = -10.0f;
    }

    private void knighting(int range, Vec2 position) {
        if (position == null) return;
        for (Zombie zombie : CurrentGameData.getCurrentGameData().getZombies()) {
            if (zombie != self &&
                zombie.getType() == com.workshop.models.gameModels.enums.ZombieType.DEFAULT &&
                zombie.getArmors().isEmpty() &&
                zombie.getPosition() != null &&
                (position.distanceTo(zombie.getPosition()) < range * 100)) {
                zombie.getArmors().add(ArmorType.CHAIN_MAIL);
                zombie.getArmors().add(ArmorType.HELMET);
                break;
            }
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("king knighted zombies"));
    }

    @Override
    // هر فریم وضعیت زره زامبی شوالیه را به‌روز می‌کند
    public void update(float delta) {
        float currentSeconds = getCurrentGameData().getElapsedTime();

        if (!isKnighting) {
            if (currentSeconds - lastTimeOfDoingIt >= coolDownSeconds) {
                isKnighting = true;
                durationCounter = 0;
                lastTimeOfDoingIt = currentSeconds;
            }

            return;
        }

        durationCounter += delta;

        if (durationCounter >= KNIGHTING_DURATION_SECONDS) {
            knighting(2, self.getPosition());

            isKnighting = false;
            durationCounter = 0;
        }
    }
}
