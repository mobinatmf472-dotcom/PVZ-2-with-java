package com.workshop.controllers.menues.miniGamesController;

import com.workshop.controllers.GameEngine;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.messages.GameMechanismErrors;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.enums.messages.IZombieMessages;
import com.workshop.models.enums.messages.GameMenuMessages;

public class IZombieController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;
    private final int zombieSpawnLine = 5;

    public String plantFromZombieHand(ZombieType type, int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        if (type == null) return "No zombie selected.";

        // ۱. بررسی اینکه آیا واقعاً در مود I, Zombie هستیم
        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof com.workshop.models.gameStrategies.miniGames.IZombie)) {
            return "This action is only available in I, Zombie mode!";
        }

        // ۲. محدودیت خط قرمز (زامبی‌ها فقط در ستون‌های ۵ به بعد قرار می‌گیرند)
        int zombieSpawnLine = 5;
        if (col < zombieSpawnLine) {
            return "Zombies must be placed on or behind column " + zombieSpawnLine + "!";
        }

        // ۳. بررسی معتبر بودن کاشی (Tile)
        Tile tile = currentGameData.findTile(row, col);
        if (tile == null) {
            return GameMechanismErrors.INVALID_LOCATION.getString();
        }

        // ۴. بررسی هزینه خورشید
        int cost = com.workshop.models.gameStrategies.miniGames.IZombie.getZombiePrice(type);
        if (currentGameData.getSunAmount() < cost) {
            return "Not enough sun! Requires " + cost;
        }

        // ۵. کسر خورشید و اسپاون زامبی
        currentGameData.decreaseSun(cost);
        Zombie newZombie = ZombieFactory.createNewZombie(type, tile);

        // تنظیم مختصات گرافیکی زامبی (برای رندر درست در View)
        if (newZombie.getPosition() != null) {
            newZombie.getPosition().x = col * 100 + 50;
            newZombie.getPosition().y = row * 100 + 50;
        }
        newZombie.setRow(row);

        currentGameData.spawnZombie(newZombie);

        return ""; // بازگرداندن استرینگ خالی به معنای موفقیت‌آمیز بودن کاشت است
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        mapBuilder.append("Current Game Map (I, Zombie):\n");
        mapBuilder.append("(B = brain | X = brain eaten | G/G$/GF = grave | P = plant | Z = zombie | _ = empty)\n");
        mapBuilder
                .append("Entities sharing one tile are shown together, e.g. [GZ  ] = a zombie standing on a grave.\n");
        mapBuilder.append("Columns shown with ( ) are the mower column and the zombie spawn column, not planting" +
                " tiles.\n");

        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getBrains(row)); // brain state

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
                cell = String.format("%-4s", cell); // final size for cells to be consistant in their position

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

    private String getBrains(int row) {
        IZombie strategy = (IZombie) currentGameData.getCurrGame().getGameStrategy();
        if (currentGameData == null || strategy.getBrainsEaten() == null) return "(?   ) ";

        boolean[] brains = strategy.getBrainsEaten();
        if (row < 0 || row >= brains.length) return "(?   ) ";

        return brains[row] ? "(X   ) " : "(B   ) ";
    }

    public void winningCheat() {
        boolean[] booleans = {true, true, true, true, true};
        ((IZombie) currentGameData.getCurrGame().getGameStrategy()).setBrainsEaten(booleans);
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
