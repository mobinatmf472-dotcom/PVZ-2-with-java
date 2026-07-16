package controllers.menues.miniGamesController;

import controllers.GameEngine;
import factories.ZombieFactory;
import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;
import models.gameStrategies.miniGames.IZombie;

public class IZombieController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;

    // متد جدید که نام زامبی را می‌گیرد
    public String spawnZombie(String zombieName, int row, int col) {
        if (!ensureActiveGame()) return "Error: No active game.";

        // ۱. بررسی اینکه بازی در حالت I Zombie است
        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof IZombie)) {
            return "Error: The current game is not I, Zombie mode!";
        }

        // ۲. محدودیت خط قرمز: در مینی‌گیم زامبی‌ها باید از ستون ۵ به بعد (سمت راست) کاشته شوند
        int ZOMBIE_SPAWN_LINE = 5;
        if (col < ZOMBIE_SPAWN_LINE) {
            return "You can only place zombies on the right side of the red line (col " + ZOMBIE_SPAWN_LINE + " or greater).";
        }

        // ۳. بررسی معتبر بودن مکان (استفاده از متد امن findTile)
        Tile targetTile = currentGameData.findTile(row, col);
        if (targetTile == null) {
            return "Error: Invalid location.";
        }

        // ۴. پیدا کردن نوع زامبی (Enum)
        ZombieType type = ZombieType.fromString(zombieName);
        if (type == null) {
            return "Error: Unknown zombie type '" + zombieName + "'.";
        }

        // ۵. بررسی میزان خورشید بازیکن (با استفاده از متدهای IZombie و CurrentGameData)
        int cost = IZombie.getZombiePrice(type);
        if (currentGameData.getSunAmount() < cost) {
            return "Error: Not enough sun! You need " + cost + " sun. You have " + currentGameData.getSunAmount() + ".";
        }

        // ۶. کم کردن خورشید
        currentGameData.decreaseSun(cost);

        // ۷. ساخت زامبی و اسپاون کردن آن (سازنده‌ی زامبی خودش row و col را می‌گیرد)
        Zombie zombieToSpawn = ZombieFactory.createNewZombie(type, targetTile);

        // متد spawnZombie خودش زامبی را در لیست‌ها رجیستر کرده و به Tile اضافه می‌کند!
        currentGameData.spawnZombie(zombieToSpawn);

        return "Spawned " + zombieName + " at row " + row + ", col " + col + ". Remaining Sun: " + currentGameData.getSunAmount();
    }

    public String showMap() {
        if (!ensureActiveGame()) return "No active game. Enter a chapter/level first.";
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return "Map is empty.";

        mapBuilder.append("Current Game Map (I, Zombie):\n");
        mapBuilder.append("(B = brain | X = brain eaten | G/G$/GF = grave | P = plant | Z = zombie | _ = empty)\n");
        mapBuilder.append("Entities sharing one tile are shown together, e.g. [GZ  ] = a zombie standing on a grave.\n");
        mapBuilder.append("Columns shown with ( ) are the mower column and the zombie spawn column, not planting tiles.\n");

        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row)); // وضعیت مغزهای این ردیف در آی‌زامبی

            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                String cell;

                if (tile == null) {
                    cell = "";
                } else {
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

                    cell = (cellBuilder.length() == 0) ? "_" : cellBuilder.toString();
                }

                // عرض ثابت برای تراز ماندن ستون‌ها
                cell = String.format("%-4s", cell);

                // ستون آخر با پرانتز نشان داده می‌شود
                if (col >= models.Game.PLAYABLE_COLS) {
                    mapBuilder.append("(").append(cell).append(") ");
                } else {
                    mapBuilder.append("[").append(cell).append("] ");
                }
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    public String showAvailableZombies() {
        return "=== Available Zombies ===\n" +
                "1. Default - " + IZombie.getZombiePrice(ZombieType.DEFAULT) + " Sun\n" +
                "2. Bucket_Head - " + IZombie.getZombiePrice(ZombieType.BUCKET_HEAD) + " Sun\n" +
                "3. AllStar - " + IZombie.getZombiePrice(ZombieType.ALLSTAR) + " Sun\n" +
                "4. King - " + IZombie.getZombiePrice(ZombieType.KING) + " Sun\n" +
                "5. Dodo - " + IZombie.getZombiePrice(ZombieType.DODO) + " Sun\n" +
                "Current Sun: " + (currentGameData != null ? currentGameData.getSunAmount() : 0);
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

    private String getLawnMowerMark(int row) {
        IZombie strategy = (IZombie) currentGameData.getCurrGame().getGameStrategy();
        if (currentGameData == null || strategy.getBrainsEaten() == null) return "(?   ) ";

        boolean[] brains = strategy.getBrainsEaten();
        if (row < 0 || row >= brains.length) return "(?   ) ";

        return brains[row] ? "(X   ) " : "(B   ) "; // استفاده از پرانتز برای هماهنگی با ظاهر مپ
    }

    public void winningCheat() {
        boolean[] booleans = {true, true, true, true, true};
        ((IZombie) currentGameData.getCurrGame().getGameStrategy()).setBrainsEaten(booleans);
    }
}