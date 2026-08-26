package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.TiledService;
import java.util.List;

public class GarlicFoodEffect implements PlantFoodEffect {
    private int extraArmor;
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean armorApplied = false;
    private boolean lanesShifted = false;
    private boolean finished = false;

    @Override
    public void extendDuration(float seconds) {
        this.animationDurationSeconds += seconds;
    }

    public GarlicFoodEffect(int extraArmor, float stunDurationSeconds) {
        this.extraArmor = extraArmor;
        this.animationDurationSeconds = 3.03f;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!armorApplied) {
            plant.addArmor(extraArmor);
            armorApplied = true;
        }
        currentSeconds += delta;
        if (!lanesShifted && currentSeconds >= animationDurationSeconds) {
            shiftLaneZombies(plant);
            lanesShifted = true;
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        if (!armorApplied) {
            plant.addArmor(extraArmor);
            armorApplied = true;
        }
        shiftLaneZombies(plant);
    }

    private void shiftLaneZombies(Plant plant) {
        if (plant.getTile() == null) return;
        List<Tile> rowTiles = TiledService.getInstance().getRowTiles(plant.getTile());
        for (Tile tile : rowTiles) {
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()) {
                    zombie.shiftLane();
                }
            }
        }
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.armorApplied = false;
        this.lanesShifted = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
