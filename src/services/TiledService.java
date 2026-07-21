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
        // up right
        r = x - 1; c = y + 1;
        while (r >= 0 && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c++; }
        // down right
        r = x + 1; c = y + 1;
        while (r < grid.length && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r++; c++; }
        // up left
        r = x - 1; c = y - 1;
        while (r >= 0 && c >= 0) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c--; }
        // down left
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

        // up
        for (int i = x - 1; i >= 0; i--) if (grid[i][y] != null) result.add(grid[i][y]);
        // down
        for (int i = x + 1; i < grid.length; i++) if (grid[i][y] != null) result.add(grid[i][y]);
        // backward
        for (int j = y - 1; j >= 0; j--) if (grid[x][j] != null) result.add(grid[x][j]);
        // up right
        int r = x - 1, c = y + 1;
        while (r >= 0 && c < grid[0].length) { if (grid[r][c] != null) result.add(grid[r][c]); r--; c++; }
        // down right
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
        int centerCol = centerTile.getColumn();

        for (Tile tile : getAllTiles()) {
            int rowDiff = Math.abs(tile.getRow() - centerRow);
            int colDiff = Math.abs(tile.getColumn() - centerCol);

            if (rowDiff <= radius && colDiff <= radius) {
                result.add(tile);
            }
        }

        return result;
    }
}
