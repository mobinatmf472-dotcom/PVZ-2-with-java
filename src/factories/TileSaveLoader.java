package factories;

import ObjectDTO.TileDTO;
import models.gameModels.entities.tiles.Tile;

import java.util.List;

public class TileSaveLoader {

    public Tile[][] createRestoredMap(List<TileDTO> savedTileDtos, int rows, int cols) {
        Tile[][] grid = new Tile[rows][cols];

        // ۱. ابتدا کل زمین را با تایل‌های خام و ایمن پر می‌کنیم
        // تا اگر دیتای سیو ناقص بود، بازی NullPointerException ندهد.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = TileFactory.createRawTile(r, c);
            }
        }

        // ۲. اگر فایل سیو معتبر بود، وضعیت دقیق هر تایل را اورراید (Overwrite) می‌کنیم.
        if (savedTileDtos != null) {
            for (TileDTO dto : savedTileDtos) {
                // چک کردن امنیت محدوده‌های آرایه
                if (dto.row >= 0 && dto.row < rows && dto.col >= 0 && dto.col < cols) {
                    Tile targetTile = grid[dto.row][dto.col];
                    targetTile.restoreFromDTO(dto);
                }
            }
        }

        return grid;
    }
}
