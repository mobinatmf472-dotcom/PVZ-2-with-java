package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;


import static com.workshop.models.gameModels.CurrentGameData.getCurrentGameData;

public class KnightZombies implements ZombieAbility {
    private int coolDown;
    private Zombie self;
    private int lastTickOfDoingIt;

    private static final int KNIGHTING_DURATION_TICKS = 10;
    private boolean isKnighting = false;
    private int durationCounter = 0;

    public KnightZombies(Zombie self) {
        this.self = self;
        this.coolDown = 100;
        this.lastTickOfDoingIt = -100;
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
    // هر تیک وضعیت زره زامبی شوالیه را به‌روز می‌کند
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
