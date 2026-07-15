package controllers.menues.miniGamesController;

import controllers.GameEngine;
import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.miniGames.WallNutBowling;

import java.util.List;

public class WallNutBowlingController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;

    private String getLawnMowerMark(int row) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "[?  ] ";
        for (models.gameModels.entities.LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "[X  ] ";
                return mower.isActive() ? "[~M ] " : "[M  ] ";
            }
        }
        return "[X  ] "; // ماشین از لیست حذف شده = مصرف‌شده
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

    // اورراید کردن منطق کاشت (Planting) برای اعمال محدودیت خط قرمز
    private boolean canPlantHere(int row, int col, StringBuilder stringBuilder) {
        // طبق مستندات: بازیکن فقط پشت خط قرمز (ستون ۰ تا ۲) حق کاشت دارد
        int RED_LINE_COLUMN_LIMIT = 2;

        if (col > RED_LINE_COLUMN_LIMIT) {
            stringBuilder.append("You can only plant behind the red line (columns 0 to 2)!");
            return false;
        }
        return true;
    }

    public String plantBowlings(int row, int col, int indexInTheList) {
        if (!ensureActiveGame()) return "Error: No active game.";
        StringBuilder stringBuilder = new StringBuilder();

        // ۱. بررسی شرط خط قرمز
        if (!canPlantHere(row, col, stringBuilder)) {
            return stringBuilder.toString();
        }

        // ۲. اطمینان از اینکه بازی در استراتژی بولینگ قرار دارد
        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) {
            return "Error: The current game is not Wall-nut Bowling mode!";
        }

        WallNutBowling strategy = (WallNutBowling) currentGameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        // ۳. بررسی معتبر بودن ایندکس انتخاب شده از نوار نقاله
        if (indexInTheList < 0 || indexInTheList >= conveyorBelt.size()) {
            return "Error: Invalid plant index selected from conveyor belt.";
        }

        // ۴. پیدا کردن تایل مورد نظر بر اساس سطر و ستون (اصلاح باگ جابجایی مختصات 🌟)
        Tile targetTile = currentGameData.findTile(row, col);
        if (targetTile == null) {
            return "Error: Invalid location.";
        }

        // ۵. برداشتن گردو از نوار نقاله
        BowlingWallNut nutToPlant = conveyorBelt.get(indexInTheList);

        // ۶. تنظیم موقعیت پیکسلی جهت حرکت روان گردو در موتور بازی
        if (nutToPlant.getPosition() == null) {
            nutToPlant.setPosition(new Vec2(col * 100 + 50, row * 100 + 50));
        } else {
            nutToPlant.getPosition().x = col * 100 + 50;
            nutToPlant.getPosition().y = row * 100 + 50;
        }

        // ۷. اضافه کردن گردو به تایل برای رندر شدن در نقشه
        if (targetTile.getBowlingWallNuts() != null) {
            targetTile.getBowlingWallNuts().add(nutToPlant);
            nutToPlant.setCurrentTile(targetTile);
        }

        // ۸. ثبت موجودیت در هسته منطقی و زنده بازی
        currentGameData.registerEntity(nutToPlant);

        // ۹. حذف گردوی مصرف شده از روی نوار نقاله بازیکن
        conveyorBelt.remove(indexInTheList);

        return "Planted " + nutToPlant.getClass().getSimpleName() + " at row " + row + ", col " + col;
    }

    public String showMap() {
        if (!ensureActiveGame()) return "No active game. Enter a chapter/level first.";
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();
        // not completed

        if (grid == null) return "Map is empty.";

        mapBuilder.append("Current Game Map:\n");
        mapBuilder.append("(M = mower ready | ~M = mower moving | X = mower used | G/G$/GF = grave | B = barrel | P = plant | Z = zombie | * = sun on ground | ^ = falling sun | _ = empty)\n");
        mapBuilder.append("Entities sharing one tile are shown together, e.g. [GZ  ] = a zombie standing on a grave.\n");
        mapBuilder.append("Columns shown with ( ) are the mower column and the zombie spawn column, not planting tiles.\n");
        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row)); // \ud83c\udf1f وضعیت ماشین چمن‌زنی این ردیف (طبق داک باید در show map مشخص باشد)
            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                String cell;

                if (tile == null) {
                    cell = "";
                } else {
                    // Show ALL entities sharing this tile (grave/plant/zombie/sun can overlap)
                    StringBuilder cellBuilder = new StringBuilder();
                    if (tile.hasGrave()) {
                        // Dark Ages doc: grave type is shown too (G$ = holds 50 sun, GF = holds plant food)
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
                    cell = (cellBuilder.length() == 0) ? "_" : cellBuilder.toString();
                }

                // Fixed cell width so columns stay aligned even with multiple entities
                cell = String.format("%-4s", cell);

                // The rightmost column is the zombie spawn column (not a real gameplay tile).
                // Like the mower column on the left, it is rendered with ( ) instead of [ ].
                if (col >= models.Game.PLAYABLE_COLS) mapBuilder.append("(").append(cell).append(") ");
                else mapBuilder.append("[").append(cell).append("] ");
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    public String showConveyorBelt() {
        if (!ensureActiveGame()) return "No active game.";
        CurrentGameData gameData = GeneralApp.getInstance().getCurrentGameData();

        if (!(gameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) {
            return "Error: Not in Wall-nut Bowling mode!";
        }

        WallNutBowling strategy = (WallNutBowling) gameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (conveyorBelt == null || conveyorBelt.isEmpty()) {
            return "The conveyor belt is currently empty! Wait for a few ticks.";
        }

        StringBuilder sb = new StringBuilder("=== Conveyor Belt ===\n");
        for (int i = 0; i < conveyorBelt.size(); i++) {
            sb.append("[").append(i).append("] : ").append(conveyorBelt.get(i).getClass().getSimpleName()).append("\n");
        }
        return sb.toString();
    }
}