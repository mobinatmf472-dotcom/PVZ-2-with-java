package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.effects.Chilled;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class MeleeAction implements PlantAction {

    public enum MeleeTargetPattern {
        FRONT_AND_BACK,
        AREA_3X3,
        FRONT_ONLY
    }

    private int damage;
    private float cooldownSeconds;
    private float animationSeconds;
    private MeleeTargetPattern pattern;
    private boolean scalesOverTime;

    private float currentSeconds; // was currentTick (int)
    private float aliveSeconds = 0f; // was aliveTicks (int)
    private int maxGrowthStage = 3;

    private boolean warming = false;
    private float warmthSeconds = 0f; // was warmthTick (int)

    private int reachTiles = 1;

    // جهت ضربه‌ی همین چرخه‌ی ACTIONING (مثل SplitPea): فقط برای FRONT_AND_BACK
    // قفل می‌شود تا انیمیشن جلو/عقب Wasabi Whip عوض شود
    private boolean meleeFrontActive = false;
    private boolean meleeBackActive = false;

    public MeleeAction(int damage, int coolDownInTicks, int animationDurationTicks, MeleeTargetPattern pattern,
            boolean scalesOverTime) {
        this.damage = damage;
        // cooldown/animation arrive in legacy ticks; stored as seconds
        this.cooldownSeconds = coolDownInTicks / 10f;
        this.animationSeconds = animationDurationTicks / 10f;
        this.pattern = pattern;
        this.scalesOverTime = scalesOverTime;
        this.currentSeconds = this.cooldownSeconds;
    }

    public MeleeAction(int damage, int coolDownInTicks, int animationDurationTicks, MeleeTargetPattern pattern) {
        this(damage, coolDownInTicks, animationDurationTicks, pattern, false);
    }

    public MeleeAction withWarming() {
        this.warming = true;
        return this;
    }

    @Override
    // هر فریم (بر اساس delta) بررسی می‌کند زامبی در برد حمله‌ی نزدیک هست یا نه و حمله می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        aliveSeconds += delta;

        if (warming) {
            warmthSeconds += delta;
            if (warmthSeconds >= 2.0f) {
                warmthSeconds = 0f;
                applyWarmth(plant);
            }
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentSeconds += delta;
                if (currentSeconds >= animationSeconds) {
                    executeAction(plant);
                    currentSeconds = 0f;
                    plant.setState(PlantState.IDLE);
                }
                break;

            default:
                if (hasTarget(plant)) {
                    currentSeconds += delta;
                    if (currentSeconds >= cooldownSeconds) {
                        currentSeconds = 0f;
                        lockMeleeDirections(plant);
                        plant.setState(PlantState.ACTIONING);
                    }
                } else {
                    if (currentSeconds < cooldownSeconds) {
                        currentSeconds += delta;
                    }
                }
                break;
        }
    }

    @Override
    // حمله‌ی نزدیک را روی هدف‌ها اجرا می‌کند
    public void executeAction(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());
        int finalDamage = damage;

        if (scalesOverTime) {
            finalDamage = 15 * getGrowthStage();
        }

        for (Tile tile : targetTiles) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (zombie.isSubmerged()) continue;

                if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) {
                    com.workshop.models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() +
                            " dealt " + finalDamage + " melee damage!");
                    zombie.takeDamage(finalDamage);

                    if (warming) {
                        meltZombie(zombie);
                    }
                }
            }
            for (Plant plantOnTile : new ArrayList<>(tile.getPlants())) {
                if (plantOnTile != null && plantOnTile.isOctopused()) {
                    plantOnTile.damageOctopus(finalDamage);
                }
            }
        }
    }

    // Kiwi Beast: مرحله ۱ تا ۲۴ث، مرحله ۲ تا ۷۲ث، بعد مرحله ۳ — مساحت و دمیج با هم بزرگ می‌شوند
    public int getGrowthStage() {
        if (!scalesOverTime) return 1;
        int stage = 1;
        if (aliveSeconds >= 24f) stage = 2;
        if (aliveSeconds >= 72f) stage = 3;
        return Math.min(stage, maxGrowthStage);
    }

    public int getAoeRadiusTiles() {
        if (pattern != MeleeTargetPattern.AREA_3X3) return reachTiles;
        return scalesOverTime ? getGrowthStage() : 1;
    }

    public boolean isMeleeFrontActive() {
        return meleeFrontActive;
    }

    public boolean isMeleeBackActive() {
        return meleeBackActive;
    }

    private void lockMeleeDirections(Plant plant) {
        meleeFrontActive = false;
        meleeBackActive = false;
        if (plant == null || plant.getTile() == null || pattern != MeleeTargetPattern.FRONT_AND_BACK) {
            return;
        }
        meleeFrontActive = hasHostileOnTiles(getFrontTiles(plant.getTile()));
        meleeBackActive = hasHostileOnTiles(getBackTiles(plant.getTile()));
    }

    private boolean hasOctopusedPlantOnTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Plant plantOnTile : tile.getPlants()) {
                if (plantOnTile != null && plantOnTile.isOctopused()) return true;
            }
        }
        return false;
    }

    private boolean hasHostileOnTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isSubmerged()) continue;
                if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) return true;
            }
        }
        return hasOctopusedPlantOnTiles(tiles);
    }

    private List<Tile> getFrontTiles(Tile centerTile) {
        List<Tile> tiles = new ArrayList<>();
        if (centerTile == null) return tiles;
        tiles.add(centerTile);
        List<Tile> ahead = TiledService.getInstance().getTilesAheadInRow(centerTile);
        for (int index = 0; index < Math.min(reachTiles, ahead.size()); index++) {
            tiles.add(ahead.get(index));
        }
        return tiles;
    }

    private List<Tile> getBackTiles(Tile centerTile) {
        List<Tile> tiles = new ArrayList<>();
        if (centerTile == null) return tiles;
        List<Tile> behind = TiledService.getInstance().getTilesBehindInRow(centerTile);
        for (int index = 0; index < Math.min(reachTiles, behind.size()); index++) {
            tiles.add(behind.get(index));
        }
        return tiles;
    }

    private boolean hasTarget(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());
        for (Tile tile : targetTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isSubmerged()) continue;
                if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) {
                    return true;
                }
            }
        }
        return hasOctopusedPlantOnTiles(targetTiles);
    }

    private void applyWarmth(Plant plant) {
        if (plant.getTile() == null) return;
        List<Tile> warmTiles = new ArrayList<>(getTargetTiles(plant.getTile()));
        warmTiles.add(plant.getTile());
        for (Tile tile : warmTiles) {
            for (Plant plant2 : new ArrayList<>(tile.getPlants())) {
                plant2.getEffects().removeIf(effect -> effect instanceof com.workshop.models.gameModels.effects.PlantFrozen);
            }
        }
    }

    private void meltZombie(Zombie zombie) {
        for (Effect effect : new ArrayList<>(zombie.getEffects())) {
            if (effect instanceof com.workshop.models.gameModels.effects.Chilled) {
                ((Chilled) effect).expireNow();
            }
            if (effect instanceof com.workshop.models.gameModels.effects.ZombieFrozen) {
                ((ZombieFrozen) effect).expireNow();
            }
        }
    }

    // تایل‌های هدف حمله‌ی نزدیک را برمی‌گرداند
    private List<Tile> getTargetTiles(Tile centerTile) {
        List<Tile> tiles = new ArrayList<>();
        if (centerTile == null) return tiles;

        switch (pattern) {
            case FRONT_AND_BACK:
                if (reachTiles <= 1) {
                    tiles = new ArrayList<>(TiledService.getInstance().getAdjacentFrontAndBackTiles(centerTile));
                } else {
                    List<Tile> aheadList = TiledService.getInstance().getTilesAheadInRow(centerTile);
                    List<Tile> behindList = TiledService.getInstance().getTilesBehindInRow(centerTile);
                    for (int index = 0; index < Math.min(reachTiles, aheadList.size()); index++) tiles
                            .add(aheadList.get(index));
                    for (int index2 = 0; index2 < Math.min(reachTiles, behindList.size()); index2++) tiles
                            .add(behindList.get(index2));
                }
                tiles.add(centerTile);
                break;
            case AREA_3X3:
                if (scalesOverTime) {
                    tiles = TiledService.getInstance().getTilesInRadius(centerTile, getAoeRadiusTiles());
                } else {
                    tiles = TiledService.getInstance().getTilesIn3x3Area(centerTile);
                }
                break;
            case FRONT_ONLY:
                List<Tile> ahead = TiledService.getInstance().getTilesAheadInRow(centerTile);
                for (int index = 0; index < Math.min(reachTiles, ahead.size()); index++) {
                    tiles.add(ahead.get(index));
                }
                break;
        }
        return tiles;
    }

    @Override
    // ارتقای سطح را روی حمله‌ی نزدیک اعمال می‌کند
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;

        if (upgrade.intervalChg != 0) {
            this.cooldownSeconds = Math.max(0.1f, this.cooldownSeconds + (float) upgrade.intervalChg);
        }

        if (upgrade.specialModifier == null) return;
        switch (upgrade.specialModifier) {
            case "Atk Speed +10%":
                this.cooldownSeconds = Math.max(0.1f, this.cooldownSeconds * 0.9f);
                break;
            case "Digest -2s":
                this.cooldownSeconds = Math.max(0.1f, this.cooldownSeconds - 2f);
                break;
            case "Digest -3s":
                this.cooldownSeconds = Math.max(0.1f, this.cooldownSeconds - 3f);
                break;
            case "Range +1 Tile":
                this.reachTiles++;
                break;
            case "Max Size +1":
                this.maxGrowthStage++;
                break;
        }
    }
}
