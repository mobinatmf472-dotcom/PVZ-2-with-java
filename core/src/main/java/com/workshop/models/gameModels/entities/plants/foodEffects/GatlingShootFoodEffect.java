package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.badlogic.gdx.math.Vector2;

public class GatlingShootFoodEffect implements PlantFoodEffect {
    private int totalProjectilesToShoot;
    private int projectilesShot = 0;
    private float secondsBetweenShots;
    private float currentSeconds = 0;

    private PlantProjectileType projectileType;
    private int damage;
    private Vector2 customSpeed;
    private boolean finished = false;

    @Override
    public void extendDuration(float seconds) {
        this.totalProjectilesToShoot += Math.max(1, (int) (seconds / Math.max(0.1f, secondsBetweenShots)));
    }

    // مثل بقیه‌ی اکشن‌ها (ShootAction, ProduceSunAction) مقدار «فاصله بین شلیک‌ها» از
    // PlantFoodEffectType بر واحد قدیمی تیک (هر ۱۰ تیک = ۱ ثانیه) می‌رسد، نه ثانیه‌ی واقعی؛
    // قبلاً این تبدیل انجام نمی‌شد و برای همین نخودتیرانداز به‌جای هر ۰٫۲ ثانیه، هر ۲ ثانیه
    // تیر می‌زد (کندتر از حالت عادی!) و کل افکت ۶۰×۲=۱۲۰ ثانیه طول می‌کشید (یعنی هم «تیر تندتر
    // پرت نمی‌شد» هم «همیشه توی فود افکت می‌ماند» — هر دو باگ یک ریشه داشتند)
    public GatlingShootFoodEffect(int totalProjectilesToShoot, float secondsBetweenShots, PlantProjectileType type,
            int damage, Vector2 customSpeed) {
        this.totalProjectilesToShoot = totalProjectilesToShoot;
        this.secondsBetweenShots = secondsBetweenShots / 10f;
        this.projectileType = type;
        this.damage = damage;
        this.customSpeed = customSpeed;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        currentSeconds += delta;
        if (currentSeconds >= secondsBetweenShots) {
            executeEffect(plant);
            currentSeconds = 0;
            projectilesShot++;
            if (projectilesShot >= totalProjectilesToShoot) finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        // برای سفارشی‌کردن نقطه‌ی شلیک این پرتاب خاص، به‌جای DEFAULT_MOUTH_OFFSET یک Vector2 دلخواه بدهید
        Vector2 mouthOffset = PlantProjectile.DEFAULT_MOUTH_OFFSET;
        PlantProjectile newProjectile = new PlantProjectile(plant.getTile(), projectileType, damage, customSpeed, mouthOffset);
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.projectilesShot = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
