package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.TiledService;

public class SweetPotatoFoodEffect implements PlantFoodEffect {
    private static final float MIN_PLANTFOOD_SECONDS = 3.03f;

    private float animationDurationSeconds = MIN_PLANTFOOD_SECONDS;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    @Override
    public void extendDuration(float seconds) {
        this.animationDurationSeconds += seconds;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) {
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        plant.setHp(plant.getFirstHp());
        attractNearbyZombies(plant);
    }

    private void attractNearbyZombies(Plant plant) {
        if (plant.getTile() == null) return;
        int myRow = plant.getTile().getRow();
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), 1)) {
            if (tile.getRow() == myRow) continue;
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
                zombie.moveToRow(myRow);
                com.workshop.models.gameModels.CurrentGameData.postMessage(
                        "Sweet Potato pulled a zombie into its lane!");
            }
        }
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
