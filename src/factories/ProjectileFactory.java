package factories;

import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.projectile.ZombieProjectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantProjectileType;

public class ProjectileFactory {

    /**
     * تولید پرتابه خام برای سیستم لود.
     * به دلیل ثبت خودکار در CurrentGameData، نیازی به return کردن و لیست کردن مجدد نیست،
     * اما برای حفظ ساختار معماری، شیء را برمی‌گردانیم.
     */
    public static Projectile createRawProjectileForLoad(boolean isPlantProjectile, PlantProjectileType type) {

        // ساخت یک تایل موقت صرفاً برای ارضای کانستراکتورهای فعلی کلاس‌های شما
        Tile dummyTile = new Tile(0, 0);

        if (isPlantProjectile) {
            // ساخت تیر خام گیاه (مثلاً با دمیج 0، چون restoreFromDTO دمیج واقعی را ست می‌کند)
            return new PlantProjectile(dummyTile, type != null ? type : PlantProjectileType.PEA, 0);
        } else {
            // ساخت تیر خام زامبی (آرگومان thrower موقتاً null ارسال می‌شود)
            // اگر کانستراکتور شما به null حساس است، باید یک سازنده بدون آرگومان به ZombieProjectile اضافه کنید.
            return new ZombieProjectile(null, 0, false);
        }
    }
}
