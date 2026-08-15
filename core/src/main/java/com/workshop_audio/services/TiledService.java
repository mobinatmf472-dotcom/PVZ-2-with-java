package com.workshop.services;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;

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

        for (int xPosition = 0; xPosition < grid.length; xPosition++) {
            for (int yPosition = 0; yPosition < grid[xPosition].length; yPosition++) {
                if (grid[xPosition][yPosition] != null) {
                    result.add(grid[xPosition][yPosition]);
                }
            }
        }
        return result;
    }

    public List<Tile> getRowTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && xPosition >= 0 && xPosition < grid.length) {
            for (int yPosition = 0; yPosition < grid[xPosition].length; yPosition++) {
                if (grid[xPosition][yPosition] != null) {
                    result.add(grid[xPosition][yPosition]);
                }
            }
        }
        return result;
    }

    public List<Tile> getTilesAheadInRow(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && xPosition >= 0 && xPosition < grid.length) {
            for (int col = yPosition + 1; col < grid[xPosition].length; col++) {
                if (grid[xPosition][col] != null) result.add(grid[xPosition][col]);
            }
        }
        return result;
    }

    public List<Tile> getTilesBehindInRow(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && xPosition >= 0 && xPosition < grid.length) {
            for (int col = yPosition - 1; col >= 0; col--) {
                if (grid[xPosition][col] != null) result.add(grid[xPosition][col]);
            }
        }
        return result;
    }

    public List<Tile> getTilesIn3x3Area(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        for (int index = xPosition - 1; index <= xPosition + 1; index++) {
            for (int innerIndex = yPosition - 1; innerIndex <= yPosition + 1; innerIndex++) {
                if (index >= 0 && index < grid.length && innerIndex >= 0 && innerIndex < grid[0].length) {
                    if (grid[index][innerIndex] != null) result.add(grid[index][innerIndex]);
                }
            }
        }
        return result;
    }

    public List<Tile> getAdjacentFrontAndBackTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid != null && xPosition >= 0 && xPosition < grid.length) {
            if (yPosition - 1 >= 0 && grid[xPosition][yPosition - 1] != null) result
                    .add(grid[xPosition][yPosition - 1]);
            if (yPosition + 1 < grid[xPosition].length && grid[xPosition][yPosition + 1] != null) result
                    .add(grid[xPosition][yPosition + 1]);
        }
        return result;
    }

    public List<Tile> getThreeRowsTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        if (xPosition - 1 >= 0) addRowToList(grid, xPosition - 1, result);
        addRowToList(grid, xPosition, result);
        if (xPosition + 1 < grid.length) addRowToList(grid, xPosition + 1, result);

        return result;
    }

    private void addRowToList(Tile[][] grid, int row, List<Tile> list) {
        for (int yPosition = 0; yPosition < grid[row].length; yPosition++) {
            if (grid[row][yPosition] != null) list.add(grid[row][yPosition]);
        }
    }

    public List<Tile> getDiagonalTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        int rowIndex, colIndex;
        // up right
        rowIndex = xPosition - 1; colIndex = yPosition + 1;
        while (rowIndex >= 0 && colIndex < grid[0].length) { if (grid[rowIndex][colIndex] != null) result
                .add(grid[rowIndex][colIndex]); rowIndex--; colIndex++; }
        // down right
        rowIndex = xPosition + 1; colIndex = yPosition + 1;
        while (rowIndex < grid.length && colIndex < grid[0].length) { if (grid[rowIndex][colIndex] != null) result
                .add(grid[rowIndex][colIndex]); rowIndex++; colIndex++; }
        // up left
        rowIndex = xPosition - 1; colIndex = yPosition - 1;
        while (rowIndex >= 0 && colIndex >= 0) { if (grid[rowIndex][colIndex] != null) result
                .add(grid[rowIndex][colIndex]); rowIndex--; colIndex--; }
        // down left
        rowIndex = xPosition + 1; colIndex = yPosition - 1;
        while (rowIndex < grid.length && colIndex >= 0) { if (grid[rowIndex][colIndex] != null) result
                .add(grid[rowIndex][colIndex]); rowIndex++; colIndex--; }

        return result;
    }

    public List<Tile> getStarPatternTiles(Tile centerTile) {
        List<Tile> result = new ArrayList<>();
        if (centerTile == null) return result;

        int xPosition = centerTile.getRow();
        int yPosition = centerTile.getCol();
        Tile[][] grid = gameData.getGamePlay();

        if (grid == null) return result;

        // up
        for (int index = xPosition - 1; index >= 0; index--) if (grid[index][yPosition] != null) result
                .add(grid[index][yPosition]);
        // down
        for (int index2 = xPosition + 1; index2 < grid.length; index2++) if (grid[index2][yPosition] != null) result
                .add(grid[index2][yPosition]);
        // backward
        for (int innerIndex = yPosition - 1; innerIndex >= 0; innerIndex--) if (grid[xPosition][innerIndex] != null)
        result.add(grid[xPosition][innerIndex]);
        // up right
        int rowIndex = xPosition - 1, c = yPosition + 1;
        while (rowIndex >= 0 && c < grid[0].length) { if (grid[rowIndex][c] != null) result
                .add(grid[rowIndex][c]); rowIndex--; c++; }
        // down right
        rowIndex = xPosition + 1; c = yPosition + 1;
        while (rowIndex < grid.length && c < grid[0].length) { if (grid[rowIndex][c] != null) result
                .add(grid[rowIndex][c]); rowIndex++; c++; }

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
