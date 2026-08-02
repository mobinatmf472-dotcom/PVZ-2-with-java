package models.gameModels.entities.plants.foodEffects;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.effects.ZombieFrozen;
import services.TiledService;

public class BoardWideDebuffFoodEffect implements PlantFoodEffect {
    private String debuffType;
    private int animationDurationTicks;
    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public BoardWideDebuffFoodEffect(String debuffType, int animationDurationTicks) {
        this.debuffType = debuffType;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " debuffed all zombies";
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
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
        this.currentTick = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}