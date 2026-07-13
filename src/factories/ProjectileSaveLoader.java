package factories;

import ObjectDTO.ProjectileDTO;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.projectile.ZombieProjectile;

import java.util.List;

public class ProjectileSaveLoader {

    /**
     * لود کردن تمام پرتابه‌های در حال پرواز بازی.
     */
    public void createRestoredProjectiles(List<ProjectileDTO> savedProjectileDtos) {
        if (savedProjectileDtos == null || savedProjectileDtos.isEmpty()) {
            return;
        }

        for (ProjectileDTO dto : savedProjectileDtos) {

            // ساخت پرتابه خام متناسب با نوع (گیاه یا زامبی)
            Projectile rawProjectile = ProjectileFactory.createRawProjectileForLoad(dto.isPlantProjectile, dto.plantProjectileType);

            // اگر از نوع گیاه است
            if (rawProjectile instanceof PlantProjectile plantProj) {
                plantProj.restoreFromDTO(dto);
            }
            // اگر از نوع زامبی است
            else if (rawProjectile instanceof ZombieProjectile zombieProj) {
                zombieProj.restoreFromDTO(dto);
            }

            // 🌟 نکته طلایی: چون کلاس پایه Projectile خودش را در لیست CurrentGameData اد (add) می‌کند،
            // ما نیازی نداریم این لیست را به setupScene پاس بدهیم! پرتابه‌ها خودشان در هوا لود می‌شوند.
        }
}
}
