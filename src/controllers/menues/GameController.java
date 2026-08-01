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
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import services.GameMechanismServices;
import services.GameInfoStringService;
import services.PlayerSessionService;
import models.Player;
import models.enums.MenuMode;

import java.util.ArrayList;
import java.util.Random;

import models.enums.messages.GameMenuMessages;

public class GameController {

    private CurrentGameData currentGameData;
    private PlantFactory plantFactory = new PlantFactory();
    private GameMechanismServices service = new GameMechanismServices();
    private GameInfoStringService infoService = new GameInfoStringService();
    private GameEngine gameEngine;

    private boolean ensureActiveGame() {
        service.refreshCurrentGame(this);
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
                boolean matchesTargetTile = sun.getTile() != null
                        && sun.getTile().getCol() == xPosition && sun.getTile().getRow() == yPosition;
                if (matchesTargetTile || (sun.getColumn() == xPosition && sun.getRow() == yPosition)) {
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
        return GameMechanismMessages.SUNS_CHEAT_ADDED.getFormatted(count);
    }

    public String cheatRemoveCooldown() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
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

    // zombie functions
    public String zombiesInfo() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        return infoService.buildZombiesInfo(currentGameData);
    }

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

    // change the level & the chapter
    public String showChapters() { return AdventureManager.getInstance().showChapters(); }

