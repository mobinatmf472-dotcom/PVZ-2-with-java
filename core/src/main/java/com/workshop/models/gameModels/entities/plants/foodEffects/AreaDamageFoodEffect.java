package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;
import java.util.List;

public class AreaDamageFoodEffect implements PlantFoodEffect {
    private int damage;
    private int radius;
    private float animationSeconds;
    private float currentSeconds = 0;
    private boolean finished = false;

    public AreaDamageFoodEffect(int damage, int radius, float animationSeconds) {
        this.damage = damage;
        this.radius = radius;
        // ورودی مثل بقیه‌ی افکت‌ها (GatlingShootFoodEffect/ArtilleryFoodEffect) به واحد قدیمیِ
        // تیک می‌رسد (هر ۱۰ تیک = ۱ ثانیه)؛ قبلاً این تبدیل انجام نمی‌شد و AreaDamageFoodEffect
        // به‌جای ۲ ثانیه، ۲۰ ثانیه صبر می‌کرد تا ضربه بزند (که عملاً یعنی در بازه‌ی فودافکت هیچ‌وقت اجرا نمی‌شد)
        this.animationSeconds = animationSeconds / 10f;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        currentSeconds += delta;
        if (currentSeconds >= animationSeconds) {
            executeEffect(plant);
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        Tile centerTile = plant.getTile();
        List<Tile> areaTiles = TiledService.getInstance().getTilesInRadius(centerTile, radius);
        for (Tile tile : areaTiles) {
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()) {
                    zombie.takeDamage(damage);
                }
            }
        }
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
