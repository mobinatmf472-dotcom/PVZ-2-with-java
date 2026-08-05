package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.services.TiledService;

public class BoardWideDebuffFoodEffect implements PlantFoodEffect {
    private String debuffType;
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public BoardWideDebuffFoodEffect(String debuffType, float animationDurationSeconds) {
        this.debuffType = debuffType;
        this.animationDurationSeconds = animationDurationSeconds;
    }

    @Override
    public String update(Plant plant, float delta) {
        if (finished) return "";
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " debuffed all zombies";
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) finished = true;
        return message;
    }

    @Override
    public void executeEffect(Plant plant) {
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized()) {
                    if (debuffType.equals("FREEZE")) {
                        zombie.addEffect(new ZombieFrozen());
                    }
                }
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
