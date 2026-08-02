package factories;

import ObjectDTO.ProjectileDTO;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.projectile.ZombieProjectile;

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
