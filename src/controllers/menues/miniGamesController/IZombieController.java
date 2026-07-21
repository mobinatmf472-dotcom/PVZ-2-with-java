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
import models.enums.messages.IZombieMessages;
import models.enums.messages.GameMenuMessages;

public class IZombieController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;

    // متد جدید که نام زامبی را می‌گیرد
    public String spawnZombie(String zombieName, int row, int col) {
        if (!ensureActiveGame()) return IZombieMessages.NO_ACTIVE_GAME.getFormatted();

        // ۱. بررسی اینکه بازی در حالت I Zombie است
        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof IZombie)) {
            return IZombieMessages.NOT_IZOMBIE_MODE.getFormatted();
        }

        // ۲. محدودیت خط قرمز: در مینی‌گیم زامبی‌ها باید از ستون ۵ به بعد (سمت راست) کاشته شوند
        int ZOMBIE_SPAWN_LINE = 5;
        if (col < ZOMBIE_SPAWN_LINE) {
            return IZombieMessages.RED_LINE_LIMIT.getFormatted(ZOMBIE_SPAWN_LINE);
        }

        // ۳. بررسی معتبر بودن مکان (استفاده از متد امن findTile)
        Tile targetTile = currentGameData.findTile(row, col);
        if (targetTile == null) {
            return IZombieMessages.INVALID_LOCATION.getFormatted();
        }

        // ۴. پیدا کردن نوع زامبی (Enum)
        ZombieType type = ZombieType.fromString(zombieName);
        if (type == null) {
            return IZombieMessages.UNKNOWN_ZOMBIE_TYPE.getFormatted(zombieName);
        }

        // ۵. بررسی میزان خورشید بازیکن (با استفاده از متدهای IZombie و CurrentGameData)
        int cost = IZombie.getZombiePrice(type);
        if (currentGameData.getSunAmount() < cost) {
            return IZombieMessages.NOT_ENOUGH_SUN.getFormatted(cost, currentGameData.getSunAmount());
        }

        // ۶. کم کردن خورشید
        currentGameData.decreaseSun(cost);

        // ۷. ساخت زامبی و اسپاون کردن آن (سازنده‌ی زامبی خودش row و col را می‌گیرد)
        Zombie zombieToSpawn = ZombieFactory.createNewZombie(type, targetTile);

        // متد spawnZombie خودش زامبی را در لیست‌ها رجیستر کرده و به Tile اضافه می‌کند!
        currentGameData.spawnZombie(zombieToSpawn);

        return IZombieMessages.ZOMBIE_SPAWNED.getFormatted(zombieName, row, col, currentGameData.getSunAmount());
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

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
        return IZombieMessages.AVAILABLE_ZOMBIES.getFormatted(
                IZombie.getZombiePrice(ZombieType.DEFAULT),
                IZombie.getZombiePrice(ZombieType.BUCKET_HEAD),
                IZombie.getZombiePrice(ZombieType.ALLSTAR),
                IZombie.getZombiePrice(ZombieType.KING),
                IZombie.getZombiePrice(ZombieType.DODO),
                (currentGameData != null ? currentGameData.getSunAmount() : 0));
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