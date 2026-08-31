package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;

final class ShootFxTargeting {

    private Zombie lockedTarget;

    Zombie getLockedTarget() {
        return lockedTarget;
    }

    void clear() {
        if (lockedTarget != null) lockedTarget.clearAttackFx();
        lockedTarget = null;
    }

    void lock(Plant plant, PlantProjectileType plantProjectileType, int damage, boolean prioritizeStrongestTarget,
            int rangeInTiles) {
        clear();
        if (plantProjectileType == PlantProjectileType.LIGHTNING) {
            lockedTarget = ShootBoardHomingTargets.pickLightningTarget(prioritizeStrongestTarget);
            if (lockedTarget != null) lockedTarget.setAttackFx(ZombieAttackFx.THUNDER_CLOUD);
        } else if (plantProjectileType == PlantProjectileType.MAGIC && damage > 0) {
            lockedTarget = ShootBoardHomingTargets.pickHypnoTarget();
            if (lockedTarget != null) lockedTarget.setAttackFx(ZombieAttackFx.CAULIPOWER_FRONT);
        } else if (plantProjectileType == PlantProjectileType.MAGIC) {
            lockedTarget = plant != null
                    ? ShootBoardHomingTargets.findMetalArmoredZombieNearTile(plant.getTile(), rangeInTiles) : null;
            if (lockedTarget != null) lockedTarget.setAttackFx(ZombieAttackFx.MAGNET_FRONT);
        }
    }
}
