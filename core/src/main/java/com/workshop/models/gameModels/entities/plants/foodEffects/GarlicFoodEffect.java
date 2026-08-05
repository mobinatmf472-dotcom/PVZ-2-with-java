package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;
import java.util.List;

public class GarlicFoodEffect implements PlantFoodEffect {
    private int extraArmor;
    private int stunDurationTicks;
    private int animationDurationTicks;
    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    @Override
    public void extendDuration(int ticks) {
        this.stunDurationTicks += ticks;
    }

    public GarlicFoodEffect(int extraArmor, int stunDurationTicks, int animationDurationTicks) {
        this.extraArmor = extraArmor;
        this.stunDurationTicks = stunDurationTicks;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " repelled zombies";
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return message;
    }

    @Override
    public void executeEffect(Plant plant) {
        plant.addArmor(extraArmor);
        List<Tile> rowTiles = TiledService.getInstance().getRowTiles(plant.getTile());

        for (Tile tile : rowTiles) {
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (zombie.getZombieState() != ZombieState.DEAD && !zombie.isHypnotized()) {
                    zombie.shiftLane();
                }
            }
        }
    }

    @Override
    public void reset() {
        this.currentTick = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
