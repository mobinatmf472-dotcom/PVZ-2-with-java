package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.services.GameMechanismServices;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClonePlantFoodEffect implements PlantFoodEffect {

    private int clonesToSpawn;
    private float animationDurationSeconds;

    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public ClonePlantFoodEffect(int clonesToSpawn, float animationDurationSeconds) {
        this.clonesToSpawn = clonesToSpawn;
        this.animationDurationSeconds = animationDurationSeconds;
    }

    @Override
    public String update(Plant plant, float delta) {
        if (finished) return "";

        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " cloned";
        }

        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) {
            finished = true;
        }
        return message;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    // با غذای گیاهی یک کپی از گیاه در تایل خالی مجاور می‌سازد
    public void executeEffect(Plant plant) {
        if (plant.getNormalAction() != null) {
            plant.getNormalAction().applyBuff("INSTANT_ARM");
        }

        List<Tile> emptyTiles = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            if (tile.getPlants().isEmpty()) {
                emptyTiles.add(tile);
            }
        }

        Collections.shuffle(emptyTiles);
        int spawned = 0;

        GameMechanismServices mechanismServices = new GameMechanismServices();
        for (Tile tile : emptyTiles) {
            if (spawned >= clonesToSpawn) break;

            Plant clone = new com.workshop.factories.PlantFactory().createNewPlant(plant.getPlantType());
            if (!mechanismServices.checkCanPlant(clone, tile)) continue;

            mechanismServices.addPlant(clone, tile, com.workshop.models.gameModels.CurrentGameData.getCurrentGameData());

            if (clone.getNormalAction() != null) {
                clone.getNormalAction().applyBuff("INSTANT_ARM");
            }
            spawned++;
        }
    }
        @Override
        public void reset() {
            this.currentSeconds = 0;
            this.effectApplied = false;
            this.finished = false;

         }

}
