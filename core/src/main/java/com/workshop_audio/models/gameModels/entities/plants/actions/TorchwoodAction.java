package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class TorchwoodAction implements PlantAction {

    private int damageMultiplier = 2;

    private boolean aoeOnDeath = false;
    private static final int DEATH_EXPLOSION_DAMAGE = 300;

    @Override
    // هر فریم گلوله‌های عبوری از مشعل‌چوب را آتشین می‌کند
    public String update(Plant plant, float delta) {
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

            if (plantProj.getColumn() == torchCol) {
                plantProj.setType(PlantProjectileType.FIRE_PEA);
                plantProj.setDamage(plantProj.getDamage() * damageMultiplier);
                com.workshop.models.gameModels.CurrentGameData
                        .postMessage("Torchwood ignited a pea! (x" + damageMultiplier + " damage)");
            }
        }
        return "";
    }

    private boolean isPeaProjectile(PlantProjectileType type) {
        return type == PlantProjectileType.PEA
                || type == PlantProjectileType.SNOW_PEA
                || type == PlantProjectileType.SPLIT_PEA
                || type == PlantProjectileType.THREE_PEA
                || type == PlantProjectileType.DIAGONAL_PEA;
    }

    @Override
    public void executeAction(Plant plant) {
    }

    @Override
    public void applyBuff(String buffType) {
        if ("BLUE_FLAME".equals(buffType)) {
            this.damageMultiplier = 3;
        }
    }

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
        if (upgrade == null || upgrade.specialModifier == null) return;
        if ("AoE on Death".equals(upgrade.specialModifier)) {
            this.aoeOnDeath = true;
        }
    }
}
