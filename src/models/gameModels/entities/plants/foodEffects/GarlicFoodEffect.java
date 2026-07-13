package models.gameModels.entities.plants.foodEffects;

import models.gameModels.CurrentGameData;
import models.gameModels.effects.Butter;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieState;
import services.TiledService;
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
        // Duration +1s ← استان طولانی‌تر زامبی‌ها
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
        plant.addArmor(extraArmor);
        List<Tile> rowTiles = TiledService.getInstance().getRowTiles(plant.getTile());

        for (Tile tile : rowTiles) {
            // همه زامبی‌های خانه (نه فقط اولین) باید جابه‌جا شوند
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (zombie.getZombieState() != ZombieState.DEAD && !zombie.isHypnotized()) {
                    // zombie.shiftLane();
                    int currentElapsed = CurrentGameData.getCurrentGameData().getElapsedTick();
                    //comeee if kernlet is handled hear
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