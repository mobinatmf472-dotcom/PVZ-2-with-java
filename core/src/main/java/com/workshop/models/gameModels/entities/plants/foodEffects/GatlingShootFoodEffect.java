package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.services.TiledService;
import java.util.List;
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
        // طبق درخواست کاربر: همان الگوی ShootAction — هر PlantType اگر اینجا مقدار خاصی داشته باشد
        // همون را می‌گیرد، وگرنه DEFAULT_MOUTH_OFFSET — دقیقاً همان عددهایی که توی شوت عادی هم هستند
        Vector2 mouthOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
        Tile startTile = plant.getTile();
        float baseSpeed = 50f;

        // گیاهانی که توی وضعیت اکشن عادی‌شون از چند نقطه هم‌زمان شلیک می‌کنند (executeAction در ShootAction)
        // باید در فود افکت هم همون چند نقطه را بزنند، نه یک پروجکتایل تکی مستقیم
        switch (projectileType) {
            case SPLIT_PEA:
                executeSplitPea(startTile, baseSpeed, mouthOffset);
                break;

            case THREE_PEA:
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 0f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 3f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, -3f), mouthOffset);
                break;

            case STAR:
                spawnGatlingProjectile(startTile, new Vector2(0f, baseSpeed), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(0f, -baseSpeed), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, 0f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 4f), mouthOffset);
                spawnGatlingProjectile(startTile, new Vector2(baseSpeed, -4f), mouthOffset);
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

    // معادل executeSplitPea در ShootAction: هر طرف (جلو/عقب) فقط وقتی زامبی اونطرف هست شلیک می‌کند
    // (تفاوت: اینجا محدودیت خاص شلیک اول بارست (shotsFired == 0) وجود ندارد چون فود افکت برست مجزا ندارد،
    // برای همین هر شلیک فود افکت هم اگر جلو زامبی باشد شلیک می‌رود)
    private void executeSplitPea(Tile startTile, float baseSpeed, Vector2 mouthOffset) {
        boolean zombieAhead = hasEnemyInTiles(TiledService.getInstance().getTilesAheadInRow(startTile));
        boolean zombieBehind = hasEnemyInTiles(TiledService.getInstance().getTilesBehindInRow(startTile));

        if (zombieAhead) {
            spawnGatlingProjectile(startTile, new Vector2(baseSpeed, 0f), mouthOffset);
        }
        if (zombieBehind) {
            spawnGatlingProjectile(startTile, new Vector2(-baseSpeed, 0f), mouthOffset);
        }
    }

    private boolean hasEnemyInTiles(List<Tile> tiles) {
        for (Tile tile : tiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()) {
                    return true;
                }
            }
        }
        return false;
    }

    private void spawnGatlingProjectile(Tile startTile, Vector2 speed, Vector2 mouthOffset) {
        PlantProjectile newProjectile = new PlantProjectile(startTile, projectileType, damage, speed, mouthOffset);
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
