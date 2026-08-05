package com.workshop.factories;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;

import java.util.List;

public class ProjectileSaveLoader {
    public void createRestoredProjectiles(List<ProjectileDTO> savedProjectileDtos, CurrentGameData data) {
        if (savedProjectileDtos == null || savedProjectileDtos.isEmpty() || data == null) return;
        for (ProjectileDTO dto : savedProjectileDtos) {
            Projectile rawProjectile = ProjectileFactory.createRawProjectileForLoad(dto.isPlantProjectile,
                    dto.plantProjectileType, dto.row, dto.x, dto.y);
            if (rawProjectile instanceof PlantProjectile plantProj) plantProj.restoreFromDTO(dto);
            else if (rawProjectile instanceof ZombieProjectile zombieProj) zombieProj.restoreFromDTO(dto);
            data.registerEntity(rawProjectile);
        }
    }
}
