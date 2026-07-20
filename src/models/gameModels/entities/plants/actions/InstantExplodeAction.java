package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.effects.PlantFrozen;
import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.ExplosionPattern;
import models.gameModels.enums.PlantState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class InstantExplodeAction implements PlantAction {

    public enum ExplosionSpecial {
        NONE,
        FREEZE_ZOMBIES,
        THAW_PLANTS,
        DESTROY_GRAVE
    }

    private int damage;
    private int animationDurationTicks;
    private int currentTick = 0;
    private ExplosionPattern pattern;
    private ExplosionSpecial specialEffect;

    // ===== فیلدهای ارتقا (Level Up) =====
    private int freezeDurationTicks = ZombieFrozen.DEFAULT_DURATION_TICKS; // Freeze Time +2s
    private int bounceCount = 0;             // Grapeshot: Bounces +1
    private boolean explodeOnFinish = false; // Hot Potato / Grave Buster لول ۴
    private static final int FINISH_EXPLOSION_DAMAGE = 300; // دمیج انفجار پایانی

    public InstantExplodeAction(int damage, int animationDurationTicks, ExplosionPattern pattern, ExplosionSpecial specialEffect) {
        this.damage = damage;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;
        this.specialEffect = specialEffect;
    }

    public InstantExplodeAction(int damage, int animationDurationTicks, ExplosionPattern pattern) {
        this(damage, animationDurationTicks, pattern, ExplosionSpecial.NONE);
    }

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return"";
        }

        switch (plant.getState()) {
            case IDLE:
                plant.setState(PlantState.ACTIONING);
                break;

            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    plant.dying();
                }
                break;

            default:
                break;
        }
        return "";
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = getTargetTiles(plant.getTile());

        for (Tile tile : affectedTiles) {
            damageZombiesOnTile(tile);

            if (specialEffect == ExplosionSpecial.THAW_PLANTS) {
                thawTile(tile, plant);
            }

            if (specialEffect == ExplosionSpecial.DESTROY_GRAVE && tile.hasGrave()) {
                String released = tile.destroyGraveAndReleaseBonus();
                models.gameModels.CurrentGameData.postMessage("Grave Buster destroyed the grave at (" + tile.getCol() + ", " + tile.getRow() + ")!" + released);
            }
        }

        // Bounces +1 upgrade (Grapeshot): the explosion jumps to zombies outside the main area
        if (bounceCount > 0) {
            applyBounces(affectedTiles);
        }

        // Explode on Finish upgrade (Hot Potato / Grave Buster level 4): a 3x3 blast around the plant
        if (explodeOnFinish) {
            explodeOnFinishBlast(plant);
        }
    }

    /** the explosion must hit ALL zombies on the tile, not just the first one */
    private void damageZombiesOnTile(Tile tile) {
        // (copy the list because takeDamage may modify the zombie list)
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            // ignore friendly (hypnotized) zombies
            if (zombie.isHypnotized()) {
                continue;
            }

            if (damage > 0) {
                zombie.takeDamage(damage);
            }

            if (specialEffect == ExplosionSpecial.FREEZE_ZOMBIES) {
                zombie.addEffect(new ZombieFrozen(freezeDurationTicks));
            }
        }
    }

    /** Hot Potato: melts the ice of every frozen plant and frozen zombie on the tile (doc) */
    private void thawTile(Tile tile, Plant plant) {
        for (Plant targetPlant : tile.getPlants()) {
            if (targetPlant == plant) continue;
            boolean hadIce = targetPlant.getEffects().removeIf(effect -> effect instanceof PlantFrozen);
            if (hadIce) {
                models.gameModels.CurrentGameData.postMessage("Hot Potato melted the ice of "
                        + targetPlant.getPlantType().getPlantName()
                        + " at (" + tile.getCol() + ", " + tile.getRow() + ")!");
            }
        }
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            for (models.gameModels.effects.Effect effect : new ArrayList<>(zombie.getEffects())) {
                if (effect instanceof ZombieFrozen frozenZombieEffect) {
                    frozenZombieEffect.expireNow();
                    models.gameModels.CurrentGameData.postMessage("Hot Potato melted the ice of the "
                            + zombie.getType().getZombieName()
                            + " zombie at (" + tile.getCol() + ", " + tile.getRow() + ")!");
                }
            }
        }
    }

    /** Explode on Finish: after the main effect, a 3x3 explosion happens around the plant */
    private void explodeOnFinishBlast(Plant plant) {
        for (Tile tile : TiledService.getInstance().getTilesIn3x3Area(plant.getTile())) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (!zombie.isHypnotized()) {
                    zombie.takeDamage(FINISH_EXPLOSION_DAMAGE);
                }
            }
        }
    }

    // پرش انفجار (Bounce): به ازای هر پرش، یک زامبیِ خارج از خانه‌های منفجرشده دمیج می‌خورد
    private void applyBounces(List<Tile> alreadyHitTiles) {
        List<Zombie> candidates = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            if (alreadyHitTiles.contains(tile)) continue;
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized()) {
                    candidates.add(zombie);
                }
            }
        }
        for (int i = 0; i < bounceCount && i < candidates.size(); i++) {
            candidates.get(i).takeDamage(damage);
        }
    }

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

            case ROW:
                targets = service.getRowTiles(centerTile);
                break;

            case WHOLE_BOARD:
                targets = service.getAllTiles();
                break;
        }

        return targets;
    }

    // اعمال ارتقای لول روی فیلدهای انفجار آنی

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        // Dmg +X (مثلا Cherry Bomb: Dmg +600)
        this.damage += upgrade.dmg_chg;
        // recharge_chg (Cooldown -Xs) در خود Plant اعمال می‌شود

        if (upgrade.special_modifier == null) return;
        switch (upgrade.special_modifier) {
            case "Freeze Time +2s": // Ice-shroom
                this.freezeDurationTicks += 20;
                break;
            case "Bounces +1": // Grapeshot
                this.bounceCount++;
                break;
            case "Melt Area 3x3": // Hot Potato: به جای یک خانه، ۳x۳ را آب می‌کند
                this.pattern = ExplosionPattern.AREA_3X3;
                break;
            case "Explode on Finish": // Hot Potato / Grave Buster لول ۴
                this.explodeOnFinish = true;
                break;
            case "Eat Time -1s": // Grave Buster: خوردن قبر یک ثانیه سریع‌تر
                this.animationDurationTicks = Math.max(1, this.animationDurationTicks - 10);
                break;
        }
    }
}
