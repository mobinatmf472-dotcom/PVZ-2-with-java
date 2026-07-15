package ObjectDTO;

import models.gameModels.enums.Direction;
import models.gameModels.enums.TileType;

/**
 * Data Transfer Object (DTO) برای ذخیره ساختار و وضعیت هر خانه از زمین بازی.
 * شامل لیست گیاهان و زامبی‌ها نمی‌شود (آن‌ها به صورت مجزا ذخیره و سپس روی مپ چیده می‌شوند).
 */
public class TileDTO {
    // مختصات تایل در ماتریکس بازی
    public int row;
    public int col;

    // نوع زمین و جهت‌ها
    public TileType type;
    public Direction slipDirection;
    public boolean leafy;

    // وضعیت قبر روی این تایل (چون قبر کلاس مجزاست، مقادیر مهم آن را فلت می‌کنیم)
    public boolean hasGrave;
    public int graveHp;

    // Barrel Roller barrel on this tile (tile feature like grave)
    public boolean hasBarrel;
    public int barrelHp;
    // در صورت نیاز اگر انام GraveBonus هم مهم است می‌توانید اینجا اضافه کنید
}
