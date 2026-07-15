package controllers.menues.miniGamesController;

import controllers.GameEngine;
import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.miniGames.WallNutBowling;

import javax.swing.text.Position;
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
        // طبق مستندات: یک خط قرمز وجود دارد و بازیکن فقط پشت آن می‌تواند بکارد
        int RED_LINE_COLUMN_LIMIT = 2; // معمولاً در PvZ تا ستون 2 (از 0 تا 2 یعنی 3 ستون اول) حق کاشت دارند

        if (col > RED_LINE_COLUMN_LIMIT) {
            stringBuilder.append("You can only plant behind the red line!");
            return false;
        }
        return true;
    }

    public String plantBowlings(int row, int col, int indexInTheList) {
        StringBuilder stringBuilder = new StringBuilder();

        // ۱. بررسی شرط خط قرمز
        if (!canPlantHere(row, col, stringBuilder)) {
            return stringBuilder.toString();
        }

        CurrentGameData gameData = GeneralApp.getInstance().getCurrentGameData();

        // ۲. اطمینان از اینکه بازی در استراتژی بولینگ قرار دارد
        if (!(gameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) {
            return "Error: The current game is not Wall-nut Bowling mode!";
        }

        WallNutBowling strategy = (WallNutBowling) gameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        // ۳. بررسی معتبر بودن ایندکس انتخاب شده از نوار نقاله
        if (indexInTheList < 0 || indexInTheList >= conveyorBelt.size()) {
            return "Error: Invalid plant index selected from conveyor belt.";
        }

        // ۴. برداشتن گردو از نوار نقاله
        BowlingWallNut nutToPlant = conveyorBelt.get(indexInTheList);

        // ۵. پیدا کردن تایل مورد نظر برای محاسبه مختصات پیکسلی
        Tile targetTile = gameData.findTile(col, row);
        if (targetTile == null) {
            return "Error: Invalid location.";
        }

        if (nutToPlant.getPosition() == null) {
            nutToPlant.setPosition(new Vec2(col * 100 + 50, row * 100 + 50));
        } else {
            nutToPlant.getPosition().x = col * 100 + 50;
            nutToPlant.getPosition().y = row * 100 + 50;
        }
        // 🌟🌟🌟 کد جدید: اضافه کردن گردو به خود تایل تا در مپ دیده شود 🌟🌟🌟
        if (targetTile.getBowlingWallNuts() != null) {
            targetTile.getBowlingWallNuts().add(nutToPlant);
            nutToPlant.setCurrentTile(targetTile); // 👈 این خط را حتماً اضافه کنید!
        }

        // ۷. اضافه کردن گردو به لیست موجودات زنده بازی
        gameData.registerEntity(nutToPlant);

        // ۸. حذف گردوی مصرف شده از نوار نقاله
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
        mapBuilder.append("(M = lawn mower ready | ~M = mower moving | X = mower used)\n");
        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row)); // \ud83c\udf1f وضعیت ماشین چمن‌زنی این ردیف (طبق داک باید در show map مشخص باشد)
            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];

                if (tile == null) {
                    mapBuilder.append("[   ] ");
                } else if (tile.hasGrave()) {
                    // طبق داک عصر تاریکی: نوع قبر هم نمایش داده می‌شود (G$ = دارای ۵۰ خورشید، GF = دارای غذای گیاه)
                    switch (tile.getGrave().getBonus()) {
                        case SUN_50: mapBuilder.append("[G$ ] "); break;
                        case PLANT_FOOD: mapBuilder.append("[GF ] "); break;
                        default: mapBuilder.append("[ G ] "); break;
                    }
                } else if (tile.getPlant() != null) {
                    mapBuilder.append("[ P ] "); // P نشانه گیاه
                } else if (!tile.getZombies().isEmpty()) {
                    mapBuilder.append("[ Z ] "); // Z نشانه زامبی
                } else if (tile.getSun() != null) { // اگر متد hasSun در تایل دارید
                    mapBuilder.append("[ * ] "); // * نشانه خورشید
                }else if (tile.getBowlingWallNuts().size() != 0){
                    mapBuilder.append("[ B ] ");
                } else {
                    mapBuilder.append("[ _ ] "); // خانه خالی
                }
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

        if (conveyorBelt.isEmpty()) {
            return "The conveyor belt is currently empty! Wait for a few ticks.";
        }

        StringBuilder sb = new StringBuilder("=== Conveyor Belt ===\n");
        for (int i = 0; i < conveyorBelt.size(); i++) {
            sb.append("[").append(i).append("] : ").append(conveyorBelt.get(i).getClass().getSimpleName()).append("\n");
        }
        return sb.toString();
    }
}