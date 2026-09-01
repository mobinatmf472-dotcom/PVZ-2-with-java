package com.workshop.services;

import java.util.ArrayList;
import java.util.List;
import com.workshop.models.Game;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieTagType;
import com.workshop.models.gameModels.enums.ZombieType;

public class CollisionService {
    private final Game game;
    private static final int TILE_WIDTH = 100;
    private final DamageAndEffectService damageAndEffectService;

    public CollisionService(Game game) {
        this.game = game;
        this.damageAndEffectService = new DamageAndEffectService(game);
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
                        damageAndEffectService.damageZombieFromPlantProjectile(zombie, plantProj);
                    }
                }
                continue;
            }

            Zombie parasolBlocker = findParasolBlockingLobbedShot(plantProj, zombies);
            if (parasolBlocker != null) {
                plantProj.markHit(parasolBlocker);
                if (!plantProj.consumePierce()) plantProj.onHit();
                continue;
            }


            Zombie hitTarget = findHitTarget(plantProj, zombies);
            if (hitTarget != null) damageAndEffectService.applyProjectileHit(plantProj, hitTarget, zombies);
        }
    }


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

            if (plantProj.isLobbed() && !plantProj.isReadyToHitGroundTarget()) continue;

            int row = plantProj.isTargetLocked() ? plantProj.getLockedTargetRow() : plantProj.getRow();
            int col = plantProj.isTargetLocked() ? plantProj.getLockedTargetCol()
                    : (int) (plantProj.getPosition().x / TILE_WIDTH);

            if (isValidTileCoordinate(col, row, tiles)) {
                Tile currentTile = tiles[row][col];

                damageAndEffectService.applyProjectileDamageToGrave(plantProj, currentTile);

                if (!plantProj.isDestroyed() && game.getCurrentGameData() != null) {
                    Tile[][] dataTiles = game.getCurrentGameData().getGamePlay();
                    if (isValidTileCoordinate(col, row, dataTiles) && dataTiles[row][col] != null
                            && dataTiles[row][col].hasBarrel()) {
                        damageAndEffectService.applyProjectileDamageToBarrel(plantProj, dataTiles, row, col);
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
                    plant.getFrozenEffect().melt(plant);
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
            if (zombie.isDeadOrDying()) continue;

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
                damageAndEffectService.handleExplorerPlantCollision(zombie);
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
                            .onLawnMowerKill();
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
                damageAndEffectService.applyProjectileToPlant(projectile, targetPlant);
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
            if (isBossZombie(zombie)) continue;
            if (zombie.getPosition() != null
                    && zombie.getPosition().x > mowerX) continue; // only zombies at/behind the mower

            mower.recordKilledZombie(zombie.getType() != null ? zombie.getType().getZombieName()
                : zombie.getClass().getSimpleName());
            game.getCurrentGameData().increaseZombiesKilledWithLawnMover(); QuestService
                    .onLawnMowerKill();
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
}
