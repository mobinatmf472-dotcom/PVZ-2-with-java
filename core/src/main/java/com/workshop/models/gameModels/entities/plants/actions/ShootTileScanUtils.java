package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.List;

final class ShootTileScanUtils {

    private ShootTileScanUtils() {
    }

    static boolean hasEnemyInTiles(List<Tile> tiles, boolean includeComingFromBehind) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
                if (!includeComingFromBehind && zombie.isIgnoredByForwardProjectiles()) continue;
                return true;
            }
        }
        return false;
    }

    static boolean hasGraveInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile != null && tile.hasGrave()) return true;
        }
        return false;
    }

    static boolean hasBarrelInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile != null && tile.hasBarrel()) return true;
        }
        return false;
    }

    static boolean hasOctopusedPlantInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Plant plantOnTile : tile.getPlants()) {
                if (plantOnTile != null && plantOnTile.isOctopused()) return true;
            }
        }
        return false;
    }

    static boolean hasShootTargetInTiles(List<Tile> tiles) {
        return hasShootTargetInTiles(tiles, false);
    }

    static boolean hasShootTargetInTiles(List<Tile> tiles, boolean includeComingFromBehind) {
        return hasEnemyInTiles(tiles, includeComingFromBehind) || hasOctopusedPlantInTiles(tiles)
                || hasGraveInTiles(tiles) || hasBarrelInTiles(tiles);
    }
}
