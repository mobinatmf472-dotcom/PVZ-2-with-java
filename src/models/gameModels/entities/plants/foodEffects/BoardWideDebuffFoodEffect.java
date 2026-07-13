package models.gameModels.entities.plants.foodEffects;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.effects.ZombieFrozen; // استفاده از افکت‌های شما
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
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            // افکت باید روی «همه» زامبی‌های هر خانه اعمال شود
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