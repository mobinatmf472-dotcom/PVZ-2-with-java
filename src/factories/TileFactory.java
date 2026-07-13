package factories;

import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.TileType;

public class TileFactory {

    /**
     * ایجاد یک تایل کاملاً خام و اولیه با نوع NORMAL.
     * نوع اصلی زمین بعداً توسط DTO روی این آبجکت ست می‌شود.
     */
    public static Tile createRawTile(int row, int col) {
        return new Tile(TileType.NORMAL, row, col);
    }
}
