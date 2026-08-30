package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;

/**
 * Hypno-shroom food effect.
 *
 * Unlike the previous implementation (which instantly spawned a hypnotized
 * Gargantuar the moment the food effect started), this mirrors the plant's
 * normal ability (TrapExplodeAction + HYPNOTIZE): while the effect window is
 * active, every frame checks whether a valid zombie is standing on the
 * plant's own tile (i.e. eating it). As soon as one is found, that exact
 * zombie is removed and replaced, at the same position, by a hypnotized
 * Gargantuar - and the plant itself dies, exactly like the normal
 * "eaten" behavior. If nothing eats the plant before the window ends, the
 * effect simply finishes and the plant survives.
 */
public class HypnoShroomFoodEffect implements PlantFoodEffect {
    private final float durationSeconds;
    private float currentSeconds = 0f;
    private boolean finished = false;

    public HypnoShroomFoodEffect(float durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;

        Zombie eater = findEatingZombie(plant);
        if (eater != null) {
            convertToHypnotizedGargantuar(plant, eater);
            finished = true;
            return;
        }

        currentSeconds += delta;
        if (currentSeconds >= durationSeconds) {
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        // The conversion only happens once a zombie is actually eating the plant;
        // that check runs every frame inside update().
    }

    private Zombie findEatingZombie(Plant plant) {
        Tile tile = plant.getTile();
        if (tile == null) return null;
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            if (isValidEater(zombie)) return zombie;
        }
        return null;
    }

    private boolean isValidEater(Zombie zombie) {
        if (zombie == null || zombie.isDeadOrDying() || zombie.isHypnotized()) return false;
        return zombie.getZombieState() != ZombieState.FLYING;
    }

    private void convertToHypnotizedGargantuar(Plant plant, Zombie eater) {
        float x = eater.getPosition() != null ? eater.getPosition().x
                : (plant.getPosition() != null ? plant.getPosition().x : 0f);
        float y = eater.getPosition() != null ? eater.getPosition().y
                : (plant.getPosition() != null ? plant.getPosition().y : 0f);

        // The eating zombie is replaced outright by the Gargantuar, not damaged.
        eater.die();

        Zombie gargantuar = new Zombie(ZombieType.GARGANTUAR, x, y);
        gargantuar.setHypnotized(true);
        CurrentGameData.getCurrentGameData().spawnZombie(gargantuar);
        CurrentGameData.postMessage(plant.getPlantType().getPlantName()
                + " turned the eating zombie into a hypnotized Gargantuar!");

        // Just like the normal ability: being eaten kills the plant too.
        plant.dying();
    }

    @Override
    public void reset() {
        this.currentSeconds = 0f;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
