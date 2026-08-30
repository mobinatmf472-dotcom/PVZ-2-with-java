package com.workshop.services;

import java.util.ArrayList;
import java.util.List;
import com.workshop.models.Game;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.effects.*;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieTagType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.DefenceSpin;
import com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.FlyingMovement;

public class CollisionService {
    private final Game game;
    private static final int TILE_WIDTH = 100; // a consist in game

    public CollisionService(Game game) {
        this.game = game;
    }

    public void updateCollisions() {
        checkZombiesWithPlantsCollisions();
        checkProjectilesWithZombiesCollisions();
        checkZombiesWithZombiesCollisions();
        checkProjectilesWithGrave();
        checkProjectilesWithFrozenPlantIce();
        checkProjectilesWithOctopusOnPlant();
        checkProjectilesWithPlantsCollisions();
    }

    private void checkProjectilesWithZombiesCollisions() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();
        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;
            if (plantProj.isDestroyed() || plantProj.isImpacting()) continue;
            // تیرِ برگشتیِ زامبیِ منعکس‌کننده به سمت گیاهان می‌رود؛ نباید دوباره به زامبی بخورد.
            // تیرِ عقبِ Split Pea منعکس نشده، پس همین‌جا از برخورد با زامبی رد نمی‌شود.
            if (plantProj.isReflected()) continue;
            if (plantProj.getType() == PlantProjectileType.GRAPE) {
                for (Zombie zombie : zombies) {
                    if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
                    if (zombie.isSubmerged()) continue;
                    if (isIgnoredByForwardProjectile(plantProj, zombie)) continue;
                    if (plantProj.hasAlreadyHit(zombie)) continue;
                    if (!isHitting(plantProj, zombie)) continue;
                    plantProj.markHit(zombie);
                    zombie.takeExplosionDamage(Math.max(plantProj.getDamage(), 1800));
                }
                continue;
            }
            if (plantProj.getType() == PlantProjectileType.FUME) {
                for (Zombie zombie : zombies) {
                    if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
                    if (zombie.isSubmerged()) continue; // fume is not lobbed and an underwater Snorkel is safe
                    if (isIgnoredByForwardProjectile(plantProj, zombie)) continue;
                    if (plantProj.getRow() == zombie.getRow() && isHitting(plantProj, zombie)
                        && !plantProj.hasAlreadyHit(zombie)) {
                        plantProj.markHit(zombie);
                        damageZombieFromPlantProjectile(zombie, plantProj);
                    }
                }
                continue;
            }
            // فیکسِ باگ: زامبیِ چتری (Parasol) در برابرِ پرتابه‌های منجنیقی (Lobber) مصون است؛
            // قبلاً این مصونیت با «رد شدنِ کامل» از findHitTarget پیاده شده بود، پس وقتی پرتابه‬
            // دقیقاً روی سرِ همین زامبی فرود می‌آمد، هیچ‌وقت هیچ برخوردی برایش ثبت نمی‌شد و درست
            // مثلِ باگِ «هدف مرده»، تا ابد همان‌جا معلق می‌ماند. حالا وقتی یک پرتابه‌ی فرودآمده به
            // این زامبی می‌خورد، دقیقاً مثلِ برخورد با چترش نابود می‌شود؛ ولی چون چتر جلویش را
            // می‌گیرد، هیچ آسیبی به خودِ زامبی وارد نمی‌شود (و طبقِ رفتارِ چترش، مانعِ رسیدنِ‬
            // پرتابه به زامبیِ پشتش هم می‌شود)
            Zombie parasolBlocker = findParasolBlockingLobbedShot(plantProj, zombies);
            if (parasolBlocker != null) {
                plantProj.markHit(parasolBlocker);
                if (!plantProj.consumePierce()) plantProj.onHit();
                continue;
            }

