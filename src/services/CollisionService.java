package services;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import models.Game;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.effects.*;
import models.gameModels.entities.LawnMover;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantProjectileType;
import models.gameModels.enums.ZombieState;

public class CollisionService {

    private final Game game;
    private static final int TILE_WIDTH = 100; // عرض هر خانه (در کل پروژه: ۱ خانه = ۱۰۰ پیکسل)

    public CollisionService(Game game) {
        this.game = game;
    }

    private boolean checkZombieCollistonWithProjectTile(PlantProjectile plantProj, Zombie zombie) {
        if (plantProj.isDestroyed()) return false;
        if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) return false;
        if (plantProj.getRow() != zombie.getRow()) return false;
        if (plantProj.hasAlreadyHit(zombie)) return false;
        // doc (Big Wave Beach): the Parasol/Umbrella zombie deflects ALL lobbed shots
        if (zombie.getType() == models.gameModels.enums.ZombieType.PARASOL && plantProj.isLobbed()) return false;

        boolean canHit;
        if (plantProj.isLobbed()) {
            canHit = plantProj.hasLanded() && isHitting(plantProj, zombie);
        } else {
            canHit = isHitting(plantProj, zombie);
        }

        if (!canHit) return false;

        plantProj.markHit(zombie);

        if (plantProj.getType() != PlantProjectileType.FUME) {
            if (!plantProj.consumePierce()) {
                plantProj.destroy();
            }
        }

        if (plantProj.getType() == PlantProjectileType.POISON_PEA) {
            zombie.addEffect(new Poisoned(game.getElapsedTime(), plantProj.getDamage()));
        } else if (plantProj.getType() == PlantProjectileType.BUTTER) {
            zombie.addEffect(new Butter(game.getElapsedTime()));
            zombie.takeDamage(plantProj.getDamage());
        } else {
            zombie.takeDamage(plantProj.getDamage());
        }

        // در فصل غارهای یخی، زامبی‌ها با تیر یخی گیاهان یخ/سرما نمی‌زنند (طبق داک)
        if ((plantProj.getType() == PlantProjectileType.SNOW_PEA
            || plantProj.getType() == PlantProjectileType.WINTER_MELON)
            && game.getStrategyType() != GameStrategyType.FROZEN_LAND) {
            int duration = plantProj.getEffectDurationTicks() > 0
                ? plantProj.getEffectDurationTicks()
                : Chilled.DEFAULT_DURATION_TICKS;
            zombie.addEffect(new Chilled(game.getElapsedTime(), duration));
        }

        if (plantProj.getType() == PlantProjectileType.FIRE_PEA
            || plantProj.getType() == PlantProjectileType.PEPPER) {
            for (Effect effect : new ArrayList<>(zombie.getEffects())) {
                if (effect instanceof Chilled) {
                    ((Chilled) effect).expireNow();
                }
                if (effect instanceof ZombieFrozen) {
                    ((ZombieFrozen) effect).expireNow();
                }
            }
        }

        if (plantProj.getSplashDamage() > 0) {
            for (Zombie other : game.getCurrentGameData().getZombies()) {
                if (other == zombie || other.isHypnotized() || other.getZombieState() == ZombieState.DEAD) continue;
                if (other.getRow() == zombie.getRow() && other.getColumn() == zombie.getColumn()) {
                    other.takeDamage(plantProj.getSplashDamage());
                }
            }
        }

