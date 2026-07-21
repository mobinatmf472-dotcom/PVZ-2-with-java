package controllers.menues;

import controllers.GameEngine;
import factories.PlantFactory;
import factories.ZombieFactory;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.GeneralApp;
import models.enums.commands.GameMenuCommands;
import models.enums.messages.GameChapterMenuMessages;
import models.enums.messages.GameMechanismErrors;
import models.enums.messages.GameMechanismMessages;
import models.enums.messages.MenuMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.effects.Effect;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import services.GameMechanismServices;
import services.PlayerSessionService;
import models.Player;
import models.enums.MenuMode;

import java.util.ArrayList;
import models.enums.messages.GameMenuMessages;

public class GameController {

    private CurrentGameData currentGameData;
    private PlantFactory plantFactory = new PlantFactory();
    private GameMechanismServices service = new GameMechanismServices();
    private GameEngine gameEngine;
    private boolean ensureActiveGame() {
        refreshCurrentGame();
        return currentGameData != null && currentGameData.getCurrGame() != null;
    }

    public String collectSun(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int xPosition = Integer.parseInt(GameMenuCommands.COLLECT_SUN.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.COLLECT_SUN.getGroup(input, "y"));

        ArrayList<Sun> suns = currentGameData.getSunsOnFloor();
        boolean collected = false;
        String questMessages = "";

        if (suns != null) {
            for (Sun sun : new ArrayList<>(suns)) {
                // A falling sun is collectible too: match by its TARGET tile,
                // not only by its current (mid-air) position
                boolean matchesTargetTile = sun.getTile() != null
                        && sun.getTile().getCol() == xPosition && sun.getTile().getRow() == yPosition;
                if (matchesTargetTile || (sun.getColumn() == xPosition && sun.getRow() == yPosition)) {
                    // sun.collect() already adds the sun AND updates the quest internally;
                    // calling QuestService again here counted every sun twice
                    String collectResult = sun.collect();
                    if (collectResult != null) questMessages = collectResult;
                    collected = true;
                    break;
                }
            }
        }

        if (collected) {
            return GameMenuMessages.SUN_COLLECTED.getFormatted() + (questMessages.isEmpty() ? "" : "\n" + questMessages);
        }
        return GameMenuMessages.NO_SUN_FOUND.getFormatted();
    }

    public String cheatAddSun(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int count = Integer.parseInt(GameMenuCommands.CHEAT_ADD_SUN.getGroup(input, "count"));
        currentGameData.increaseSun(count);
        return count + " suns added to your balance (Cheat activated).";
    }

