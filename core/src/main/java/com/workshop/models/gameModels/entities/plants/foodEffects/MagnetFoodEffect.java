package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;

/**
 * Plant Food مگنت: چند شیء فلزی را هم‌زمان از زامبی‌های زنده می‌کشد و هضم می‌کند.
 * طبق اکسل: steal_multiple_metals_simultaneously + instant_digest — پرتاب کلم جعلی ندارد.
 */
public class MagnetFoodEffect implements PlantFoodEffect {
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public MagnetFoodEffect(int damagePerMetal, float animationDurationSeconds) {
        this.animationDurationSeconds = animationDurationSeconds;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) finished = true;
    }

    @Override
    public void executeEffect(Plant plant) {
        int metalObjectsCollected = 0;
        for (Zombie zombie : getValidEnemies()) {
            int stolen = zombie.stealAllMetallicArmors();
            if (stolen > 0) {
                zombie.setAttackFx(ZombieAttackFx.MAGNET_FRONT);
                metalObjectsCollected += stolen;
            }
        }
        if (metalObjectsCollected > 0) {
            CurrentGameData.postMessage("Magnet-shroom stole and digested "
                    + metalObjectsCollected + " metal object(s)!");
        }
    }

    private List<Zombie> getValidEnemies() {
        List<Zombie> enemies = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isDeadOrDying() || zombie.isHypnotized() || zombie.isSubmerged()) continue;
                if (zombie.hasMetallicArmor()) enemies.add(zombie);
            }
        }
        return enemies;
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
