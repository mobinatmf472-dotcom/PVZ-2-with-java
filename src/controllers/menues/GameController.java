package controllers.menues;

import controllers.GameEngine;
import factories.PlantFactory;
import models.AdventureManager;
import models.GeneralApp;
import models.enums.commands.GameMenuCommands;
import models.enums.messages.GameMechanismErrors;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import services.GameMechanismServices;

import java.util.ArrayList;

public class GameController {

    private CurrentGameData currentGameData = GeneralApp.getInstance().getCurrentGameData();
    private PlantFactory plantFactory = new PlantFactory();
    private GameMechanismServices service = new GameMechanismServices();
    GameEngine gameEngine = new GameEngine(currentGameData.getCurrGame());



    public String collectSun(String input) {
        int x = Integer.parseInt(GameMenuCommands.COLLECT_SUN.getGroup(input, "x"));
        int y = Integer.parseInt(GameMenuCommands.COLLECT_SUN.getGroup(input, "y"));

        ArrayList<Sun> suns = currentGameData.getSunsOnFloor();
        boolean collected = false;
        String questMessages = "";

        if (suns != null) {
            for (int i = 0; i < suns.size(); i++) {
                Sun sun = suns.get(i);
                if (sun.getColumn() == x && sun.getRow() == y) {
                    suns.remove(i);
                    currentGameData.increaseSun(25);
                    // پیشرفت کوئست «آفتاب‌گیر روزانه» — مسیر واقعی جمع خورشید در این نسخه همین‌جاست
                    questMessages = services.QuestService.onSunCollected(25);
                    collected = true;
                    break;
                }
            }
        }

        if (collected) {
            return "Sun collected successfully." + (questMessages.isEmpty() ? "" : "\n" + questMessages);
        }
        return "No sun found at this location.";
    }

    public String cheatAddSun(String input) {
        int count = Integer.parseInt(GameMenuCommands.CHEAT_ADD_SUN.getGroup(input, "count"));
        currentGameData.increaseSun(count);
        return count + " suns added to your balance (Cheat activated).";
    }

    public String cheatRemoveCooldown() {
        // not completed
        if (currentGameData.getLastPlantingTicks() != null) {
            currentGameData.getLastPlantingTicks().clear();
        }
        return "All plant cooldowns have been removed (Cheat activated).";
    }

    public String cheatAddPlantFood() {
        if (currentGameData != null) {
            currentGameData.increasePlantFood();
        }
        int pfTotal = (currentGameData != null) ? currentGameData.getPlantFoodCount() : 0;
        return "1 Plant Food added. Total: " + pfTotal + " (Cheat activated).";
    }

    // ==================== Adventure: تغییر فصل و مرحله ====================

    public String showChapters() {
        return AdventureManager.getInstance().showChapters();
    }

    /** تغییر adventure (فصل): menu enter chapter -c <chaptername> */
    public String enterChapter(String input) {
        String name = GameMenuCommands.ENTER_CHAPTER.getGroup(input, "chaptername");
        String result = AdventureManager.getInstance().enterChapter(name);
        refreshCurrentGame();
        return result;
    }

    /** تغییر مرحله در فصل فعلی: enter level -l <level> */
    public String enterLevel(String input) {
        int level = Integer.parseInt(GameMenuCommands.ENTER_LEVEL.getGroup(input, "level"));
        String result = AdventureManager.getInstance().enterLevel(level);
        refreshCurrentGame();
        return result;
    }

    /** ثبت برد مرحله فعلی (فعلا چیت؛ بعدا باید هنگام برد واقعی مرحله هم صدا زده شود) */
    public String completeLevelCheat() {
        return AdventureManager.getInstance().completeCurrentLevel();
    }

