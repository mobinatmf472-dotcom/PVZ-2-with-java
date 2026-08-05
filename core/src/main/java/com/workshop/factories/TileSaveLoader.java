package com.workshop.factories;

import com.workshop.ObjectDTO.TileDTO;
import com.workshop.models.gameModels.entities.tiles.Tile;

import java.util.List;

public class TileSaveLoader {

    public Tile[][] createRestoredMap(List<TileDTO> savedTileDtos, int rows, int cols) {
        Tile[][] grid = new Tile[rows][cols];

        // ۱. ابتدا کل زمین را با تایل‌های خام پر می‌کنیم

        for (int rowIndex = 0; rowIndex < rows; rowIndex++) {
            for (int colIndex = 0; colIndex < cols; colIndex++) {
                grid[rowIndex][colIndex] = TileFactory.createRawTile(rowIndex, colIndex);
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
