package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ExplosionPattern;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class TrapExplodeAction implements PlantAction {

    public enum TrapSpecial {
        NONE,
        FREEZE_ZOMBIE,
        HYPNOTIZE
    }

    private int damage;
    private float armingDurationSeconds;
    private float animationDurationSeconds;
    private ExplosionPattern pattern;
    private TrapSpecial specialEffect;

    private float currentSeconds = 0f; // was currentTick (int); accumulated via delta each frame
    private boolean isArmed = false;
    private Tile lockedTargetTile = null;

    private float freezeDurationSeconds = ZombieFrozen.DEFAULT_DURATION_SECONDS;
    private int maxTargets = Integer.MAX_VALUE;
    private int remainingUses = 1;

    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks, ExplosionPattern pattern,
            TrapSpecial specialEffect) {
        this.damage = damage;
        // arming/animation durations arrive in legacy ticks; stored as seconds
        this.armingDurationSeconds = armingDurationTicks / 10f;
        this.animationDurationSeconds = animationDurationTicks / 10f;
        this.pattern = pattern;
        this.specialEffect = specialEffect;

        if (this.armingDurationSeconds <= 0f) {
            this.isArmed = true;
        }
    }

    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks,
            ExplosionPattern pattern) {
        this(damage, armingDurationTicks, animationDurationTicks, pattern, TrapSpecial.NONE);
    }

    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks, ExplosionPattern pattern,
            int maxTargets) {
        this(damage, armingDurationTicks, animationDurationTicks, pattern, TrapSpecial.NONE);
        this.maxTargets = maxTargets;
    }

    // برای انیمیشن: آیا این تله (مثل سیب‌زمینیِ مین) هنوز کاملاً مسلح نشده و در حالِ آماده‌شدن است؟
    // PlantAnimator از این استفاده می‌کند تا در طولِ زمانِ مسلح‌شدن به‌جای idle، کلیپِ plant_idle را نشان دهد
    public boolean isArmed() {
        return isArmed;
    }

    @Override
    // هر فریم (بر اساس delta) آماده‌سازی و فعال‌شدن تله را بررسی می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return;
        }

        PlantState effectiveState = plant.getState();
        if (effectiveState == PlantState.HIT) {
            effectiveState = (lockedTargetTile != null) ? PlantState.ACTIONING : PlantState.IDLE;
        }
        switch (effectiveState) {
            case IDLE:
                updateIdlePhase(plant, delta);
                break;

            case ACTIONING:
                updateActioningPhase(plant, delta);
                break;

            default:
                break;
        }
    }

    private void updateIdlePhase(Plant plant, float delta) {
        if (!isArmed) {
            currentSeconds += delta;
            if (currentSeconds >= armingDurationSeconds) {
                isArmed = true;
                com.workshop.models.gameModels.CurrentGameData
                        .postMessage(plant.getPlantType().getPlantName() + " is now armed and ready!");
                currentSeconds = 0f;
            }
        }
        else {
            Tile trigger = findTriggerTile(plant.getTile());
            if (trigger != null) {
                this.lockedTargetTile = trigger;
                plant.setState(PlantState.ACTIONING);
                currentSeconds = 0f;
            }
        }
    }

    private void updateActioningPhase(Plant plant, float delta) {
        currentSeconds += delta;
        if (currentSeconds < animationDurationSeconds) return;

        executeAction(plant);
        remainingUses--;
        if (remainingUses > 0) {
            currentSeconds = 0f;
            lockedTargetTile = null;
            isArmed = true;
            plant.setState(PlantState.IDLE);
        } else {
            plant.dying();
        }
    }

    @Override
    // تله را منفجر می‌کند و به زامبی‌های محدوده آسیب می‌زند
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = new ArrayList<>();

        if (pattern == ExplosionPattern.DYNAMIC_ADJACENT && lockedTargetTile != null) {
            affectedTiles.add(lockedTargetTile);
        } else {
            affectedTiles = getTargetTiles(plant.getTile());
        }

        int affectedCount = 0;
        for (Tile tile : affectedTiles) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {

                if (!isValidTrigger(zombie)) continue;

                if (affectedCount >= maxTargets) return;
                affectedCount++;

                if (damage > 0) {
                    com.workshop.models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() +
                            " triggered and dealt " + damage + " damage!");
                    zombie.takeExplosionDamage(damage);
                }

                if (specialEffect == TrapSpecial.FREEZE_ZOMBIE) {
                    zombie.addEffect(new ZombieFrozen(freezeDurationSeconds));
                    com.workshop.models.gameModels.CurrentGameData
                            .postMessage(plant.getPlantType().getPlantName() + " froze the zombie!");
                }

                if (specialEffect == TrapSpecial.HYPNOTIZE) {
                    zombie.setHypnotized(true);
                    com.workshop.models.gameModels.CurrentGameData
                            .postMessage(plant.getPlantType().getPlantName() + " hypnotized the zombie!");
                }
            }
        }
    }

    // تایلی که باعث فعال‌شدن تله می‌شود را پیدا می‌کند
    private Tile findTriggerTile(Tile centerTile) {
        if (centerTile == null) return null;

        if (pattern == ExplosionPattern.DYNAMIC_ADJACENT) {
            if (hasValidTrigger(centerTile)) {
                return centerTile;
            }

            List<Tile> searchArea = TiledService.getInstance().getAdjacentFrontAndBackTiles(centerTile);
            for (Tile tile : searchArea) {
                if (hasValidTrigger(tile)) {
                    return tile;
                }
            }
        } else {
            if (hasValidTrigger(centerTile)) {
                return centerTile;
            }
        }

        return null;
    }

    private boolean hasValidTrigger(Tile tile) {
        if (tile == null) return false;
        for (Zombie zombie : tile.getZombies()) {
            if (isValidTrigger(zombie)) return true;
        }
        return false;
    }

    private boolean isValidTrigger(Zombie zombie) {
        if (zombie.getZombieState() != null && zombie.isDeadOrDying()) {
            return false;
        }

        if (zombie.getZombieState() == ZombieState.FLYING) {
            return false;
        }

        if (zombie.isHypnotized()) {
            return false;
        }

        return true;
    }

    // تایل‌های محدوده‌ی تله را برمی‌گرداند
    private List<Tile> getTargetTiles(Tile centerTile) {
        TiledService service = TiledService.getInstance();
        List<Tile> targets = new ArrayList<>();

        if (centerTile == null) return targets;

        switch (pattern) {
            case SINGLE_TILE:
                targets.add(centerTile);
                break;

            case AREA_3X3:
                targets = service.getTilesIn3x3Area(centerTile);
                break;

            default:
                targets.add(centerTile);
                break;
        }

        return targets;
    }

    @Override
    public void applyBuff(String buffType) {
        if (buffType.equals("INSTANT_ARM")) {
            this.isArmed = true;
            this.currentSeconds = this.armingDurationSeconds;
        }
    }

    @Override
    // ارتقای سطح را روی تله اعمال می‌کند
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;

        if (upgrade.specialModifier == null) return;
        switch (upgrade.specialModifier) {
            case "Arm Time -1s":
                this.armingDurationSeconds = Math.max(0f, this.armingDurationSeconds - 1f);
                break;
            case "Arm Time -3s":
                this.armingDurationSeconds = Math.max(0f, this.armingDurationSeconds - 3f);
                break;
            case "Freeze Time +2s":
                this.freezeDurationSeconds += 2f;
                break;
            case "Can crush 2x":
                this.remainingUses = 2;
                break;
            case "Targets +1":
                if (this.maxTargets != Integer.MAX_VALUE) {
                    this.maxTargets++;
                }
                break;
        }
    }
}
