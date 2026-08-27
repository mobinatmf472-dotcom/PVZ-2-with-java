package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantState;

import java.util.ArrayList;

public class SquashAction implements PlantAction {

    private int damage;
    private final float crushDurationSeconds;
    private float currentSeconds = 0f;
    private Tile lockedTargetTile = null;
    private Zombie lockedZombie = null;
    private boolean crushingBack = false;
    private int remainingUses = 1;

    public SquashAction(int damage, int animationDurationTicks) {
        this.damage = damage;
        this.crushDurationSeconds = Math.max(0.3f, animationDurationTicks / 10f);
    }

    public boolean isCrushingBack() {
        return crushingBack;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (plant == null || plant.getState() == PlantState.DEAD) return;

        PlantState effectiveState = plant.getState();
        if (effectiveState == PlantState.HIT) {
            effectiveState = (lockedTargetTile != null) ? PlantState.ACTIONING : PlantState.IDLE;
        }

        switch (effectiveState) {
            case IDLE:
                tryStartCrush(plant);
                break;
            case ACTIONING:
                currentSeconds += delta;
                if (currentSeconds >= crushDurationSeconds) {
                    finishCrush(plant);
                }
                break;
            default:
                break;
        }
    }

    private void tryStartCrush(Plant plant) {
        Zombie target = findAdjacentZombie(plant);
        if (target == null) return;

        lockedZombie = target;
        lockedTargetTile = tileOf(target, plant.getTile());
        crushingBack = lockedTargetTile != null && plant.getTile() != null
                && lockedTargetTile.getCol() < plant.getTile().getCol();
        plant.setDisplayTile(lockedTargetTile != null ? lockedTargetTile : plant.getTile());
        plant.setState(PlantState.ACTIONING);
        currentSeconds = 0f;
        CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " jumped and crushed a zombie!");
    }

    private void finishCrush(Plant plant) {
        if (lockedZombie != null && !lockedZombie.isDeadOrDying() && !lockedZombie.isHypnotized()) {
            lockedZombie.takeExplosionDamage(Math.max(damage, 1800));
        }
        lockedZombie = null;
        lockedTargetTile = null;
        remainingUses--;
        if (remainingUses > 0) {
            plant.setDisplayTile(null);
            plant.setState(PlantState.IDLE);
            currentSeconds = 0f;
        } else {
            plant.setDisplayTile(null);
            plant.dying();
        }
    }

    private Zombie findAdjacentZombie(Plant plant) {
        Tile home = plant.getTile();
        if (home == null) return null;
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        if (data == null) return null;
        Tile front = data.findTile(home.getRow(), home.getCol() + 1);
        Tile back = data.findTile(home.getRow(), home.getCol() - 1);
        Zombie zombie = firstValidZombie(front);
        if (zombie != null) return zombie;
        zombie = firstValidZombie(home);
        if (zombie != null) return zombie;
        return firstValidZombie(back);
    }

    private Zombie firstValidZombie(Tile tile) {
        if (tile == null) return null;
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            if (zombie == null || zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
            if (zombie.isDeadOrDying()) continue;
            return zombie;
        }
        return null;
    }

    private Tile tileOf(Zombie zombie, Tile fallback) {
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        if (data != null) {
            Tile tile = data.findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null) return tile;
        }
        return fallback;
    }

    @Override
    public void executeAction(Plant plant) {
        finishCrush(plant);
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;
        if ("Can crush 2x".equals(upgrade.specialModifier)) {
            this.remainingUses = 2;
        }
    }
}
