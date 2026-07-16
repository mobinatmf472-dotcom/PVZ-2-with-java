package models.gameModels.entities.plants.actions;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.plants.UpgradeSpec;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantProjectileType;
import models.gameModels.enums.PlantState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;

// Torchwood: تیرهای نخودی که از آن عبور می‌کنند را آتشین می‌کند (دمیج دو برابر + ذوب یخ)
public class TorchwoodAction implements PlantAction {

    // ضریب دمیج تیر آتشی (با پلنت‌فود «شعله آبی» ۳ می‌شود)
    private int damageMultiplier = 2;

    // ارتقا: انفجار ۳x۳ هنگام مرگ
    private boolean aoeOnDeath = false;
    private static final int DEATH_EXPLOSION_DAMAGE = 300;

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return "";
        if (plant.getTile() == null) return "";
        if (CurrentGameData.getCurrentGameData() == null) return "";

        List<Projectile> projectiles = CurrentGameData.getCurrentGameData().getProjectiles();
        if (projectiles == null) return "";

        int torchRow = plant.getTile().getRow();
        int torchCol = plant.getTile().getColumn();

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;

            if (plantProj.getRow() != torchRow) continue;
            if (!isPeaProjectile(plantProj.getType())) continue;

            // تیر وارد خانه مشعل شده => آتشین می‌شود
            if (plantProj.getColumn() == torchCol) {
                plantProj.setType(PlantProjectileType.FIRE_PEA);
                plantProj.setDamage(plantProj.getDamage() * damageMultiplier);
                models.gameModels.CurrentGameData.postMessage("Torchwood ignited a pea! (x" + damageMultiplier + " damage)");
            }
        }
        return "";
    }

    // فقط تیرهای خانواده نخود (FIRE_PEA دیگر شامل نمی‌شود تا دوباره تقویت نشود)
    private boolean isPeaProjectile(PlantProjectileType type) {
        return type == PlantProjectileType.PEA
                || type == PlantProjectileType.SNOW_PEA
                || type == PlantProjectileType.SPLIT_PEA
                || type == PlantProjectileType.THREE_PEA
                || type == PlantProjectileType.DIAGONAL_PEA;
    }

    @Override
    public void executeAction(Plant plant) {
        // Torchwood شلیک مستقیم ندارد؛ همه کارش در update انجام می‌شود
    }

    // پلنت‌فود: شعله آبی (دمیج تیرها ۳ برابر)
    @Override
    public void applyBuff(String buffType) {
        if ("BLUE_FLAME".equals(buffType)) {
            this.damageMultiplier = 3;
        }
    }

    // ارتقای سطح ۳: انفجار ۳x۳ هنگام مرگ
    @Override
    public void onPlantDeath(Plant plant) {
        if (!aoeOnDeath || plant.getTile() == null) return;
        for (Tile tile : TiledService.getInstance().getTilesIn3x3Area(plant.getTile())) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (!zombie.isHypnotized()) {
                    zombie.takeDamage(DEATH_EXPLOSION_DAMAGE);
                }
            }
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        if (upgrade == null || upgrade.special_modifier == null) return;
        if ("AoE on Death".equals(upgrade.special_modifier)) {
            this.aoeOnDeath = true;
        }
    }
}
