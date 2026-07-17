package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.ZombieState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class MeleeAction implements PlantAction {

    public enum MeleeTargetPattern {
        FRONT_AND_BACK,
        AREA_3X3,
        FRONT_ONLY
    }

    private int damage;
    private int coolDownInTicks;
    private int animationDurationTicks;
    private MeleeTargetPattern pattern;
    private boolean scalesOverTime;

    private int currentTick;
    private int aliveTicks = 0;
    // حداکثر مرحله رشد (Kiwibeast: Max Size +1 ← یک مرحله بیشتر)
    private int maxGrowthStage = 3;

    // Wasabi Whip: گرم‌کننده محیط (آب کردن یخ گیاهان اطراف)
    private boolean warming = false;
    private int warmthTick = 0;

    // برد ضربه بر حسب خانه (ارتقای Range +1 Tile)
    private int reachTiles = 1;

    public MeleeAction(int damage, int coolDownInTicks, int animationDurationTicks, MeleeTargetPattern pattern, boolean scalesOverTime) {
        this.damage = damage;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;
        this.scalesOverTime = scalesOverTime;
        this.currentTick = coolDownInTicks;
    }

    public MeleeAction(int damage, int coolDownInTicks, int animationDurationTicks, MeleeTargetPattern pattern) {
        this(damage, coolDownInTicks, animationDurationTicks, pattern, false);
    }

    // فعال کردن خاصیت گرم‌کنندگی (برای Wasabi Whip)
    public MeleeAction withWarming() {
        this.warming = true;
        return this;
    }

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return "";
        }

        aliveTicks++;

        // Wasabi Whip: هر ۲ ثانیه محیط اطراف را گرم می‌کند
        if (warming) {
            warmthTick++;
            if (warmthTick >= 20) {
                warmthTick = 0;
                applyWarmth(plant);
            }
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                }
                break;

            default:
                if (hasTarget(plant)) {
                    currentTick++;
                    if (currentTick >= coolDownInTicks) {
                        currentTick = 0;
                        plant.setState(PlantState.ACTIONING);
                    }
                } else {
                    if (currentTick < coolDownInTicks) {
                        currentTick++;
                    }
                }
                break;
        }
        return "";
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());
        int finalDamage = damage;

        if (scalesOverTime) {
            // هر ۱۵۰ تیک یک مرحله رشد؛ دمیج هر مرحله ۱۵ واحد بیشتر
            int stage = Math.min(aliveTicks / 150 + 1, maxGrowthStage);
            finalDamage = 15 * stage;
        }

        for (Tile tile : targetTiles) {
            // ضربه باید به «همه» زامبی‌های داخل خانه هدف بخورد نه فقط اولین زامبی
            // (کپی می‌گیریم چون takeDamage ممکن است لیست را تغییر دهد)
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (zombie.isSubmerged()) continue; // doc: melee cannot reach an underwater Snorkel

                // حمله فقط به زامبی‌های دشمنِ زنده
                if (!zombie.isHypnotized() && zombie.getZombieState() != ZombieState.DEAD) {
                    models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " dealt " + finalDamage + " melee damage!");
                    zombie.takeDamage(finalDamage);

                    // ضربه داغ: سرمازدگی/یخ‌زدگی زامبی ضربه‌خورده را آب می‌کند
                    if (warming) {
                        meltZombie(zombie);
                    }
                }
            }
        }
    }

    private boolean hasTarget(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());
        for (Tile tile : targetTiles) {
            // باید همه زامبی‌های خانه چک شوند؛ ممکن است اولی هیپنوتیزم باشد ولی دومی دشمن باشد
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isSubmerged()) continue; // an underwater Snorkel is not a reachable melee target
                if (!zombie.isHypnotized() && zombie.getZombieState() != ZombieState.DEAD) {
                    return true;
                }
            }
        }
        return false;
    }

    // گرم کردن محیط: آب کردن یخ (PlantFrozen) گیاهان خانه‌های اطراف
    private void applyWarmth(Plant plant) {
        if (plant.getTile() == null) return;
        List<Tile> warmTiles = new ArrayList<>(getTargetTiles(plant.getTile()));
        warmTiles.add(plant.getTile());
        for (Tile tile : warmTiles) {
            for (Plant p : new ArrayList<>(tile.getPlants())) {
                p.getEffects().removeIf(effect -> effect instanceof models.gameModels.effects.PlantFrozen);
            }
        }
    }

    // از بین بردن افکت‌های سرما روی زامبی ضربه‌خورده
    private void meltZombie(Zombie zombie) {
        for (models.gameModels.effects.Effect effect : new ArrayList<>(zombie.getEffects())) {
            if (effect instanceof models.gameModels.effects.Chilled) {
                ((models.gameModels.effects.Chilled) effect).expireNow();
            }
            if (effect instanceof models.gameModels.effects.ZombieFrozen) {
                ((models.gameModels.effects.ZombieFrozen) effect).expireNow();
            }
        }
    }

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
                    for (int i = 0; i < Math.min(reachTiles, aheadList.size()); i++) tiles.add(aheadList.get(i));
                    for (int i = 0; i < Math.min(reachTiles, behindList.size()); i++) tiles.add(behindList.get(i));
                }
                // zombies eat a plant while standing on ITS OWN tile, so the plant must
                // also be able to punch the zombie right on top of it
                tiles.add(centerTile);
                break;
            case AREA_3X3:
                tiles = TiledService.getInstance().getTilesIn3x3Area(centerTile);
                break;
            case FRONT_ONLY:
                List<Tile> ahead = TiledService.getInstance().getTilesAheadInRow(centerTile);
                for (int i = 0; i < Math.min(reachTiles, ahead.size()); i++) {
                    tiles.add(ahead.get(i));
                }
                break;
        }
        return tiles;
    }

    // اعمال ارتقای لول روی فیلدهای ضربه فیزیکی

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmg_chg;

        if (upgrade.interval_chg != 0) {
            this.coolDownInTicks = Math.max(1, this.coolDownInTicks + (int) Math.round(upgrade.interval_chg * 10));
        }

        if (upgrade.special_modifier == null) return;
        switch (upgrade.special_modifier) {
            case "Atk Speed +10%": // Bonk Choy / Phat Beet
                this.coolDownInTicks = Math.max(1, (int) Math.round(this.coolDownInTicks * 0.9));
                break;
            case "Digest -2s": // Chomper
                this.coolDownInTicks = Math.max(1, this.coolDownInTicks - 20);
                break;
            case "Digest -3s": // Chomper
                this.coolDownInTicks = Math.max(1, this.coolDownInTicks - 30);
                break;
            case "Range +1 Tile": // Wasabi Whip
                this.reachTiles++;
                break;
            case "Max Size +1": // Kiwibeast: یک مرحله رشد بیشتر (دمیج تا ۶۰)
                this.maxGrowthStage++;
                break;
        }
    }
}