            // normal -> damage to the closest one
            Zombie hitTarget = findHitTarget(plantProj, zombies);
            if (hitTarget != null) applyProjectileHit(plantProj, hitTarget, zombies);
        }
    }

    // آیا این زامبیِ چتری (Parasol) جلوی همین شلیکِ منجنیقیِ فرودآمده را می‌گیرد؟
    private Zombie findParasolBlockingLobbedShot(PlantProjectile plantProj, List<Zombie> zombies) {
        if (!plantProj.isLobbed() || !plantProj.isReadyToHitGroundTarget()) return null;
        for (Zombie zombie : zombies) {
            if (zombie.getType() != com.workshop.models.gameModels.enums.ZombieType.PARASOL) continue;
            if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
            if (plantProj.getRow() != zombie.getRow() || plantProj.hasAlreadyHit(zombie)) continue;
            if (isHitting(plantProj, zombie)) return zombie;
        }
        return null;
    }

    private void checkProjectilesWithGrave() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay();

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;

            if (plantProj.isDestroyed() || plantProj.isImpacting()) continue;
            // فیکسِ باگ: قبلاً پرتابه‌های منجنیقی (کلم‌پرت و بقیه‌ی pult ها) کلاً از این تابع رد
            // می‌شدند و هیچ‌وقت به قبرها آسیب نمی‌زدند؛ حالا فقط تا زمانی که هنوز در هوا هستند
            // (hasLanded()==false) رد می‌شوند و پس از «فرود» دقیقاً مثلِ شلیکِ مستقیم آسیب می‌زنند
            if (plantProj.isLobbed() && !plantProj.isReadyToHitGroundTarget()) continue;

            int row = plantProj.isTargetLocked() ? plantProj.getLockedTargetRow() : plantProj.getRow();
            int col = plantProj.isTargetLocked() ? plantProj.getLockedTargetCol()
                    : (int) (plantProj.getPosition().x / TILE_WIDTH);

            if (isValidTileCoordinate(col, row, tiles)) {
                Tile currentTile = tiles[row][col];

                if (currentTile.hasGrave()) {
                    if (plantProj.getType() == PlantProjectileType.GRAPE) {
                        if (!plantProj.hasAlreadyHit(currentTile.getGrave())) {
                            plantProj.markHit(currentTile.getGrave());
                            String released = currentTile.destroyGraveAndReleaseBonus();
                            com.workshop.models.gameModels.CurrentGameData.postMessage(
                                    "The grave at (" + currentTile.getCol() + ", " + currentTile.getRow()
                                            + ") was destroyed!" + released);
                        }
                    } else {
                        currentTile.getGrave().decreaseHP(plantProj.getDamage());
                        // Tebgh darkhast-e karbar: Bowling Bulb ba barkhord be ghabr ham nabud
                        // nemishavad, faghat monharef mishavad va be masirash edame midahad
                        // (har se noe-e piaz-e Bowling Bulb -- Cyan/Blue/Orange -- hamin raftar ro daran)
                        if (plantProj.getType() == PlantProjectileType.BULB
                                || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                                || plantProj.getType() == PlantProjectileType.BULB_BLUE
                                || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
                            plantProj.deflectDiagonallyOnce();
                        } else {
                            plantProj.onHit();
                        }
                        // قبلاً قبر با جونِ صفر فقط از رندر حذف می‌شد ولی روی تایل می‌ماند (تایل برای
                        // همیشه غیرقابل‌کاشت!) و پاداشش هم آزاد نمی‌شد، چون Tile.update هرگز صدا زده
                        // نمی‌شود؛ حالا نابودی قبر همین‌جا کامل انجام می‌شود — مثل بشکه در ادامه
                        if (currentTile.getGrave().getHp() <= 0) {
                            String released = currentTile.destroyGraveAndReleaseBonus();
                            com.workshop.models.gameModels.CurrentGameData.postMessage(
                                    "The grave at (" + currentTile.getCol() + ", " + currentTile.getRow()
                                            + ") was destroyed!" + released);
                        }
                    }
                }

                if (!plantProj.isDestroyed() && game.getCurrentGameData() != null) {
                    Tile[][] dataTiles = game.getCurrentGameData().getGamePlay();
                    if (isValidTileCoordinate(col, row, dataTiles) && dataTiles[row][col] != null
                            && dataTiles[row][col].hasBarrel()) {
                        com.workshop.models.gameModels.entities.Barrel barrel = dataTiles[row][col].getBarrel();
                        if (plantProj.getType() == PlantProjectileType.GRAPE) {
                            if (!plantProj.hasAlreadyHit(barrel)) {
                                plantProj.markHit(barrel);
                                barrel.decreaseHP(plantProj.getDamage());
                                bounceGrape(plantProj);
                                if (barrel.getHp() <= 0) {
                                    dataTiles[row][col].setBarrel(null);
                                    com.workshop.models.gameModels.entities.zombies.zombieAbilities.BarrelRoll.releaseImps(row, col);
                                }
                            }
                        } else {
                            barrel.decreaseHP(plantProj.getDamage());
                            // Mesle ghabr, Bowling Bulb ba barkhord be barrel ham nabud nemishavad
                            // (har se noe-e piaz-e Bowling Bulb -- Cyan/Blue/Orange -- hamin raftar ro daran)
                            if (plantProj.getType() == PlantProjectileType.BULB
                                    || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                                    || plantProj.getType() == PlantProjectileType.BULB_BLUE
                                    || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
                                plantProj.deflectDiagonallyOnce();
                            } else {
                                plantProj.onHit();
                            }
                            if (barrel.getHp() <= 0) {
                                dataTiles[row][col].setBarrel(null);
                                // when the barrel breaks, two imps come out of it in this row
                                com.workshop.models.gameModels.entities.zombies.zombieAbilities.BarrelRoll.releaseImps(row, col);
                            }
                        }
                    }
                }
            }
        }
    }

    private void checkProjectilesWithOctopusOnPlant() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay();
        if (projectiles == null || tiles == null) return;

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;
            if (plantProj.isDestroyed() || plantProj.isImpacting()) continue;
            if (plantProj.isLobbed() && !plantProj.hasLanded()) continue;

            int row = plantProj.isTargetLocked() ? plantProj.getLockedTargetRow() : plantProj.getRow();
            int col = plantProj.isTargetLocked() ? plantProj.getLockedTargetCol()
                    : (int) (plantProj.getPosition().x / TILE_WIDTH);
            if (!isValidTileCoordinate(col, row, tiles)) continue;

            Tile tile = tiles[row][col];
            if (tile == null) continue;
            for (Plant plant : new ArrayList<>(tile.getPlants())) {
                if (plant == null || !plant.isOctopused()) continue;
                plant.damageOctopus(plantProj.getDamage());
                plantProj.onHit();
                break;
            }
        }
    }

    private void checkProjectilesWithFrozenPlantIce() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay();

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (!(projectile instanceof PlantProjectile)) continue;
            PlantProjectile plantProj = (PlantProjectile) projectile;
            if (plantProj.isDestroyed() || plantProj.isImpacting() || plantProj.isLobbed()) continue;

            int row = plantProj.getRow();
            int col = (int) (plantProj.getPosition().x / TILE_WIDTH);
            if (!isValidTileCoordinate(col, row, tiles)) continue;

            Tile tile = tiles[row][col];
            for (Plant plant : new ArrayList<>(tile.getPlants())) {
                if (!plant.isFullyFrozen()) continue;

                if (plantProj.getType() == PlantProjectileType.FIRE_PEA) {
                    plant.getFrozenEffect().melt(plant); // fire pea melt the ice immediately
                } else {
                    plant.getFrozenEffect().damageIce(plant, plantProj.getDamage());
                }
                plantProj.onHit();
                break;
            }
        }
    }

    private boolean isHitting(Projectile projectile, Zombie zombie) {
        if (projectile.getPosition() == null || zombie.getPosition() == null) return false;
        if (isIgnoredByForwardProjectile(projectile, zombie)) return false;
        float hitX = zombie.getCollisionX();
        // تیرِ روبه‌جلو وقتی از چپ به زامبی/دستگاه رسیده؛ تیرِ روبه‌عقب وقتی از راست رسیده
        if (projectile.getSpeed() != null && projectile.getSpeed().x < 0) {
            return projectile.getPosition().x <= hitX;
        }
        return projectile.getPosition().x >= hitX;
    }

    private boolean isIgnoredByForwardProjectile(Projectile projectile, Zombie zombie) {
        if (zombie == null || !zombie.isIgnoredByForwardProjectiles()) return false;
        if (projectile == null || projectile.getSpeed() == null) return true;
        return projectile.getSpeed().x >= 0;
    }

    private void checkZombiesWithPlantsCollisions() {
        Tile[][] tiles = game.getCurrentGameData().getGamePlay();
        List<Zombie> allZombies = game.getCurrentGameData().getZombies();

        for (Zombie zombie : allZombies) {
            if (zombie.isHypnotized()) continue;
            if (zombie.isDeadOrDying()) continue; // a dying zombie must not start attacking again

            if (zombie.isFlyingNow()) continue;

            if (zombie.isPushingObject()) {
                List<Plant> plants = game.getCurrentGameData().getPlants();
                if (plants != null) {
                    for (Plant plant : new ArrayList<>(plants)) {
                        if (plant == null || plant.getHp() <= 0) continue;
                        if (plant.isCatCursed()) continue;
                        if (zombie.shouldPassThroughPlant(plant)) continue;
                        if (zombie.pushFrontReached(plant)) plant.die();
                    }
                }
                continue;
            }

            if (zombie.getType() == ZombieType.EXPLORER) {
                handleExplorerPlantCollision(zombie);
                continue;
            }

            int collideCol = zombie.getColumn();
            if (isValidTileCoordinate(collideCol, zombie.getRow(), tiles)) {
                Tile tile = tiles[zombie.getRow()][collideCol];

                Plant targetPlant = tile.getTargetPlantForZombie();
                if (targetPlant != null && targetPlant.getHp() > 0) {
                    if (targetPlant.isCatCursed()) continue;
                    if (zombie.shouldPassThroughPlant(targetPlant)) continue;
                    if (zombie.getType() == com.workshop.models.gameModels.enums.ZombieType.WIZARD) {
                        targetPlant.getEffects().add(new com.workshop.models.gameModels.effects.CatCurse(zombie));
                        continue;
                    }
                    if (tryAllstarFirstKick(zombie, targetPlant)) continue;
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
            if (normalZombie.isDeadOrDying()) continue;
            for (Zombie hypnotizedZombie : hypnotizedZombies) {
                if (hypnotizedZombie.isDeadOrDying()) continue;
                if (normalZombie.isPushingObject()) {
                    if (normalZombie.getRow() == hypnotizedZombie.getRow()
                            && hypnotizedZombie.getPosition() != null
                            && normalZombie.getPushFrontX() <= hypnotizedZombie.getPosition().x + 50f
                            && normalZombie.getPosition().x >= hypnotizedZombie.getPosition().x) {
                        hypnotizedZombie.takeDamage(hypnotizedZombie.getHp());
                    }
                    continue;
                }
                if (normalZombie.getRow() == hypnotizedZombie.getRow() &&
                    hypnotizedZombie.getColumn() == normalZombie.getColumn()) {

                    if (tryAllstarFirstKick(normalZombie, hypnotizedZombie)) continue;
                    normalZombie.prepareForAttacking(hypnotizedZombie);
                    hypnotizedZombie.prepareForAttacking(normalZombie);
                }
            }
        }
    }

    private static final float ALLSTAR_KICK_SECONDS = 1.2f;

    private boolean tryAllstarFirstKick(Zombie zombie, CombatLivings target) {
        if (zombie == null || target == null) return false;
        if (zombie.getType() != com.workshop.models.gameModels.enums.ZombieType.ALLSTAR) return false;
        if (zombie.isHasEatenPlant()) return false;
        if (zombie.hasPendingAllstarKick()) return true;
        zombie.beginAllstarKick(target, ALLSTAR_KICK_SECONDS);
        return true;
    }

    private boolean isValidTileCoordinate(int column, int row, Tile[][] tiles) {
        return row >= 0 && row < tiles.length && column >= 0 && column < tiles[0].length;
    }

    private void checkZombieReachedEndAndTriggerLawnMover() {
        List<Zombie> zombies = game.getCurrentGameData().getZombies();
        List<LawnMover> mowers = game.getCurrentGameData().getLawnMovers();

        if (zombies == null) return;

        for (Zombie zombie : new ArrayList<>(zombies)) {
            if (zombie == null) continue;
            if (zombie.isHypnotized()) continue;
            if (zombie.isDeadOrDying()) continue;
            if (!zombies.contains(zombie)) continue;

            if (!hasZombieReachedEnd(zombie)) continue;

            int row = zombie.getRow();
            LawnMover mower = findLawnMoverByRow(row, mowers);

            if (mower == null || mower.isDestroyed()) {
                game.setGameOver(true);
                return;
            }

            if (!mower.isActive()) {
                mower.setActive(true);
                mowZombiesInRow(mower);
            }
        }
    }

    private boolean hasZombieReachedEnd(Zombie zombie) {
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

    private void checkLawnMoverWithZombie() {
        List<LawnMover> mowers = game.getCurrentGameData().getLawnMovers();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();

        if (mowers == null || zombies == null) return;

        for (LawnMover mower : new ArrayList<>(mowers)) {
            if (mower == null || !mower.isActive() || mower.isDestroyed()) continue;

            double mowerX = mower.getPosition() != null ? mower.getPosition().x : Double.NEGATIVE_INFINITY;
            int mowerRow = mower.getLine();

            for (Zombie zombie : new ArrayList<>(zombies)) {
                if (zombie == null) continue;
                if (zombie.isDeadOrDying()) continue;
                if (!zombies.contains(zombie)) continue;
                if (zombie.getRow() != mowerRow || isBossZombie(zombie)) continue;

                boolean isHit = zombie.getPosition() == null || zombie.getPosition().x <= mowerX;
                if (isHit) {
                    mower.recordKilledZombie(zombie.getType() != null ? zombie.getType().getZombieName()
                        : zombie.getClass().getSimpleName());
                    game.getCurrentGameData().increaseZombiesKilledWithLawnMover(); QuestService
                            .onLawnMowerKill(); // کوئست «وقت چمن‌زنی»
                    zombie.dying();
                }
            }
        }
    }

    private void checkProjectilesWithPlantsCollisions() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        Tile[][] tiles = game.getCurrentGameData().getGamePlay(); // plants/graves live on the CurrentGameData grid
        if (projectiles == null || tiles == null) return;

        for (Projectile projectile : new ArrayList<>(projectiles)) {
            if (projectile == null || projectile.isDestroyed() || projectile.isImpacting()) continue;

            // فیکسِ باگ: پرتابه‌هایی که از خودِ یک گیاه به چند جهت هم‌زمان شلیک می‌شوند (مثلاً شلی��ِ
            // عقبِ Split Pea یا شلیک‌های عمودی/مورب Starfruit و Rotobaga) دقیقاً از همان تایلِ گیاهِ
            // شلیک‌کننده شروع می‌شوند؛ قبلاً همین پرتابه‌ها بلافاصله توسطِ همین متد به‌عنوانِ برخورد
            // با «یک گیاه» (خودِ گیاهِ شلیک‌کننده) شناسایی و به آن آسیب می‌زدند. این پرتابه‌ها هرگز
            // نباید بتوانند گیاهی را آسیب بزنند (هدفِ آن‌ها فقط زامبی‌هاست)، پس اصلاً وارد این بررسی نمی‌شوند
            boolean isReflectedPlantShot = projectile instanceof PlantProjectile
                    && ((PlantProjectile) projectile).isReflected();
            boolean isOriginalMultiDirectionalPlantShot = projectile instanceof PlantProjectile
                    && !isReflectedPlantShot
                    && (((PlantProjectile) projectile).getType() == PlantProjectileType.SPLIT_PEA
                        || ((PlantProjectile) projectile).getType() == PlantProjectileType.STAR
                        || ((PlantProjectile) projectile).getType() == PlantProjectileType.DIAGONAL_PEA);
            boolean movesTowardPlants = !isOriginalMultiDirectionalPlantShot
                    && (projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile
                    || isReflectedPlantShot
                    || (projectile.getSpeed() != null && projectile.getSpeed().x < 0 && projectile.getSpeed().y == 0));
            if (!movesTowardPlants) continue;

            // after being show it deal damage
            if (projectile.isLobbed() && !projectile.hasLanded()) continue;

            int row = projectile.getRow();
            int col = projectile.getColumn();
            if (projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile zp
                    && zp.getTargetX() >= 0f) {
                col = (int) (zp.getTargetX() / TILE_WIDTH);
            }
            if (!isValidTileCoordinate(col, row, tiles)) continue;

            Tile tile = tiles[row][col];
            if (tile == null) continue;

            Plant targetPlant = findProjectilePlantTarget(tile, projectile);
            if (targetPlant != null && targetPlant.getHp() > 0)
                applyProjectileToPlant(projectile, targetPlant);
        }
    }

    private Plant findProjectilePlantTarget(Tile tile, Projectile projectile) {
        if (tile == null) return null;
        boolean hunterIceShot = projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile zp
                && zp.getThrower() != null
                && zp.getThrower().getType() == com.workshop.models.gameModels.enums.ZombieType.HUNTER;
        if (!hunterIceShot) return tile.getTargetPlantForZombie();

        ArrayList<Plant> plants = tile.getPlants();
        if (plants == null || plants.isEmpty()) return null;
        for (int index = plants.size() - 1; index >= 0; index--) {
            Plant plant = plants.get(index);
            if (plant == null || plant.getHp() <= 0 || plant.isFullyFrozen()) continue;
            if (plant.hasTag(com.workshop.models.gameModels.enums.PlantTag.CAN_PLANT_ON_OTHERS)) {
                return plant;
            }
        }
        for (int index = plants.size() - 1; index >= 0; index--) {
            Plant plant = plants.get(index);
            if (plant != null && plant.getHp() > 0 && !plant.isFullyFrozen()) return plant;
        }
        return null;
    }

    public static boolean checkZombieCollisionWithProjectile(Projectile projectile, Zombie zombie) {
        if (projectile == null || zombie == null) return false;
        if (projectile.isDestroyed() || projectile.isImpacting()) return false;
        if (projectile.getPosition() == null || zombie.getPosition() == null) return false;
        if (projectile.getRow() != zombie.getRow()) return false;
        return projectile.getPosition().x >= zombie.getPosition().x;
    }

    private boolean isBossZombie(Zombie zombie) {
        if (zombie == null) return false;
        if (zombie.getType() != null && "boss".equalsIgnoreCase(zombie.getType().getZombieName())) return true;
        return zombie.getClass().getSimpleName().toLowerCase().contains("boss");
    }

    public void updateLawnMowers() {
        checkZombieReachedEndAndTriggerLawnMover();
        checkLawnMoverWithZombie();
    }

    private void mowZombiesInRow(LawnMover mower) {
        List<Zombie> zombies = game.getCurrentGameData().getZombies();
        if (zombies == null) return;

        double mowerX = mower.getPosition() != null ? mower.getPosition().x : Double.NEGATIVE_INFINITY;
        for (Zombie zombie : new ArrayList<>(zombies)) {
            if (zombie == null || zombie.isDeadOrDying()) continue;
            if (!zombies.contains(zombie)) continue;
            if (zombie.getRow() != mower.getLine()) continue;
            if (isBossZombie(zombie)) continue; // boss skip the lawn mover
            if (zombie.getPosition() != null
                    && zombie.getPosition().x > mowerX) continue; // only zombies at/behind the mower

            mower.recordKilledZombie(zombie.getType() != null ? zombie.getType().getZombieName()
                : zombie.getClass().getSimpleName());
            game.getCurrentGameData().increaseZombiesKilledWithLawnMover(); QuestService
                    .onLawnMowerKill(); // کوئست «وقت چمن‌زنی»
            zombie.dying();
        }
    }

    private Zombie findHitTarget(PlantProjectile plantProj, List<Zombie> zombies) {
        Zombie hitTarget = null;
        for (Zombie zombie : zombies) {
            if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
            if (isIgnoredByForwardProjectile(plantProj, zombie)) continue;
            if (zombie.isSubmerged() && !plantProj.isLobbed()) continue;
            if (zombie.getType() == com.workshop.models.gameModels.enums.ZombieType.PARASOL && plantProj.isLobbed()) continue;
            if (zombie.hasTag(ZombieTagType.FIRE_IMMUNE)
                    && (plantProj.getType() == PlantProjectileType.FIRE_PEA
                        || plantProj.getType() == PlantProjectileType.PEPPER)) continue;
            int collideRow = plantProj.isTargetLocked() ? plantProj.getLockedTargetRow() : plantProj.getRow();
            if (collideRow != zombie.getRow() || plantProj.hasAlreadyHit(zombie)) continue;
            boolean canHit = plantProj.isLobbed()
                    ? plantProj.isReadyToHitGroundTarget() && isHitting(plantProj, zombie)
                    : isHitting(plantProj, zombie);
            boolean movingLeft = plantProj.getSpeed() != null && plantProj.getSpeed().x < 0;
            float zombieHitX = projectileHitX(zombie);
            if (canHit && (hitTarget == null || (movingLeft
                    ? zombieHitX > projectileHitX(hitTarget)
                    : zombieHitX < projectileHitX(hitTarget))))
                hitTarget = zombie;
        }
        return hitTarget;
    }

    private float projectileHitX(Zombie zombie) {
        if (zombie == null || zombie.getPosition() == null) return 0f;
        return zombie.getPosition().x;
    }

    private void damageZombieFromPlantProjectile(Zombie zombie, PlantProjectile plantProj) {
        if (zombie == null || plantProj == null) return;
        int damage = plantProj.getDamage();
        if (plantProj.getType() != null && plantProj.getType().isStraightShooter()) {
            zombie.takeDamageHittingBarrel(damage);
        } else {
            zombie.takeDamage(damage);
        }
    }

    private void applyProjectileHit(PlantProjectile plantProj, Zombie hitTarget, List<Zombie> zombies) {
        if (tryJugglerReflect(plantProj, hitTarget)) return;
        applyExplorerTorchFromProjectile(plantProj, hitTarget);
        applyProspectorIceFromProjectile(plantProj, hitTarget);
        plantProj.markHit(hitTarget);
        // Tebgh darkhast-e karbar: Bowling Bulb be jaye nabud shodan, faghat damage mizanad va
        // yek bar ba zaviye-ye 45 daraje monharef mishavad va be masirash edame midahad
        // (har se noe-e piaz-e Bowling Bulb -- Cyan/Blue/Orange -- hamin raftar ro daran)
        if (plantProj.getType() == PlantProjectileType.BULB
                || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                || plantProj.getType() == PlantProjectileType.BULB_BLUE
                || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
            plantProj.deflectDiagonallyOnce();
        } else if (!plantProj.consumePierce()) {
            plantProj.onHit();
        }
        if (plantProj.getType() == PlantProjectileType.POISON_PEA) {
            damageZombieFromPlantProjectile(hitTarget, plantProj);
            hitTarget.addEffect(new Poisoned(game.getElapsedTime(), plantProj.getDamage()));
        } else if (plantProj.getType() == PlantProjectileType.BUTTER) {
            hitTarget.addEffect(new Butter(game.getElapsedTime()));
            damageZombieFromPlantProjectile(hitTarget, plantProj);
        } else {
            damageZombieFromPlantProjectile(hitTarget, plantProj);
        }
        applySnowEffect(plantProj, hitTarget);
        applyFireEffect(plantProj, hitTarget);
        applySplashDamage(plantProj, hitTarget, zombies);
    }

    private boolean tryJugglerReflect(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.JUGGLER) return false;
        if (!DefenceSpin.canReflect(plantProj)) return false;
        hitTarget.beginJugglerSpin();
        DefenceSpin.reflectProjectile(plantProj);
        return true;
    }

    private void applyExplorerTorchFromProjectile(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.EXPLORER) return;
        if (isIcyProjectile(plantProj)) hitTarget.extinguishTorch();
        if (isFireProjectile(plantProj)) hitTarget.lightTorch();
    }

    private void applyProspectorIceFromProjectile(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.PROSPECTOR) return;
        if (isIcyProjectile(plantProj)) hitTarget.extinguishDynamite();
    }

    private boolean isIcyProjectile(PlantProjectile plantProj) {
        return plantProj != null && (plantProj.getType() == PlantProjectileType.SNOW_PEA
                || plantProj.getType() == PlantProjectileType.WINTER_MELON);
    }

    private boolean isFireProjectile(PlantProjectile plantProj) {
        return plantProj != null && (plantProj.getType() == PlantProjectileType.FIRE_PEA
                || plantProj.getType() == PlantProjectileType.PEPPER);
    }

    private boolean isIcePlant(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return false;
        PlantType type = plant.getPlantType();
        return type == PlantType.ICEBERG_LETTUCE || type == PlantType.ICE_SHROOM
                || type == PlantType.SNOW_PEA || type == PlantType.WINTER_MELON;
    }

    private boolean isFirePlant(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return false;
        PlantType type = plant.getPlantType();
        return type == PlantType.JALAPENO || type == PlantType.FIRE_PEASHOOTER
                || type == PlantType.TORCHWOOD || type == PlantType.PEPPER_PULT;
    }

    private void handleExplorerPlantCollision(Zombie zombie) {
        if (zombie.getPosition() == null) return;
        List<Plant> plants = game.getCurrentGameData().getPlants();
        if (plants == null) return;
        Plant closest = null;
        float bestDist = Zombie.EXPLORER_BURN_RANGE;
        for (Plant plant : plants) {
            if (plant == null || plant.getHp() <= 0 || plant.getPosition() == null) continue;
            if (plant.getRow() != zombie.getRow() || plant.isCatCursed()) continue;
            if (plant.getPosition().x >= zombie.getPosition().x) continue;
            float dist = zombie.getPosition().x - plant.getPosition().x;
            if (dist < bestDist) {
                bestDist = dist;
                closest = plant;
            }
        }
        if (closest == null) return;
        if (isIcePlant(closest)) zombie.extinguishTorch();
        if (isFirePlant(closest)) zombie.lightTorch();
        if (zombie.isTorchLit()) closest.die();
        else zombie.prepareForAttacking(closest);
    }
    private void applySnowEffect(PlantProjectile plantProj, Zombie hitTarget) {
        if (isIcyProjectile(plantProj)) hitTarget.extinguishDynamite();
        if ((plantProj.getType() == PlantProjectileType.SNOW_PEA
                || plantProj.getType() == PlantProjectileType.WINTER_MELON)
                && game.getStrategyType() != GameStrategyType.FROZEN_LAND) {
             float duration = plantProj.getEffectDurationSeconds() > 0
                    ? plantProj.getEffectDurationSeconds() : Chilled.DEFAULT_DURATION_SECONDS;
            hitTarget.addEffect(new Chilled(game.getElapsedTime(), duration));
        }
    }
    private void applyFireEffect(PlantProjectile plantProj, Zombie hitTarget) {
        if (plantProj.getType() == PlantProjectileType.FIRE_PEA
                || plantProj.getType() == PlantProjectileType.PEPPER) {
            for (Effect effect : new ArrayList<>(hitTarget.getEffects())) {
                if (effect instanceof Chilled) ((Chilled) effect).expireNow();
                if (effect instanceof ZombieFrozen) ((ZombieFrozen) effect).expireNow();
            }
        }
    }
    private void applySplashDamage(PlantProjectile plantProj, Zombie hitTarget, List<Zombie> zombies) {
        if (plantProj.getSplashDamage() <= 0) return;
        for (Zombie other : zombies) {
            if (other == hitTarget || other.isHypnotized()
                    || other.isDeadOrDying()) continue;
            if (other.getRow() == hitTarget.getRow() && other.getColumn() == hitTarget.getColumn())
                other.takeDamage(plantProj.getSplashDamage());
        }
    }

    private boolean applyProjectileToPlant(Projectile projectile, Plant targetPlant) {
        boolean octopusShot = projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile ozp
                && ozp.getThrower() != null
                && ozp.getThrower().getType() == com.workshop.models.gameModels.enums.ZombieType.OCTOPUS;
        if (octopusShot) {
            com.workshop.models.gameModels.entities.projectile.ZombieProjectile octopusProj =
                    (com.workshop.models.gameModels.entities.projectile.ZombieProjectile) projectile;
            if (!targetPlant.isOctopused()) {
                octopusProj.setPendingOctopusPlant(targetPlant);
            }
            projectile.onHit();
            return true;
        }
        boolean hunterIceShot = projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile zp
                && zp.getThrower() != null
                && zp.getThrower().getType() == com.workshop.models.gameModels.enums.ZombieType.HUNTER;
        if (hunterIceShot) {
            if (targetPlant.isFullyFrozen()) return false;
            targetPlant.increaseFreezeLevel();
            if (targetPlant.isFullyFrozen())
                com.workshop.models.gameModels.CurrentGameData.postMessage(targetPlant.getPlantType().getPlantName()
                        + " at (" + targetPlant.getTile().getCol() + ", "
                        + targetPlant.getTile().getRow() + ") is fully frozen by a Hunter ice shot!");
            projectile.onHit(); return true;
        }
        boolean reflectedIcyShot = projectile instanceof PlantProjectile icyPp
                && (icyPp.getType() == PlantProjectileType.SNOW_PEA
                    || icyPp.getType() == PlantProjectileType.WINTER_MELON);
        if (reflectedIcyShot) {
            targetPlant.increaseFreezeLevel();
            projectile.onHit(); return true;
        }
        targetPlant.takeDamage(projectile.getDamage());
        projectile.onHit();
        return true;
    }

    private void bounceGrape(PlantProjectile grape) {
        if (grape == null || grape.getSpeed() == null) return;
        com.badlogic.gdx.math.Vector2 speed = grape.getSpeed();
        if (Math.abs(speed.x) >= Math.abs(speed.y)) speed.x = -speed.x;
        else speed.y = -speed.y;
        if (grape.getPosition() != null) {
            grape.getPosition().x += Math.signum(speed.x) * 8f;
            grape.getPosition().y += Math.signum(speed.y) * 8f;
        }
    }
}
