package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class ShootBoardHomingTargets {

    private static final float BOARD_HOMING_MIN_ADVANCE_COLUMNS = 1.5f;

    private ShootBoardHomingTargets() {
    }

    static List<Zombie> getAllEnemiesOnBoard() {
        List<Zombie> enemies = new ArrayList<>();
        List<Tile> allTiles = TiledService.getInstance().getAllTiles();
        for (Tile tile : allTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }

    static boolean isEligibleBoardHomingTarget(Zombie zombie) {
        if (zombie == null || zombie.isHypnotized() || zombie.isDeadOrDying()) return false;
        return zombie.hasAdvancedAtLeast(BOARD_HOMING_MIN_ADVANCE_COLUMNS);
    }

    static List<Zombie> getEligibleBoardHomingEnemies() {
        List<Zombie> enemies = new ArrayList<>();
        for (Zombie zombie : getAllEnemiesOnBoard()) {
            if (isEligibleBoardHomingTarget(zombie)) enemies.add(zombie);
        }
        return enemies;
    }

    static boolean hasEligibleBoardHomingTarget() {
        return !getEligibleBoardHomingEnemies().isEmpty();
    }

    static Zombie findMetalArmoredZombieNearTile(Tile centerTile, int rangeInTiles) {
        if (centerTile == null) return null;
        Zombie closest = null;
        int closestDist = Integer.MAX_VALUE;
        int radius = Math.max(1, rangeInTiles);
        for (Tile tile : TiledService.getInstance().getTilesInRadius(centerTile, radius)) {
            if (tile == null) continue;
            int dist = Math.max(Math.abs(tile.getRow() - centerTile.getRow()),
                    Math.abs(tile.getColumn() - centerTile.getColumn()));
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isHypnotized() || zombie.isDeadOrDying() || zombie.isSubmerged()) continue;
                if (!zombie.hasMetallicArmor()) continue;
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = zombie;
                }
            }
        }
        return closest;
    }

    static Zombie pickLightningTarget(boolean prioritizeStrongestTarget) {
        List<Zombie> allEnemies = getEligibleBoardHomingEnemies();
        if (allEnemies.isEmpty()) return null;
        if (prioritizeStrongestTarget) {
            Zombie target = allEnemies.get(0);
            for (Zombie zombie : allEnemies) {
                if (zombie.getHp() > target.getHp()) target = zombie;
            }
            return target;
        }
        return allEnemies.get(new Random().nextInt(allEnemies.size()));
    }

    static Zombie pickHypnoTarget() {
        Zombie hypnoTarget = null;
        for (Zombie zombie : getEligibleBoardHomingEnemies()) {
            if (hypnoTarget == null || zombie.getHp() > hypnoTarget.getHp()) hypnoTarget = zombie;
        }
        return hypnoTarget;
    }
}