    /** بعد از ساخته شدن مرحله جدید، رفرنس کنترلر و انجین باید به بازی جدید وصل شود */
    private void refreshCurrentGame() {
        this.currentGameData = GeneralApp.getInstance().getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            gameEngine.setGame(currentGameData.getCurrGame());
        }
    }

    public String showMap() {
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
                } else {
                    mapBuilder.append("[ _ ] "); // خانه خالی
                }
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }


    public int ShowSunAmount() {
        return currentGameData.getSunAmount();
    }

    public void releaseNuke() {
        ArrayList<Zombie> zombies = currentGameData.getZombies();
        for (int i = zombies.size() - 1; i >= 0; i--) {
            zombies.get(i).dying();
        }
    }

    public String plantPlant(String input) {
        String name = GameMenuCommands.PLANT_PLANT.getGroup(input, "type");
        int x = Integer.parseInt(GameMenuCommands.PLANT_PLANT.getGroup(input, "x"));
        int y = Integer.parseInt(GameMenuCommands.PLANT_PLANT.getGroup(input, "y"));

        Tile tile = currentGameData.findTile(x, y);
        PlantType type = PlantType.fromString(name);

        if (type == null)
            return GameMechanismErrors.NO_PLANT.getString();
        if (!currentGameData.hasChosen(type))
            return GameMechanismErrors.NOT_CHOSEN.getString();

        Plant newPlant = plantFactory.createNewPlant(type);

        // 🌟 چک کردن خورشید کافی (ستون Cost فایل اکسل)
        if (!service.hasEnoughSun(currentGameData.getSunAmount(), newPlant.getSunCost()))
            return GameMechanismErrors.NOT_ENOUGH_SUN.getString();

        // 🌟 چک کردن کول‌داون کارت گیاه (ستون Recharge فایل اکسل)
        int lastPlantedTick = currentGameData.getLastPlantingTicks().getOrDefault(type.getPlantName(), -100000);
        if (!service.isCooldownFinished(currentGameData.getElapsedTick(), lastPlantedTick, effectiveRechargeTicks(type)))
            return GameMechanismErrors.PLANT_ON_COOLDOWN.getString();

        boolean canPlant = service.checkCanPlant(newPlant, tile);
        if (!canPlant)
            return GameMechanismErrors.TILE_IS_FULL.getString();

        service.addPlant(newPlant, tile, currentGameData);
        currentGameData.decreaseSun(newPlant.getSunCost());

        // آپدیت زمان کاشت این گیاه برای سیستم کول‌داون
        currentGameData.getLastPlantingTicks().put(type.getPlantName(), currentGameData.getElapsedTick());

        // ثبت کاشت برای کوئست‌ها (تقارن، ستون/سطر خالی، خانواده گیاهان و...)
        currentGameData.recordPlanting(type, tile.getRow(), tile.getCol());

        // مینت: اعمال پلنت فود روی هم‌خانواده‌ها در لحظه کاشت (+ آپگرید لول ۲/۴)
        newPlant.onPlanted();

        return GameMechanismMessages.PLANT_PLANTED.getFormatted();
    }

    public String pluckPlant(String input) {
        int x = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "x"));
        int y = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "y"));

        Tile tile = currentGameData.findTile(x, y);

        if (tile == null) {
            return GameMechanismErrors.INVALID_LOCATION.getString();
        }
        if (tile.getPlant() == null) {
            return GameMechanismErrors.NO_PLANT.getString();
        }

        Plant plant = tile.getPlant();
        service.removePlant(plant, tile, currentGameData);

        return GameMechanismMessages.PLANT_PLUCKED.getFormatted();
    }

    public String showPlantsStatus() {
        StringBuilder sb = new StringBuilder();

        int currentSun = currentGameData.getSunAmount();
        int currentTick = currentGameData.getElapsedTick();

        sb.append("Current Sun: ").append(currentSun).append("\n");
        sb.append("Current Game Tick: ").append(currentTick).append("\n");
        sb.append("----------------------------\n");

        for (PlantType plantType : currentGameData.getCurrGame().getAllowedPlants()) {
            sb.append(buildPlantStatusText(plantType, currentSun, currentTick));
        }

        return sb.toString();
    }

    /** ریچارج مؤثر کارت با احتساب آپگرید لول ۳ مینت‌ها (Cooldown -5s) */
    private int effectiveRechargeTicks(PlantType type) {
        int ticks = type.getRechargeTicks();
        models.Player player = GeneralApp.getCurrentPlayer();
        if (player != null && type.isMint() && player.getPlantLevel(type) >= 3) {
            ticks = Math.max(0, ticks - 50); // -5 ثانیه
        }
        return ticks;
    }

    private String buildPlantStatusText(PlantType plantType, int currentSun, int currentTick) {
        StringBuilder sb = new StringBuilder();
        String typeName = plantType.getPlantName();
        // 🌟 مقادیر واقعی از اینام PlantType (فایل اکسل)
        int sunCost = plantType.getSunCost();
        int cooldownDurationTicks = effectiveRechargeTicks(plantType); // لول ۳ مینت: Cooldown -5s

        int lastPlantedTick = currentGameData.getLastPlantingTicks().getOrDefault(typeName, -9999);

        boolean hasEnoughSun = service.hasEnoughSun(currentSun, sunCost);
        boolean isCooldownFinished = service.isCooldownFinished(currentTick, lastPlantedTick, cooldownDurationTicks);
        boolean canPlant = hasEnoughSun && isCooldownFinished;

        int remainingTicks = service.getRemainingCooldownTicks(currentTick, lastPlantedTick, cooldownDurationTicks);

        sb.append(typeName).append(":\n");
        sb.append("  - Sun Cost: ").append(sunCost).append("\n");

        if (canPlant) {
            sb.append("  - Status: Ready to plant!\n");
        } else {
            sb.append("  - Status: Not ready (");

            if (!hasEnoughSun) {
                sb.append("Need ").append(sunCost - currentSun).append(" more sun");
                if (!isCooldownFinished) {
                    sb.append(" & ");
                }
            }
            if (!isCooldownFinished) {
                sb.append("Cooldown: ").append(remainingTicks).append(" ticks remaining");
            }
            sb.append(")\n");
        }
        sb.append("\n");
        return sb.toString();
    }

    public String showTileStatus(String Input) {
        int x = Integer.parseInt(GameMenuCommands.SHOW_TILE_STATUS.getGroup(Input, "x"));
        int y = Integer.parseInt(GameMenuCommands.SHOW_TILE_STATUS.getGroup(Input, "y"));
        Tile tile = currentGameData.findTile(x, y);

        if (tile == null) return GameMechanismErrors.INVALID_LOCATION.getString();

        return service.getFormattedTileStatus(tile);
    }

    public String feedPlant(String input) {
        //left
        int x = Integer.parseInt(GameMenuCommands.FEED_PLANT.getGroup(input, "x"));
        int y = Integer.parseInt(GameMenuCommands.FEED_PLANT.getGroup(input, "y"));

        Tile targetTile = currentGameData.findTile(x, y);

        if ((targetTile == null) || (targetTile.getPlant() == null)) {
            return "invalid location";
        }

        Plant targetPlant = targetTile.getPlant();
        if (targetPlant == null) {
            return "no plant found in this tile";
        }

        if (currentGameData.getPlantFoodCount() <= 0) {
            return "not enough plant food in inventory";
        }
        currentGameData.decreasePlantFood();

        targetPlant.activatePlantFood();

        return "plant fed successfully";
    }

    public String advanceTime(String input) {
        int tick = Integer.parseInt(GameMenuCommands.ADVANCE_TIME.getGroup(input, "count"));
        gameEngine.setTick(tick);
        currentGameData.getCurrGame().setElapsedTick(currentGameData.getElapsedTick() + tick);
        String result = gameEngine.run();
        return result;
    }

    /** وضعیت ماشین چمن‌زنی هر ردیف برای show map */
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
}