    public String cheatRemoveCooldown() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        // Cheat: cooldowns stay at 0 for the whole game round (not just a one-time reset)
        currentGameData.setCooldownsRemoved(true);
        if (currentGameData.getLastPlantingTicks() != null) {
            currentGameData.getLastPlantingTicks().clear();
        }
        return GameMenuMessages.COOLDOWNS_REMOVED.getFormatted();
    }

    public String cheatAddPlantFood() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        if (currentGameData != null) {
            currentGameData.increasePlantFood();
        }
        int pfTotal = (currentGameData != null) ? currentGameData.getPlantFoodCount() : 0;
        return GameMenuMessages.PLANT_FOOD_ADDED.getFormatted(pfTotal);
    }

    public String cheatShowPlantFood() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        return GameMenuMessages.PLANT_FOOD_STORED.getFormatted(currentGameData.getPlantFoodCount());
    }

    // ==================== zombies info & cheat spawn-zombie ====================

    /** Shows info of all zombies currently on the lawn (per the doc format). */
    public String zombiesInfo() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        ArrayList<Zombie> zombies = currentGameData.getZombies();
        if (zombies == null || zombies.isEmpty()) return GameMenuMessages.NO_ZOMBIES_ON_GROUND.getFormatted();

        int currentTick = currentGameData.getElapsedTick();
        StringBuilder sb = new StringBuilder();
        for (Zombie zombie : new ArrayList<>(zombies)) {
            if (zombie == null) continue;
            sb.append(zombie.getType().getZombieName()).append(":\n");
            sb.append("position: ").append(zombie.getColumn()).append(", ").append(zombie.getRow()).append("\n");
            sb.append("health: ").append(zombie.getHp()).append("\n");
            sb.append("armor:\n");
            java.util.List<ArmorType> armors = zombie.getArmors();
            java.util.List<Integer> armorsHp = zombie.getArmorsHp();
            if (armors != null && armorsHp != null) {
                for (int index = 0; index < armors.size() && index < armorsHp.size(); index++) {
                    sb.append(armors.get(index).name().toLowerCase()).append(": ").append(armorsHp.get(index)).append("\n");
                }
            }
            sb.append("effects:\n");
            for (Effect effect : zombie.getEffects()) {
                if (effect == null) continue;
                sb.append(effect.getInfoLabel(currentTick)).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    /** Cheat: cheat spawn-zombie -t <zombie-type> -l <x, y> -- spawns the zombie at column x, row y. */
    public String cheatSpawnZombie(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        String typeName = GameMenuCommands.CHEAT_SPAWN_ZOMBIE.getGroup(input, "type").trim();
        int xPosition = Integer.parseInt(GameMenuCommands.CHEAT_SPAWN_ZOMBIE.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.CHEAT_SPAWN_ZOMBIE.getGroup(input, "y"));

        ZombieType type = ZombieType.fromString(typeName);
        if (type == null) return GameMenuMessages.ZOMBIE_TYPE_NOT_FOUND.getFormatted(typeName);

        Tile tile = currentGameData.findTile(yPosition, xPosition);
        if (tile == null) return GameMechanismErrors.INVALID_LOCATION.getString();

        Zombie zombie = ZombieFactory.createNewZombie(type, tile);
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = tile.getCol() * 100 + 50;
            zombie.getPosition().y = tile.getRow() * 100 + 50;
        }
        zombie.setRow(tile.getRow());
        currentGameData.spawnZombie(zombie);
        return GameMenuMessages.ZOMBIE_SPAWNED.getFormatted(type.getZombieName(), xPosition, yPosition);
    }

    /** Sun marker for show map: "[ * ] " = landed, "[^* ] " = still falling; null = no sun on this tile. */
    private String sunMarkAt(Tile tile) {
        if (tile == null || tile.getSuns() == null || tile.getSuns().isEmpty()) return null;
        boolean hasFallingSun = false;
        for (Sun sun : tile.getSuns()) {
            if (sun == null) continue;
            if (sun.isOnGround()) return "*";
            hasFallingSun = true;
        }
        return hasFallingSun ? "^" : null;
    }

    // ==================== Adventure: تغییر فصل و مرحله ====================

    public String showChapters() {
        return AdventureManager.getInstance().showChapters();
    }

    /** تغییر adventure (فصل): menu enter chapter -c <chaptername> */
    public String enterChapter(String input) {
        String name = GameMenuCommands.ENTER_CHAPTER.getGroup(input, "chaptername");
        int level = Integer.parseInt(GameMenuCommands.ENTER_CHAPTER.getGroup(input, "level"));
        String result = AdventureManager.getInstance().enterChapter(name, level);
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        refreshCurrentGame();
        if (chapter != null && result.startsWith("Entered ")) {
            String loadMessage = tryLoadSavedGame(chapter.getChapterName(), level);
            if (!loadMessage.isEmpty()) {
                // A save for this level was loaded -> continue that game right away
                result += "\n" + loadMessage;
                GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);
            } else {
                // No saved game -> go pick plants before starting the game
                GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);
                result += "\n" + GameChapterMenuMessages.NO_SAVED_GAME.getFormatted();
            }
        }
        return result;
    }

    /** تغییر مرحله در فصل فعلی: enter level -l <level> */
    public String enterLevel(String input) {
        int level = Integer.parseInt(GameMenuCommands.ENTER_LEVEL.getGroup(input, "level"));
        String result = AdventureManager.getInstance().enterLevel(level);
        refreshCurrentGame();
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        if (chapter != null && result.startsWith("Entered ")) {
            String loadMessage = tryLoadSavedGame(chapter.getChapterName(), level);
            if (!loadMessage.isEmpty()) result += "\n" + loadMessage;
        }
        return result;
    }

    /**
     * Score Game (MioPoint) - doc: like a normal adventure level, but what matters is
     * the score (MioPoint) at the moment the game ends. The daily seed makes zombie
     * generation identical for every user on the same day. ALL plants and ALL zombies
     * of the game are allowed in this mode.
     */
    public String enterScoreGame() {
        java.time.LocalDate today = java.time.LocalDate.now();

        // all zombies of the game are allowed
        java.util.List<ZombieType> allZombies = new ArrayList<>();
        for (ZombieType zombieType : ZombieType.values()) {
            if (zombieType.getWaveCost() > 0) allZombies.add(zombieType);
        }

        models.Game game = new models.Game(allZombies, new ArrayList<>(), 0, 0,
                models.gameModels.enums.GameStrategyType.NORMAL);
        game.setScoreGame(true);

        // all plants of the game are allowed
        game.setAllowedPlants(new ArrayList<>(java.util.Arrays.asList(PlantType.values())));

        // wire CurrentGameData (needed BEFORE building the waves - same order as Chapter.buildLevel)
        CurrentGameData gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);

        // today's waves: seed = current day => the same algorithm and result for all users today
        models.gameModels.Wave.setScoreRandom(new java.util.Random(today.toEpochDay()));
        int[] waveCosts = {600, 900, 1300, 1800, 2400};
        for (int index = 0; index < waveCosts.length; index++) {
            game.getWaves().add(new models.gameModels.Wave(waveCosts[index], index));
        }
        models.gameModels.Wave.setScoreRandom(null);

        game.setSurroundingSetUp(true); // normal surroundings, nothing special to set up

        services.MioPointService.startNewRun();
        refreshCurrentGame();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);

        return GameMenuMessages.SCORE_GAME_ENTERED.getFormatted(today)
                + GameChapterMenuMessages.NO_SAVED_GAME.getFormatted();
    }

    /** ثبت برد مرحله فعلی (فعلا چیت؛ بعدا باید هنگام برد واقعی مرحله هم صدا زده شود) */
    public String completeLevelCheat() {
        Player player = GeneralApp.getCurrentPlayer();
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        int level = chapter != null ? chapter.getCurrentLevel() : -1;
        if (player != null && chapter != null) new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), level);
        if (player != null) { player.increaseGamesPlayed(); player.increaseLevelsPassed(); }
        // 🌟 ثبت آخرین مرحله/فصل انجام‌شده برای لیدربرد
        if (player != null && chapter != null) player.recordLevelCompletion(chapter.getChapterNumber(), level);
        String result = AdventureManager.getInstance().completeCurrentLevel();
        new services.AdventureProgressService().saveAdventureProgressToPlayer();
        new PlayerSessionService().persistCurrentPlayer();
        refreshCurrentGame();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
        return result;
    }

    /** بعد از ساخته شدن مرحله جدید، رفرنس کنترلر و انجین باید به بازی جدید وصل شود */
    private void refreshCurrentGame() {
        this.currentGameData = GeneralApp.getInstance().getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            if (gameEngine == null) gameEngine = new GameEngine(currentGameData.getCurrGame());
            else gameEngine.setGame(currentGameData.getCurrGame());
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.getRamApp().setCurrentGame(currentGameData.getCurrGame());
        }
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();
        // not completed

        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        mapBuilder.append("Current Game Map:\n");
        mapBuilder.append("(M = mower ready | ~M = mower moving | X = mower used | G = grave | G$ = grave with 50 sun | GF = grave with plant food | B = barrel | P = plant | Z = zombie (2Z = two zombies) | * = sun on ground | ^ = falling sun | _ = empty | / = slope up | \\ = slope down | ~ = water | @ = low beach | & = necromancy ground)\n");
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
                    int zombieCount = tile.getZombies().size();
                    if (zombieCount == 1) cellBuilder.append("Z");
                    else if (zombieCount > 1) cellBuilder.append(zombieCount).append("Z");
                    String sunMark = sunMarkAt(tile);
                    if (sunMark != null) cellBuilder.append(sunMark);
                    String emptyMark = "_";
                    if (tile.getType() == models.gameModels.enums.TileType.SLIPPERY) {
                        // sloped (slippery) ground: / = slope up, \\ = slope down
                        emptyMark = (tile.getSlipDirection() == models.gameModels.enums.Direction.UP) ? "/" : "\\";
                    }
                    else if (tile.getType() == models.gameModels.enums.TileType.WATER) {
                        // Big Wave Beach: tiles under the waves are shown with ~, low beaches with @
                        emptyMark = tile.isLowBeach() ? "@" : "~";
                    }
                    else if (tile.isLowBeach()) {
                        // low beach currently above the water line (still shown so the player knows the spot)
                        emptyMark = "@";
                    }
                    else if (tile.getType() == models.gameModels.enums.TileType.NECROMANCY) {
                        // Dark Ages: necromancy ground is shown with &
                        emptyMark = "&";
                    }
                    cell = (cellBuilder.length() == 0) ? emptyMark : cellBuilder.toString();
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


    public int ShowSunAmount() {
        if (!ensureActiveGame()) return 0;
        return currentGameData.getSunAmount();
    }

    public void releaseNuke() {
        if (!ensureActiveGame()) return;
        ArrayList<Zombie> zombies = currentGameData.getZombies();
        for (int index = zombies.size() - 1; index >= 0; index--) {
            zombies.get(index).dying();
        }
    }

    public String plantPlant(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        String name = GameMenuCommands.PLANT_PLANT.getGroup(input, "type");
        int xPosition = Integer.parseInt(GameMenuCommands.PLANT_PLANT.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.PLANT_PLANT.getGroup(input, "y"));

        Tile tile = currentGameData.findTile(yPosition, xPosition); // doc convention: xPosition = column, yPosition = row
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

        boolean tileISOutOfWorld = service.tileIsOutOfWorld(tile);
        if(tileISOutOfWorld) return GameMechanismErrors.INVALID_LOCATION.getString();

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

        // Boost (choose-plant menu): boosted plant types trigger their plant food effect on planting
        if (currentGameData.isBoosted(type)) {
            newPlant.activateFoodEffect(0);
        }

        return GameMechanismMessages.PLANT_PLANTED.getFormatted();
    }

    public String pluckPlant(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int xPosition = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "y"));

        Tile tile = currentGameData.findTile(yPosition, xPosition); // doc convention: xPosition = column, yPosition = row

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
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder sb = new StringBuilder();

        int currentSun = currentGameData.getSunAmount();
        int currentTick = currentGameData.getElapsedTick();

        sb.append("Current Sun: ").append(currentSun).append("\n");
        sb.append("Current Game Tick: ").append(currentTick).append("\n");
        sb.append("----------------------------\n");

        // Show status for the plants chosen in the choose-plant menu (no per-game allowed plants)
        java.util.List<PlantType> chosenPlants = currentGameData.getChosenPlants();
        if (chosenPlants == null || chosenPlants.isEmpty()) {
            sb.append("No plants chosen for this level.\n");
        } else {
            for (PlantType plantType : chosenPlants) {
                sb.append(buildPlantStatusText(plantType, currentSun, currentTick));
            }
        }

        return sb.toString();
    }

    /** ریچارج مؤثر کارت با احتساب آپگرید لول ۳ مینت‌ها (Cooldown -5s) */
    private int effectiveRechargeTicks(PlantType type) {
        // Cheat remove-cooldown: all cooldowns are always 0 for this game round
        if (currentGameData != null && currentGameData.isCooldownsRemoved()) return 0;
        int ticks = type.getRechargeTicks();
        Player player = GeneralApp.getCurrentPlayer();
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
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int xPosition = Integer.parseInt(GameMenuCommands.SHOW_TILE_STATUS.getGroup(Input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.SHOW_TILE_STATUS.getGroup(Input, "y"));
        Tile tile = currentGameData.findTile(yPosition, xPosition); // doc convention: xPosition = column, yPosition = row

        if (tile == null) return GameMechanismErrors.INVALID_LOCATION.getString();

        return service.getFormattedTileStatus(tile);
    }

    public String feedPlant(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        //left
        int xPosition = Integer.parseInt(GameMenuCommands.FEED_PLANT.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.FEED_PLANT.getGroup(input, "y"));

        Tile targetTile = currentGameData.findTile(yPosition, xPosition); // doc convention: xPosition = column, yPosition = row

        if ((targetTile == null) || (targetTile.getPlant() == null)) {
            return GameMenuMessages.INVALID_LOCATION.getFormatted();
        }

        Plant targetPlant = targetTile.getPlant();
        if (targetPlant == null) {
            return GameMenuMessages.NO_PLANT_IN_TILE.getFormatted();
        }

        if (currentGameData.getPlantFoodCount() <= 0) {
            return GameMenuMessages.NOT_ENOUGH_PLANT_FOOD.getFormatted();
        }

        if (!targetPlant.hasFoodEffect()) {
            return GameMenuMessages.PLANT_HAS_NO_FOOD_EFFECT.getFormatted();
        }
        currentGameData.decreasePlantFood();

        targetPlant.activatePlantFood();

        return GameMenuMessages.PLANT_FED.getFormatted();
    }

    public String advanceTime(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int tick = Integer.parseInt(GameMenuCommands.ADVANCE_TIME.getGroup(input, "count"));
        gameEngine.setTick(tick);
        currentGameData.getCurrGame().setElapsedTick(currentGameData.getElapsedTick() + tick);
        String result = gameEngine.run();
        if (currentGameData.getCurrGame().isGameOver()) {
            Player player = GeneralApp.getCurrentPlayer();
            Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
            if (player != null && chapter != null) new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), currentGameData.getCurrGame().getChapterLevel());
            if (player != null) { player.increaseGamesPlayed(); new PlayerSessionService().persistCurrentPlayer(); }
        }
        return normalizeAdvanceTimeOutput(result);
    }

    /**
     * advance time output cleanup: every message on exactly one line with no
     * blank lines in between; when there is no message an empty string is
     * returned so the view's println shows a single new line.
     */
    private String normalizeAdvanceTimeOutput(String raw) {
        if (raw == null) return "";
        StringBuilder cleaned = new StringBuilder();
        for (String line : raw.split("\n")) {
            String trimmedLine = line.replace("\r", "").trim();
            if (trimmedLine.isEmpty()) continue;
            if (cleaned.length() > 0) cleaned.append('\n');
            cleaned.append(trimmedLine);
        }
        return cleaned.toString();
    }

    /** وضعیت ماشین چمن‌زنی هر ردیف برای show map */
    private String getLawnMowerMark(int row) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "(?   ) ";
        for (models.gameModels.entities.LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "(X   ) ";
                return mower.isActive() ? "(~M  ) " : "(M   ) ";
            }
        }
        return "(X   ) "; // ماشین از لیست حذف شده = مصرف‌شده
    }

    public String saveGame() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        // Score game is a daily one-shot run - it cannot be saved/resumed
        if (currentGameData.getCurrGame() != null && currentGameData.getCurrGame().isScoreGame())
            return GameMenuMessages.SCORE_GAME_NOT_SAVABLE.getFormatted();
        return new PlayerSessionService().saveCurrentGame();
    }

    public String exitGameMenu() {
        String saveMessage =  "";//saveGame();
        new PlayerSessionService().persistCurrentPlayer();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
        GeneralApp.getInstance().setCurrentGameData(null);
        return saveMessage + "\n" + MenuMessages.EXITED_TO.getFormatted(MenuMode.MAIN_MENU.name());
    }

    private String tryLoadSavedGame(String chapterName, int level) {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return "";
        PlayerSessionService sessionService = new PlayerSessionService();
        if (!sessionService.hasSavedGame(player, chapterName, level)) return "";
        CurrentGameData loaded = sessionService.loadSavedGame(player, chapterName, level);
        if (loaded == null) return "";
        // plant foods bought after saving also enter the resumed game's storage (max 3)
        if (loaded.absorbPurchasedPlantFood(player)) {
            sessionService.persistCurrentPlayer();
        }
        refreshCurrentGame();
        return GameMenuMessages.SAVED_GAME_LOADED_FOR.getFormatted(chapterName, level);
    }

}
