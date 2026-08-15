package com.workshop.controllers.menues.miniGamesController;

import com.workshop.controllers.GameEngine;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameStrategies.miniGames.WallNutBowling;

import java.awt.*;
import java.util.List;
import com.workshop.models.enums.messages.WallNutBowlingMessages;
import com.workshop.models.enums.messages.GameMenuMessages;

public class WallNutBowlingController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;

    private String getLawnMowerMark(int row) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "(?   ) ";
        for (LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "(X   ) ";
                return mower.isActive() ? "(~M  ) " : "(M   ) ";// it is in game
            }
        }
        return "(X   ) ";// it used
    }

    private void refreshCurrentGame() {
        this.currentGameData = GeneralApp.getInstance().getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            if (gameEngine == null) gameEngine = new GameEngine(currentGameData.getCurrGame());
            else gameEngine.setGame(currentGameData.getCurrGame());
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.getRamApp().setCurrentGame(currentGameData.getCurrGame());
        }
    }

    private boolean ensureActiveGame() {
        refreshCurrentGame();
        return currentGameData != null && currentGameData.getCurrGame() != null;
    }

    private boolean canPlantHere(int row, int col, StringBuilder stringBuilder) {
        int redLineColumnLimit = 2;

        if (col > redLineColumnLimit) {
            stringBuilder.append("You can only plant behind the red line (columns 0 to 2)!");
            return false;
        }
        return true;
    }

    public String plantBowlings(int row, int col, int indexInTheList) {
        if (!ensureActiveGame()) return WallNutBowlingMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder stringBuilder = new StringBuilder();

        if (!canPlantHere(row, col, stringBuilder)) {
            return stringBuilder.toString();
        }

        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) {
            return WallNutBowlingMessages.NOT_BOWLING_MODE.getFormatted();
        }

        WallNutBowling strategy = (WallNutBowling) currentGameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (indexInTheList < 0 || indexInTheList >= conveyorBelt.size()) {
            return WallNutBowlingMessages.INVALID_CONVEYOR_INDEX.getFormatted();
        }

        Tile targetTile = currentGameData.findTile(row, col);
        if (targetTile == null) {
            return WallNutBowlingMessages.INVALID_LOCATION.getFormatted();
        }

        BowlingWallNut nutToPlant = conveyorBelt.get(indexInTheList);

        // set position
        if (nutToPlant.getPosition() == null) {
            nutToPlant.setPosition(new Vec2(col * 100 + 50, row * 100 + 50));
        } else {
            nutToPlant.getPosition().x = col * 100 + 50;
            nutToPlant.getPosition().y = row * 100 + 50;
        }
        if (targetTile.getBowlingWallNuts() != null) {
            targetTile.getBowlingWallNuts().add(nutToPlant);
            nutToPlant.setCurrentTile(targetTile);
        }

        currentGameData.registerEntity(nutToPlant);
        conveyorBelt.remove(indexInTheList);

        return WallNutBowlingMessages.PLANTED.getFormatted(nutToPlant.getClass().getSimpleName(), row, col);
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        mapBuilder.append("Current Game Map (Wall-nut Bowling):\n");
        mapBuilder.append("(M = mower ready | ~M = mower moving | X = mower used | G/G$/GF = grave | B = barrel | P =" +
                " plant | Z = zombie | W = wall-nut | * = sun | ^ = falling sun | _ = empty)\n");
        mapBuilder
                .append("Entities sharing one tile are shown together, e.g. [GZ  ] = a zombie standing on a grave.\n");
        mapBuilder.append("Columns shown with ( ) are the mower column and the zombie spawn column, not planting" +
                " tiles.\n");

        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row));

            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                String cell = buildBowlingCell(tile);
                cell = String.format("%-4s", cell);

                if (col >= com.workshop.models.Game.PLAYABLE_COLS) {
                    mapBuilder.append("(").append(cell).append(") ");
                } else {
                    mapBuilder.append("[").append(cell).append("] ");
                }
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    public String showConveyorBelt() {
        if (!ensureActiveGame()) return WallNutBowlingMessages.NO_ACTIVE_GAME_SHORT.getFormatted();
        CurrentGameData gameData = GeneralApp.getInstance().getCurrentGameData();

        if (!(gameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) {
            return WallNutBowlingMessages.NOT_BOWLING_MODE_SHORT.getFormatted();
        }

        WallNutBowling strategy = (WallNutBowling) gameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (conveyorBelt == null || conveyorBelt.isEmpty()) {
            return WallNutBowlingMessages.CONVEYOR_EMPTY.getFormatted();
        }

        StringBuilder sb = new StringBuilder("=== Conveyor Belt ===\n");
        for (int index = 0; index < conveyorBelt.size(); index++) {
            sb.append("[").append(index).append("] : ").append(conveyorBelt.get(index).getClass().getSimpleName())
                    .append("\n");
        }
        return sb.toString();
    }

    private String buildBowlingCell(Tile tile) {
        if (tile == null) return "";
        StringBuilder cellBuilder = new StringBuilder();
        if (tile.hasGrave()) {
            switch (tile.getGrave().getBonus()) {
                case SUN_50: cellBuilder.append("G$"); break;
                case PLANT_FOOD: cellBuilder.append("GF"); break;
                default: cellBuilder.append("G"); break;
            }
        }
        if (tile.hasBarrel()) cellBuilder.append("B");
        if (tile.getPlant() != null) cellBuilder.append("P");
        if (!tile.getZombies().isEmpty()) cellBuilder.append("Z");
        if (!tile.getBowlingWallNuts().isEmpty()) cellBuilder.append("W");
        return cellBuilder.length() == 0 ? "_" : cellBuilder.toString();
    }

    public void initGameForView() {
        refreshCurrentGame();
    }

    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public GameEngine getGameEngine() {
        return gameEngine;
    }
}
