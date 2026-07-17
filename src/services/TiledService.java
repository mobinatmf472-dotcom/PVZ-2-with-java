package services;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.TileType;

import java.util.ArrayList;
import java.util.List;

public class TiledService {

    private CurrentGameData gameData;
    private static TiledService instance;


    public static TiledService getInstance() {
        if (instance == null) {
            instance = new TiledService(CurrentGameData.getCurrentGameData());
        }
        // rebind on every call: each new level creates a new CurrentGameData, and a
        // stale grid would make sight checks (diagonal/star/3x3) scan the OLD game forever
        instance.gameData = CurrentGameData.getCurrentGameData();
        return instance;
    }

    private TiledService(CurrentGameData gameData) {
        this.gameData = gameData;
    }

    public List<Tile> getAllTiles() {
        List<Tile> result = new ArrayList<>();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[x].length; y++) {
                if (grid[x][y] != null) {
                    result.add(grid[x][y]);
                }
            }
        }
        return result;
    }

    public List<Tile> getRowTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && x >= 0 && x < grid.length) {
            for (int y = 0; y < grid[x].length; y++) {
                if (grid[x][y] != null) {
                    result.add(grid[x][y]);
                }
            }
        }
        return result;
    }

    public List<Tile> getTilesAheadInRow(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && x >= 0 && x < grid.length) {
            for (int col = y + 1; col < grid[x].length; col++) {
                if (grid[x][col] != null) result.add(grid[x][col]);
            }
        }
        return result;
    }

    public List<Tile> getTilesBehindInRow(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && x >= 0 && x < grid.length) {
            for (int col = y - 1; col >= 0; col--) {
                if (grid[x][col] != null) result.add(grid[x][col]);
            }
        }
        return result;
    }

    public List<Tile> getTilesIn3x3Area(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = y - 1; j <= y + 1; j++) {
                if (i >= 0 && i < grid.length && j >= 0 && j < grid[0].length) {
                    if (grid[i][j] != null) result.add(grid[i][j]);
                }
            }
        }
        return result;
    }

    public List<Tile> getAdjacentFrontAndBackTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && x >= 0 && x < grid.length) {
            if (y - 1 >= 0 && grid[x][y - 1] != null) result.add(grid[x][y - 1]);
            if (y + 1 < grid[x].length && grid[x][y + 1] != null) result.add(grid[x][y + 1]);
        }
        return result;
    }

    public List<Tile> getThreeRowsTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        if (x - 1 >= 0) addRowToList(grid, x - 1, result);
        addRowToList(grid, x, result);
        if (x + 1 < grid.length) addRowToList(grid, x + 1, result);

        return result;
    }

    private void addRowToList(Tile[][] grid, int row, List<Tile> list) {
        for (int y = 0; y < grid[row].length; y++) {
            if (grid[row][y] != null) list.add(grid[row][y]);
        }
    }

    public List<Tile> getDiagonalTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        int r, c;
        // بالا-راست
        r = x - 1; c = y + 1;
        while (r >= 0 && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c++; }
        // پایین-راست
        r = x + 1; c = y + 1;
        while (r < grid.length && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r++; c++; }
        // بالا-چپ
        r = x - 1; c = y - 1;
        while (r >= 0 && c >= 0) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c--; }
        // پایین-چپ
        r = x + 1; c = y - 1;
        while (r < grid.length && c >= 0) { if (grid[r][c] != null) result.add(grid[r][c]); r++; c--; }

        return result;
    }

    public List<Tile> getStarPatternTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int x = centerTile.getRow();
        int y = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        // بالا
        for (int i = x - 1; i >= 0; i--) if (grid[i][y] != null) result.add(grid[i][y]);
        // پایین
        for (int i = x + 1; i < grid.length; i++) if (grid[i][y] != null) result.add(grid[i][y]);
        // عقب
        for (int j = y - 1; j >= 0; j--) if (grid[x][j] != null) result.add(grid[x][j]);
        // بالا-راست
        int r = x - 1, c = y + 1;
        while (r >= 0 && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c++; }
        // پایین-راست
        r = x + 1; c = y + 1;
        while (r < grid.length && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r++; c++; }

        return result;
    }

    public List<Tile> getEmptyWaterTiles() {
        List<Tile> result = new ArrayList<>();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[x].length; y++) {
                if (grid[x][y] != null) {
                    // 🌟 معماری جدید تایل: چک نوع با enum به جای instanceof
                    // 🌟 ستون آخر (ایندکس 9) فرضی است؛ تایل آبِ قابل استفاده فقط در ستون‌های واقعی
                    if (y < Game.PLAYABLE_COLS && grid[x][y].getType() == TileType.WATER && grid[x][y].isEmpty()) {
                        result.add(grid[x][y]);
                    }
                }
            }
        }
        return result;
    }

    public List<Tile> getTilesInRadius(Tile centerTile, int radius) {
        List<Tile> result = new ArrayList<>();

        if (centerTile == null) {
            return result;
        }

        int centerRow = centerTile.getRow();
        int centerCol = centerTile.getColumn(); // اگر اسم متد ستون در کلاس شما فرق دارد (مثلا getCol) آن را تغییر دهید

        for (Tile tile : getAllTiles()) { // فرض بر این است که متد getAllTiles در این کلاس وجود دارد
            int rowDiff = Math.abs(tile.getRow() - centerRow);
            int colDiff = Math.abs(tile.getColumn() - centerCol);

            // اگر فاصله ردیف و ستون هر دو کمتر یا مساوی شعاع باشند، تایل داخل محوطه است
            if (rowDiff <= radius && colDiff <= radius) {
                result.add(tile);
            }
        }

        return result;
    }
}
