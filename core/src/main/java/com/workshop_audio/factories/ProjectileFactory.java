package com.workshop.factories;

import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantProjectileType;

public class ProjectileFactory {
    public static Projectile createRawProjectileForLoad(boolean isPlantProjectile, PlantProjectileType type) {
        return createRawProjectileForLoad(isPlantProjectile, type, 0, 0, 0);
    }

    public static Projectile createRawProjectileForLoad(boolean isPlantProjectile, PlantProjectileType type, int row,
            float xPosition, float yPosition) {
        if (isPlantProjectile) {
            Tile dummyTile = new Tile(row, Math.max(0, (int)(xPosition / 100)));
            return new PlantProjectile(dummyTile, type != null ? type : PlantProjectileType.PEA, 0);
        }
        return new ZombieProjectile(row, new Vec2(xPosition, yPosition), 0, false);
    }
}