    public String enterChapter(String input) {
        String name = GameMenuCommands.ENTER_CHAPTER.getGroup(input, "chaptername");
        int level = Integer.parseInt(GameMenuCommands.ENTER_CHAPTER.getGroup(input, "level"));
        String result = AdventureManager.getInstance().enterChapter(name, level);
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        service.refreshCurrentGame(this);
        if (chapter != null && result.startsWith("Entered ")) {
            String loadMessage = service.tryLoadSavedGame(chapter.getChapterName(), level, this);
            if (!loadMessage.isEmpty()) { // load the saved game
                result += "\n" + loadMessage;
                GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);
            } else { // no save
                GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);
                result += "\n" + GameChapterMenuMessages.NO_SAVED_GAME.getFormatted();
            }
        }
        return result;
    }

    public String enterScoreGame() {
        java.util.List<ZombieType> allZombies = new ArrayList<>();
        for (ZombieType zombieType : ZombieType.values()) {
            if (zombieType.getWaveCost() > 0) allZombies.add(zombieType);
        }

        models.Game game = new models.Game(allZombies, new ArrayList<>(), 0, 0,
                models.gameModels.enums.GameStrategyType.NORMAL);
        game.setScoreGame(true);
        game.setAllowedPlants(new ArrayList<>(java.util.Arrays.asList(PlantType.values())));
        CurrentGameData gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);

        java.time.LocalDate today = java.time.LocalDate.now();
        long dateSeed = today.getYear() * 10000L + today.getMonthValue() * 100L + today.getDayOfMonth();
        models.gameModels.Wave.setScoreRandom(new Random(dateSeed));
        int[] waveCosts = {2000, 2500, 3000, 3500};
        for (int index = 0; index < waveCosts.length; index++) {
            game.getWaves().add(new models.gameModels.Wave(waveCosts[index], index));
        }
        models.gameModels.Wave.setScoreRandom(null);

        game.setSurroundingSetUp(true);

        services.MioPointService.startNewRun();
        service.refreshCurrentGame(this);
        GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);

        return GameMenuMessages.SCORE_GAME_ENTERED.getFormatted()
                + GameChapterMenuMessages.NO_SAVED_GAME.getFormatted();
    }

    public String completeLevelCheat() {
        Player player = GeneralApp.getCurrentPlayer();
        CurrentGameData activeData = CurrentGameData.getCurrentGameData();
        if (activeData != null && activeData.getCurrGame() != null && activeData.getCurrGame().isScoreGame()) {
            // Score game: no chapter progression; report the run score instead
            String scoreReport = "you won\n" + services.MioPointService.finalizeRun();
            if (player != null) player.increaseGamesPlayed();
            new PlayerSessionService().persistCurrentPlayer();
            GeneralApp.getInstance().setCurrentGameData(null);
            service.refreshCurrentGame(this);
            GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
            return scoreReport;
        }
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        int level = chapter != null ? chapter.getCurrentLevel() : -1;
        if (player != null && chapter != null) new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), level);
        if (player != null) { player.increaseGamesPlayed(); player.increaseLevelsPassed(); }
        // record for use in leaderboard
        if (player != null && chapter != null) player.recordLevelCompletion(chapter.getChapterNumber(), level);

        String result = AdventureManager.getInstance().completeCurrentLevel();
        new services.AdventureProgressService().saveAdventureProgressToPlayer();
        new PlayerSessionService().persistCurrentPlayer();
        service.refreshCurrentGame(this);
        GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
        return result;
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        return infoService.buildMapText(currentGameData);
    }


    public int ShowSunAmount() {
        if (!ensureActiveGame()) return 0;
        return currentGameData.getSunAmount();
    }

    public String releaseNuke() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        ArrayList<Zombie> zombies = currentGameData.getZombies();
        for (int index = zombies.size() - 1; index >= 0; index--) {
            zombies.get(index).dying();
        }
        currentGameData.cleanupDeadEntities();
        return CurrentGameData.drainMessages();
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

        Plant newPlant;
        PlantType effectiveType = type;
        if (type == PlantType.IMITATER) {
            PlantType copiedType = currentGameData.getImitaterCopiedType();
            if (copiedType == null) return GameMechanismErrors.NOT_CHOSEN.getString();
            newPlant = plantFactory.createImitaterPlant(copiedType);
            effectiveType = copiedType;
        } else {
            newPlant = plantFactory.createNewPlant(type);
        }

        if (!service.hasEnoughSun(currentGameData.getSunAmount(), newPlant.getSunCost()))
            return GameMechanismErrors.NOT_ENOUGH_SUN.getString();

        int lastPlantedTick = currentGameData.getLastPlantingTicks().getOrDefault(type.getPlantName(), -100000);
        if (!service.isCooldownFinished(currentGameData.getElapsedTick(),
                lastPlantedTick, service.effectiveRechargeTicks(effectiveType, currentGameData)))
            return GameMechanismErrors.PLANT_ON_COOLDOWN.getString();

        boolean tileISOutOfWorld = service.tileIsOutOfWorld(tile);
        if(tileISOutOfWorld) return GameMechanismErrors.INVALID_LOCATION.getString();

        boolean canPlant = service.checkCanPlant(newPlant, tile);
        if (!canPlant)
            return GameMechanismErrors.TILE_IS_FULL.getString();

        service.addPlant(newPlant, tile, currentGameData);
        currentGameData.decreaseSun(newPlant.getSunCost());

        // update for cooldown system
        currentGameData.getLastPlantingTicks().put(type.getPlantName(), currentGameData.getElapsedTick());

        // ... for quests
        currentGameData.recordPlanting(type, tile.getRow(), tile.getCol());

        // do the plant on plant family
        newPlant.onPlanted();

        // Boost (choose-plant menu): boosted plant types get their plant food effect in planting
        if (currentGameData.isBoosted(type)) {
            newPlant.activateFoodEffect(0);
        }

        return GameMechanismMessages.PLANT_PLANTED.getFormatted();
    }

    public String pluckPlant(String input) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        int xPosition = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "x"));
        int yPosition = Integer.parseInt(GameMenuCommands.PLUCK_PLANT.getGroup(input, "y"));

        Tile tile = currentGameData.findTile(yPosition, xPosition);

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
        return infoService.buildPlantsStatusText(currentGameData);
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

        Tile targetTile = currentGameData.findTile(yPosition, xPosition);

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
        return service.normalizeAdvanceTimeOutput(result);
    }

    public String saveGame() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        if (currentGameData.getCurrGame() != null && currentGameData.getCurrGame().isScoreGame())
            return GameMenuMessages.SCORE_GAME_NOT_SAVABLE.getFormatted();
        return new PlayerSessionService().saveCurrentGame();
    }

    public String exitGameMenu() {
        String saveMessage =  ""; //saveGame();
        new PlayerSessionService().persistCurrentPlayer();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
        GeneralApp.getInstance().setCurrentGameData(null);
        return saveMessage + "\n" + MenuMessages.EXITED_TO.getFormatted(MenuMode.MAIN_MENU.name());
    }

    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public GameEngine getGameEngine() {
        return gameEngine;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }
}
