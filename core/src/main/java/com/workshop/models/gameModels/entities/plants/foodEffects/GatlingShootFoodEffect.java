package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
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
        // شلیک اول همان فریم اول فودافکت انجام شود، نه بعد از یک فاصله‌ی خالی
        this.currentSeconds = this.secondsBetweenShots;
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
        // طبق درخواست کاربر: همان الگوی ShootAction — هر PlantType اگر اینجا مقدار خاصی داشته باشد
        // همون را می‌گیرد، وگرنه DEFAULT_MOUTH_OFFSET — دقیقاً همان عددهایی که توی شوت عادی هم هستند
        Vector2 mouthOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
        Tile startTile = plant.getTile();
        float baseSpeed = 50f;

        // گیاهانی که توی وضعیت اکشن عادی‌شون از چند نقطه هم‌زمان شلیک می‌کنند (executeAction در ShootAction)
        // باید در فود افکت هم همون چند نقطه را بزنند، نه یک پروجکتایل تکی مستقیم
        switch (projectileType) {
            case SPLIT_PEA:
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 0f),new Vector2(65.0f,13.0f) );
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, 0f), new Vector2(-60.0f,23.0f));
                break;

            case THREE_PEA:
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 0f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 3f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, -3f), mouthOffset);
                break;

            case STAR:
                // FIX: tebghe darkhast-e karbar, sor'at va mahal-e khoruj-e in 5 partab bayad
                // DAGHIGHAN mesle ShootAction.executeAction case STAR bashad (na meghdar-e
                // jodagane-ye ghabli ke faghat 3 jahat-e sath-i-e mokhtalef dasht)
                spawnGatlingProjectile(startTile, new Vector2(0f, baseSpeed), new Vector2(-10.0f, 40.0f));
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, 0f), new Vector2(-40.0f, 0f));
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed / 2, -baseSpeed / 2), new Vector2(-8.0f, -40.0f));
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed / 2, -baseSpeed / 2), new Vector2(15.0f, -25.0f));
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 0f), new Vector2(37.0f, 20.0f));
                break;

            case DIAGONAL_PEA:
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, baseSpeed), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, -baseSpeed), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, baseSpeed), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, -baseSpeed), mouthOffset);
                break;

            default:
                spawnGatlingProjectile(startTile, customSpeed, mouthOffset);
                break;
        }
    }


    private void spawnGatlingProjectile(Tile startTile, Vector2 speed, Vector2 mouthOffset) {
        new PlantProjectile(startTile, projectileType, damage, speed, mouthOffset);
    }

    @Override
    public void reset() {
        this.currentSeconds = this.secondsBetweenShots;
        this.projectilesShot = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