        return true;
    }


    public void updateCollisions() {
        checkZombiesWithPlantsCollisions();
        checkProjectilesWithZombiesCollisions();
        checkZombiesWithZombiesCollisions();
        checkProjectilesWithGrave();
        checkProjectilesWithFrozenPlantIce();
        checkProjectilesWithPlantsCollisions();
        // lawn mower checks run separately in GameEngine via updateLawnMowers()
    }

    private void checkProjectilesWithZombiesCollisions() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();

        for (Projectile projectile : new ArrayList<>(projectiles)) { // کپی؛ چون destroy() خودش از لیست حذف می‌کند
            // اطمینان از اینکه پرتابه متعلق به گیاهان است
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;
            if (plantProj.isDestroyed()) continue;
            // a projectile reflected by a Juggler moves LEFT and now targets plants, not zombies
            // (Rotobaga fix) diagonal shots can fly back-left and must still hit zombies;
            // only straight left-moving shots are Juggler reflections that target plants
            if (plantProj.getSpeed() != null && plantProj.getSpeed().x < 0 && plantProj.getSpeed().y == 0) continue;

            // 🌟 FUME عبوری است: به «همه» زامبی‌های در مسیر دمیج می‌زند
            // (چون ممکن است چند زامبی همزمان روی یک خانه باشند، نباید بعد از اولی متوقف شویم)
            if (plantProj.getType() == PlantProjectileType.FUME) {
                for (Zombie zombie : zombies) {
                    if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) continue;
                    if (zombie.isSubmerged()) continue; // fume is not lobbed; an underwater Snorkel is safe
                    if (plantProj.getRow() == zombie.getRow() && isHitting(plantProj, zombie)
                        && !plantProj.hasAlreadyHit(zombie)) {
                        plantProj.markHit(zombie);
                        zombie.takeDamage(plantProj.getDamage());
                    }
                }
                continue;
            }

            // پرتابه معمولی: چون ممکن است چند زامبی روی یک خانه/مسیر باشند،
            // باید فقط به «نزدیک‌ترین» زامبیِ برخوردکرده اصابت کند نه اولین زامبیِ لیست
            Zombie hitTarget = null;
            for (Zombie zombie : zombies) {
                if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) continue;
                if (zombie.isSubmerged() && !plantProj.isLobbed()) continue; // doc: only lobbers hit an underwater Snorkel
                // doc (Big Wave Beach): the Parasol/Umbrella zombie deflects ALL lobbed shots
                if (zombie.getType() == models.gameModels.enums.ZombieType.PARASOL && plantProj.isLobbed()) continue;
                // doc (Dark Ages): fiery shots have NO effect on the Imp Dragon
                if (zombie.hasTag(models.gameModels.enums.ZombieTagType.FIRE_IMMUNE)
                        && (plantProj.getType() == PlantProjectileType.FIRE_PEA
                            || plantProj.getType() == PlantProjectileType.PEPPER)) continue;
                if (plantProj.getRow() != zombie.getRow()) continue;
                if (plantProj.hasAlreadyHit(zombie)) continue;

                boolean canHit;
                if (plantProj.isLobbed()) {
                    // پرتابه منجنیقی فقط وقتی به زمین می‌خوره دمیج میده
                    canHit = plantProj.hasLanded() && isHitting(plantProj, zombie);
                } else {
                    // پرتابه مستقیم در هوا هم برخورد می‌کنه
                    canHit = isHitting(plantProj, zombie);
                }

                if (canHit && (hitTarget == null || zombie.getPosition().x < hitTarget.getPosition().x)) {
                    hitTarget = zombie;
                }
            }

            // اعمال دمیج و تخریب در صورت برخورد
            if (hitTarget != null) {
                plantProj.markHit(hitTarget);

                // نفوذ (Pierce): اگر ظرفیت عبور باقی مانده باشد، تیر نابود نمی‌شود
                if (!plantProj.consumePierce()) {
                    plantProj.destroy();
                }

                if (plantProj.getType() == PlantProjectileType.POISON_PEA) {
                    hitTarget.addEffect(new Poisoned(game.getElapsedTime(), plantProj.getDamage()));
                } else if (plantProj.getType() == PlantProjectileType.BUTTER) {
                    hitTarget.addEffect(new Butter(game.getElapsedTime()));
                    hitTarget.takeDamage(plantProj.getDamage());
                } else {
                    hitTarget.takeDamage(plantProj.getDamage());
                }

                // سرمازدگی (Snow Pea / Winter Melon) — در فصل غارهای یخی اثر ندارد (طبق داک)
                if ((plantProj.getType() == PlantProjectileType.SNOW_PEA
                    || plantProj.getType() == PlantProjectileType.WINTER_MELON)
                    && game.getStrategyType() != GameStrategyType.FROZEN_LAND) {
                    int duration = plantProj.getEffectDurationTicks() > 0
                        ? plantProj.getEffectDurationTicks()
                        : Chilled.DEFAULT_DURATION_TICKS;
                    hitTarget.addEffect(new Chilled(game.getElapsedTime(), duration));
                }

                // تیر آتشی (Torchwood): برخورد آن یخ‌زدگی و سرمازدگی زامبی را آب می‌کند
                if (plantProj.getType() == PlantProjectileType.FIRE_PEA
                    || plantProj.getType() == PlantProjectileType.PEPPER) {
                    for (Effect effect : new ArrayList<>(hitTarget.getEffects())) {
                        if (effect instanceof Chilled) ((Chilled) effect).expireNow();
                        if (effect instanceof ZombieFrozen) ((ZombieFrozen) effect).expireNow();
                    }
                }

                // آسیب مساحتی (Melon-pult / Winter Melon): بقیه زامبی‌های همان خانه هم دمیج می‌خورند
                if (plantProj.getSplashDamage() > 0) {
                    for (Zombie other : zombies) {
                        if (other == hitTarget || other.isHypnotized() || other.getZombieState() == ZombieState.DEAD) continue;
                        if (other.getRow() == hitTarget.getRow() && other.getColumn() == hitTarget.getColumn()) {
                            other.takeDamage(plantProj.getSplashDamage());
                        }
                    }
                }
            }
        }
    }

    private void checkProjectilesWithGrave() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay(); // plants/graves live on the CurrentGameData grid

        for (Projectile projectile : new ArrayList<>(projectiles)) { // کپی؛ چون destroy() خودش از لیست حذف می‌کند
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;

            // 🌟 تیر منجنیقی از روی قبر رد میشه و کاری بهش نداره
            if (plantProj.isLobbed()) continue;

            int row = plantProj.getRow();
            int col = (int) (plantProj.getPosition().x / TILE_WIDTH);

            if (isValidTileCoordinate(col, row, tiles)) {
                Tile currentTile = tiles[row][col];

                // قبر جلوی تیرهای مستقیم گیاهان را می‌گیرد (مصر باستان / عصر تاریکی)
                if (currentTile.hasGrave()) {
                    currentTile.getGrave().decreaseHP(plantProj.getDamage());
                    plantProj.destroy();
                }

                // Barrel Roller doc: the barrel also blocks straight shots (it lives on the
                // CurrentGameData grid, the same grid used by show map and Tomb Raiser graves)
                if (!plantProj.isDestroyed() && game.getCurrentGameData() != null) {
                    Tile[][] dataTiles = game.getCurrentGameData().getGamePlay();
                    if (isValidTileCoordinate(col, row, dataTiles) && dataTiles[row][col] != null
                            && dataTiles[row][col].hasBarrel()) {
                        models.gameModels.entities.Barrel barrel = dataTiles[row][col].getBarrel();
                        barrel.decreaseHP(plantProj.getDamage());
                        plantProj.destroy();
                        if (barrel.getHp() <= 0) {
                            dataTiles[row][col].setBarrel(null);
                            // when the barrel breaks, two imps come out of it in this row
                            models.gameModels.entities.zombies.zombieAbilities.BarrelRoll.releaseImps(row, col);
                        }
                    }
                }
            }
        }
    }

    /**
     * فصل غارهای یخی: تیر گیاهان به یخِ گیاهانِ کاملا یخ‌زده می‌خورد و آن را خراب می‌کند.
     * تیر آتشین (Fire Pea) یخ را بلافاصله از بین می‌برد (طبق داک).
     */
    private void checkProjectilesWithFrozenPlantIce() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay(); // plants/graves live on the CurrentGameData grid

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;
            if (plantProj.isDestroyed() || plantProj.isLobbed()) continue;

            int row = plantProj.getRow();
            int col = (int) (plantProj.getPosition().x / TILE_WIDTH);
            if (!isValidTileCoordinate(col, row, tiles)) continue;

            Tile tile = tiles[row][col];
            for (Plant plant : new ArrayList<>(tile.getPlants())) {
                if (!plant.isFullyFrozen()) continue;

                if (plantProj.getType() == PlantProjectileType.FIRE_PEA) {
                    plant.getFrozenEffect().melt(plant); // تیر آتشین یخ را فورا آب می‌کند
                } else {
                    plant.getFrozenEffect().damageIce(plant, plantProj.getDamage());
                }
                plantProj.destroy();
                break;
            }
        }
    }

    // متد کمکی برای تشخیص رسیدن تیر افقی به زامبی
    private boolean isHitting(Projectile projectile, Zombie zombie) {
        // فاصله مجاز برای برخورد. اگر تیر از زامبی رد شده باشد یا به او رسیده باشد برخورد ثبت می‌شود.
        return projectile.getPosition().x >= zombie.getPosition().x;
    }

    // ==========================================
    // بقیه متدهایی که قبلاً با هم نوشتیم
    // ==========================================

    private void checkZombiesWithPlantsCollisions() {
        Tile[][] tiles = game.getCurrentGameData().getGamePlay(); // plants/graves live on the CurrentGameData grid
        List<Zombie> allZombies = game.getCurrentGameData().getZombies();

        for (Zombie zombie : allZombies) {
            if (zombie.isHypnotized()) continue;

            // Dodo/Prospector: a flying zombie passes OVER plants and must not stop to eat them
            if (zombie.isFlyingNow()) continue;

            if (isValidTileCoordinate(zombie.getColumn(), zombie.getRow(), tiles)) {
                // gamePlay به شکل [row][col] ایندکس می‌شود
                Tile tile = tiles[zombie.getRow()][zombie.getColumn()];

                // چون ممکن است چند گیاه روی یک خانه باشند (stack)،
                // زامبی همیشه اول گیاه محافظ (Pumpkin) و بعد بالاترین گیاه را می‌خورد
                Plant targetPlant = tile.getTargetPlantForZombie();
                if (targetPlant != null && targetPlant.getHp() > 0) {
                    // Dark Ages: cat plants are not eaten; zombies walk right past them
                    if (targetPlant.isCatCursed()) continue;
                    // Dark Ages: the Wizard never eats a plant it reaches; it turns it into a cat instead
                    if (zombie.getType() == models.gameModels.enums.ZombieType.WIZARD) {
                        targetPlant.getEffects().add(new models.gameModels.effects.CatCurse(zombie));
                        continue;
                    }
                    // doc (Arcade/Troglobite): while the zombie still pushes its machine/ice
                    // block, any plant it reaches is crushed instantly and it keeps moving
                    if (zombie.hasTag(models.gameModels.enums.ZombieTagType.ICE_OR_ARCADE_PUSHER)
                            && zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                        targetPlant.die();
                        continue;
                    }
                    zombie.prepareForAttacking(targetPlant);
                }
            }
        }
    }

    private void checkZombiesWithZombiesCollisions() {
        List<Zombie> allZombies = game.getCurrentGameData().getZombies();
        List<Zombie> normalZombies = new ArrayList<>();
        List<Zombie> hypnotizedZombies = new ArrayList<>();

        for (Zombie zombie : allZombies) {
            if (zombie.isHypnotized()) hypnotizedZombies.add(zombie);
            else normalZombies.add(zombie);
        }

        for (Zombie normalZombie : normalZombies) {
            for (Zombie hypnotizedZombie : hypnotizedZombies) {
                if (normalZombie.getRow() == hypnotizedZombie.getRow() &&
                    normalZombie.getColumn() == hypnotizedZombie.getColumn()) {

                    // doc (Arcade/Troglobite): the pushed machine/ice block kills a hypnotized zombie on contact
                    if (normalZombie.hasTag(models.gameModels.enums.ZombieTagType.ICE_OR_ARCADE_PUSHER)
                            && normalZombie.getArmors() != null && !normalZombie.getArmors().isEmpty()) {
                        hypnotizedZombie.takeDamage(hypnotizedZombie.getHp());
                        continue;
                    }

                    normalZombie.prepareForAttacking(hypnotizedZombie);
                    hypnotizedZombie.prepareForAttacking(normalZombie);
                }
            }
        }
    }

    private boolean isValidTileCoordinate(int column, int row, Tile[][] tiles) {
        // gamePlay به شکل [row][col] است: row باید کوچکتر از tiles.length باشد
        return row >= 0 && row < tiles.length && column >= 0 && column < tiles[0].length;
    }

    // ==========================================
    // LawnMover methods
    // این متدها از داخل updateCollisions() کال می‌شوند:
    // 1) checkZombieReachedEndAndTriggerLawnMover()
    // 2) checkLawnMoverWithZombie()
    // ==========================================

    private String checkZombieReachedEndAndTriggerLawnMover() {
        List<Zombie> zombies = game.getCurrentGameData().getZombies();
        List<LawnMover> mowers = game.getCurrentGameData().getLawnMovers();

        if (zombies == null) return "";

        StringBuilder sb = new StringBuilder();
        for (Zombie zombie : new ArrayList<>(zombies)) {
            if (zombie == null) continue;
            if (zombie.isHypnotized()) continue;
            if (zombie.getZombieState() == ZombieState.DEAD) continue;
            if (!zombies.contains(zombie)) continue; // در همین تیک توسط ماشین کشته شده

            if (!hasZombieReachedEnd(zombie)) continue;

            int row = zombie.getRow();
            LawnMover mower = findLawnMoverByRow(row, mowers);

            // بار دوم: ماشین این ردیف قبلا مصرف شده — بازیکن می‌بازد
            if (mower == null || mower.isDestroyed()) {
                sb.append(GameMechanismMessages.GAME_OVER_LOSER.getFormatted());
                game.setGameOver(true);
                return sb.toString();
            }

            // بار اول: فعال شدن ماشین + کشتن همه زامبی‌های همین ردیف (به جز رئیس)
            if (!mower.isActive()) {
                mower.setActive(true);
                sb.append(GameMechanismMessages.LAWN_MOWER_TRIGGERED.getFormatted(row));
                sb.append(mowZombiesInRow(mower));
            }
        }
        return sb.toString();
    }

    private boolean hasZombieReachedEnd(Zombie zombie) {
        // \ud83c\udf1f ستون 0 خودش خانه قابل بازی است؛ «انتهای ردیف» یعنی عبور از لبه چپ ستون 0
        // (مبدا مختصات بالا-چپ است و زامبی‌ها به سمت x کمتر حرکت می‌کنند)
        return zombie.getPosition() != null && zombie.getPosition().x <= 0;
    }

    private LawnMover findLawnMoverByRow(int row, List<LawnMover> mowers) {
        if (mowers == null) return null;

        for (LawnMover mower : mowers) {
            if (mower != null && mower.getLine() == row) {
                return mower;
            }
        }
        return null;
    }

    private String checkLawnMoverWithZombie() {
        List<LawnMover> mowers = game.getCurrentGameData().getLawnMovers();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();

        if (mowers == null || zombies == null) return "";

        StringBuilder sb = new StringBuilder();
        for (LawnMover mower : new ArrayList<>(mowers)) {
            if (mower == null || !mower.isActive() || mower.isDestroyed()) continue;

            double mowerX = mower.getPosition() != null ? mower.getPosition().x : Double.NEGATIVE_INFINITY;
            int mowerRow = mower.getLine();

            for (Zombie zombie : new ArrayList<>(zombies)) {
                if (zombie == null) continue;
                if (zombie.getZombieState() == ZombieState.DEAD) continue;
                if (!zombies.contains(zombie)) continue;
                if (zombie.getRow() != mowerRow || isBossZombie(zombie)) continue;

                boolean isHit = zombie.getPosition() == null || zombie.getPosition().x <= mowerX;
                if (isHit) {
                    // dying() زامبی را از تایل و همه لیست‌های CurrentGameData حذف می‌کند
                    sb.append("Lawn mower in row ").append(mowerRow).append(" killed: ")
                            .append(zombie.getType() != null ? zombie.getType().getZombieName() : zombie.getClass().getSimpleName()).append("\n");
                    game.getCurrentGameData().increaseZombiesKilledWithLawnMover(); QuestService.onLawnMowerKill(); // کوئست «وقت چمن‌زنی»
                    zombie.dying();
                }
            }
        }
        return sb.toString();
    }

    /**
     * برخورد پرتابه‌ها با گیاهان: پرتابه زامبی‌ها (ZombieProjectile) و تیرهای
     * منعکس‌شده (سرعت x منفی) به گیاهِ روی همان خانه دمیج می‌زنند.
     */
    private void checkProjectilesWithPlantsCollisions() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay(); // plants/graves live on the CurrentGameData grid
        if (projectiles == null || tiles == null) return;

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (projectile == null || projectile.isDestroyed()) continue;

            boolean movesTowardPlants = projectile instanceof models.gameModels.entities.projectile.ZombieProjectile
                    || (projectile.getSpeed() != null && projectile.getSpeed().x < 0 && projectile.getSpeed().y == 0);
            if (!movesTowardPlants) continue;

            // پرتابه منجنیقی فقط بعد از فرود دمیج می‌زند
            if (projectile.isLobbed() && !projectile.hasLanded()) continue;

            int row = projectile.getRow();
            int col = projectile.getColumn();
            if (!isValidTileCoordinate(col, row, tiles)) continue;

            Tile tile = tiles[row][col];
            if (tile == null) continue;

            Plant targetPlant = tile.getTargetPlantForZombie();
            if (targetPlant != null && targetPlant.getHp() > 0) {
                // doc (Big Wave Beach): the Octopus throws an octopus that sticks to the plant
                // and disables it (like freezing) instead of damaging it
                boolean octopusShot = projectile instanceof models.gameModels.entities.projectile.ZombieProjectile ozp
                        && ozp.getThrower() != null
                        && ozp.getThrower().getType() == models.gameModels.enums.ZombieType.OCTOPUS;
                if (octopusShot) {
                    targetPlant.addEffect(new models.gameModels.effects.Octopus(
                            models.gameModels.CurrentGameData.getCurrentGameData().getElapsedTick()));
                    projectile.destroy();
                    continue;
                }
                boolean hunterIceShot = projectile instanceof models.gameModels.entities.projectile.ZombieProjectile zp
                        && zp.getThrower() != null
                        && zp.getThrower().getType() == models.gameModels.enums.ZombieType.HUNTER;
                if (hunterIceShot) {
                    // doc: Hunter throws ice at the nearest plant in its row; each hit raises
                    // the freeze level by one (3 hits = fully frozen). It deals no damage.
                    targetPlant.increaseFreezeLevel();
                    if (targetPlant.isFullyFrozen()) {
                        models.gameModels.CurrentGameData.postMessage(targetPlant.getPlantType().getPlantName() + " at ("
                                + targetPlant.getTile().getCol() + ", " + targetPlant.getTile().getRow()
                                + ") is fully frozen by a Hunter ice shot!");
                    }
                    projectile.destroy();
                    continue;
                }
                // doc (Juggler): a reflected ICY shot freezes the plant like a Hunter ice shot
                boolean reflectedIcyShot = projectile instanceof PlantProjectile icyPp
                        && (icyPp.getType() == PlantProjectileType.SNOW_PEA
                            || icyPp.getType() == PlantProjectileType.WINTER_MELON);
                if (reflectedIcyShot) {
                    targetPlant.increaseFreezeLevel();
                    projectile.destroy();
                    continue;
                }
                targetPlant.takeDamage(projectile.getDamage());
                projectile.destroy(); // حذف خودکار از لیست پرتابه‌ها
            }
        }
    }

    /** برخورد یک پرتابه با یک زامبی (برای DefenceSpin و ...) */
    public static boolean checkZombieCollisionWithProjectile(Projectile projectile, Zombie zombie) {
        if (projectile == null || zombie == null) return false;
        if (projectile.isDestroyed()) return false;
        if (projectile.getPosition() == null || zombie.getPosition() == null) return false;
        if (projectile.getRow() != zombie.getRow()) return false;
        return projectile.getPosition().x >= zombie.getPosition().x;
    }

    private boolean isBossZombie(Zombie zombie) {
        if (zombie == null) return false;
        if (zombie.getType() != null && "boss".equalsIgnoreCase(zombie.getType().getZombieName())) return true;
        return zombie.getClass().getSimpleName().toLowerCase().contains("boss");
    }

    /** \ud83c\udf1f نقطه ورود موتور بازی: منطق ماشین چمن‌زنی؛ پیام‌ها را برای چاپ در خروجی همان تیک برمی‌گرداند */
    public String updateLawnMowers() {
        StringBuilder sb = new StringBuilder();
        sb.append(checkZombieReachedEndAndTriggerLawnMover());
        sb.append(checkLawnMoverWithZombie());
        return sb.toString();
    }

    /** کشتن همه زامبی‌های غیر رئیس ردیف ماشین در لحظه فعال شدن؛ نام کشته‌شده‌ها را برمی‌گرداند */
    private String mowZombiesInRow(LawnMover mower) {
        StringBuilder sb = new StringBuilder();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();
        if (zombies == null) return "";

        for (Zombie z : new ArrayList<>(zombies)) {
            if (z == null || z.getZombieState() == ZombieState.DEAD) continue;
            if (!zombies.contains(z)) continue;
            if (z.getRow() != mower.getLine()) continue;
            if (isBossZombie(z)) continue; // زامبی رئیس با ماشین چمن‌زنی کشته نمی‌شود

            sb.append("- ").append(z.getType() != null ? z.getType().getZombieName() : z.getClass().getSimpleName()).append("\n");
            game.getCurrentGameData().increaseZombiesKilledWithLawnMover(); QuestService.onLawnMowerKill(); // کوئست «وقت چمن‌زنی»
            z.dying();
        }
        return sb.toString();
    }
}
