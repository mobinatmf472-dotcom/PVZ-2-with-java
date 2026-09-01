package com.workshop.controllers.menues;

import com.badlogic.gdx.math.Vector2;
import com.workshop.controllers.GameEngine;
import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.GeneralApp;
import com.workshop.models.enums.commands.GameMenuCommands;
import com.workshop.models.enums.messages.GameChapterMenuMessages;
import com.workshop.models.enums.messages.GameMechanismErrors;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.PlantFoodDrop;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SunOwner;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.multiplayer.MatchSession;
import com.workshop.services.GameMechanismServices;
import com.workshop.services.GameInfoStringService;
import com.workshop.services.PlayerSessionService;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.workshop.models.enums.messages.GameMenuMessages;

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
                if ((matchesTargetTile || (sun.getColumn() == xPosition && sun.getRow() == yPosition))
                        && canCollect(sun)) {
                    String collectResult = sun.collect();
                    if (collectResult != null) questMessages = collectResult;
                    collected = true;
                    break;
                }
            }
        }
        if (collected) {
            return GameMenuMessages.SUN_COLLECTED
                    .getFormatted() + (questMessages.isEmpty() ? "" : "\n" + questMessages);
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
        if (currentGameData.getLastPlantingTimes() != null) {
            currentGameData.getLastPlantingTimes().clear();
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
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);
            } else { // no save
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);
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

        com.workshop.models.Game game = new com.workshop.models.Game(allZombies, new ArrayList<>(), 0, 0,
                com.workshop.models.gameModels.enums.GameStrategyType.NORMAL);
        game.setScoreGame(true);
        game.setAllowedPlants(new ArrayList<>(java.util.Arrays.asList(PlantType.values())));
        CurrentGameData gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);

        java.time.LocalDate today = java.time.LocalDate.now();
        long dateSeed = today.getYear() * 10000L + today.getMonthValue() * 100L + today.getDayOfMonth();
        com.workshop.models.gameModels.Wave.setScoreRandom(new Random(dateSeed));
        int[] waveCosts = {2000, 2500, 3000, 3500};
        for (int index = 0; index < waveCosts.length; index++) {
            game.getWaves().add(new com.workshop.models.gameModels.Wave(waveCosts[index], index));
        }
        com.workshop.models.gameModels.Wave.setScoreRandom(null);

        game.setSurroundingSetUp(true);

        com.workshop.services.MioPointService.startNewRun();
        service.refreshCurrentGame(this);
//        GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);

        return GameMenuMessages.SCORE_GAME_ENTERED.getFormatted()
                + GameChapterMenuMessages.NO_SAVED_GAME.getFormatted();
    }

    public String completeLevelCheat() {
        Player player = GeneralApp.getCurrentPlayer();
        CurrentGameData activeData = CurrentGameData.getCurrentGameData();
        if (activeData != null && activeData.getCurrGame() != null && activeData.getCurrGame().isScoreGame()) {
            // Score game: no chapter progression; report the run score instead
            String scoreReport = "you won\n" + com.workshop.services.MioPointService.finalizeRun();
            if (player != null) player.increaseGamesPlayed();
            new PlayerSessionService().persistCurrentPlayer();
            GeneralApp.getInstance().setCurrentGameData(null);
            service.refreshCurrentGame(this);
//            GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
            return scoreReport;
        }
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        int level = chapter != null ? chapter.getCurrentLevel() : -1;
        if (player != null && chapter != null) new PlayerSessionService().clearSavedGame(player,
                chapter.getChapterName(), level);
        if (player != null) { player.increaseGamesPlayed(); player.increaseLevelsPassed(); }
        // record for use in leaderboard
        if (player != null && chapter != null) player.recordLevelCompletion(chapter.getChapterNumber(), level);

        String result = AdventureManager.getInstance().completeCurrentLevel();
        new com.workshop.services.AdventureProgressService().saveAdventureProgressToPlayer();
        new PlayerSessionService().persistCurrentPlayer();
        service.refreshCurrentGame(this);
//        GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
        return result;
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        return infoService.buildMapText(currentGameData);
    }


    public int showSunAmount() {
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
        Tile tile = currentGameData.findTile(yPosition, xPosition);
        PlantType type = PlantType.fromString(name);
        if (type == null) return GameMechanismErrors.NO_PLANT.getString();
        if (!currentGameData.hasChosen(type)) return GameMechanismErrors.NOT_CHOSEN.getString();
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
        float lastPlantedSeconds = currentGameData.getLastPlantingTimes().getOrDefault(type.getPlantName(), -100000.0f);
        if (!service.isCooldownFinished(currentGameData.getElapsedTime(),
                lastPlantedSeconds, service.effectiveRechargeSeconds(effectiveType, currentGameData)))
            return GameMechanismErrors.PLANT_ON_COOLDOWN.getString();
        if (service.tileIsOutOfWorld(tile)) return GameMechanismErrors.INVALID_LOCATION.getString();
        if (!service.checkCanPlant(newPlant, tile)) return GameMechanismErrors.TILE_IS_FULL.getString();
        service.addPlant(newPlant, tile, currentGameData);
        currentGameData.decreaseSun(newPlant.getSunCost());
        currentGameData.getLastPlantingTimes().put(type.getPlantName(), currentGameData.getElapsedTime());
        currentGameData.recordPlanting(type, tile.getRow(), tile.getCol());
        newPlant.onPlanted();
        if (currentGameData.isBoosted(type)) newPlant.activateFoodEffect(0f);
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
        Tile tile = currentGameData.findTile(yPosition,
                xPosition); // doc convention: xPosition = column, yPosition = row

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

        Plant targetPlant = targetTile.getPlantFoodTarget();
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

    // The terminal "advance time" command is gone: game time is now continuous
    // and driven by libGDX calling GameEngine.update(delta) once per frame.

    // ------------------------------------------------------------------
    // نسخه‌های گرافیکی دستورات کاشت / برداشت / ��ذای گیاه
    // (ورودی مستقیم به‌جای رشته‌ی ترمینال — منطق همان متدهای قبلی است)
    // قرارداد: در صورت موفقیت رشته‌ی خالی و در صورت خطا پیام خطا برمی‌گردد
    // تا GameInputHandler بتواند آن را روی صفحه نشان دهد.
    // ------------------------------------------------------------------
    public String plantPlant(PlantType type, int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        if (type == null) return GameMechanismErrors.NO_PLANT.getString();
        Tile tile = currentGameData.findTile(row, col);
        if (!currentGameData.hasChosen(type)) return GameMechanismErrors.NOT_CHOSEN.getString();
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
        float lastPlantedSeconds = currentGameData.getLastPlantingTimes().getOrDefault(type.getPlantName(), -100000.0f);
        if (!service.isCooldownFinished(currentGameData.getElapsedTime(),
                lastPlantedSeconds, service.effectiveRechargeSeconds(effectiveType, currentGameData)))
            return GameMechanismErrors.PLANT_ON_COOLDOWN.getString();
        if (service.tileIsOutOfWorld(tile)) return GameMechanismErrors.INVALID_LOCATION.getString();
        if (!service.checkCanPlant(newPlant, tile)) return GameMechanismErrors.TILE_IS_FULL.getString();
        service.addPlant(newPlant, tile, currentGameData);
        currentGameData.decreaseSun(newPlant.getSunCost());
        currentGameData.getLastPlantingTimes().put(type.getPlantName(), currentGameData.getElapsedTime());
        currentGameData.recordPlanting(type, tile.getRow(), tile.getCol());
        newPlant.onPlanted();
        if (currentGameData.isBoosted(type)) newPlant.activateFoodEffect(0f);
        return "";
    }

    /**
     * ‫کاشتن از «دست کوزه» (Vase Breaker): بر خلاف plantPlant معمولی، نه هزینه‌ی خورشید داره‬
     * ‫نه کول‌داون - چون از شکستن کوزه به‌دست اومده، نه از پاکت‌های همیشگی.‬
     */
    public String plantFromVaseHand(PlantType type, int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        if (type == null || !currentGameData.getVaseHand().remove(type)) {
            return GameMechanismErrors.NOT_CHOSEN.getString();
        }
        Tile tile = currentGameData.findTile(row, col);
        if (service.tileIsOutOfWorld(tile)) return GameMechanismErrors.INVALID_LOCATION.getString();
        Plant newPlant = plantFactory.createNewPlant(type);
        if (!service.checkCanPlant(newPlant, tile)) {
            currentGameData.getVaseHand().add(type); // برش گردون چون کاشته نشد
            return GameMechanismErrors.TILE_IS_FULL.getString();
        }
        service.addPlant(newPlant, tile, currentGameData);
        newPlant.onPlanted();
        return "";
    }

    /**
     * ‫شکستن یک کوزه با کلیک روی خانه‌اش (برای مینی‌گیم Vase Breaker، طبق همون منطق‬
     * ‫VaseBreakerController.breakVase؛ اینجا هم آورده شده تا صفحه‌ی گرافیکی مشترک گیم اصلی‬
     * ‫(GameView/GameHud/GameInputHandler) بدون نیاز به تغییر معماریش برای این مینی‌گیم هم کار کنه).‬
     */
    public String breakVase(int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        Tile tile = currentGameData.findTile(row, col);
        if (tile == null) return GameMechanismErrors.INVALID_LOCATION.getString();
        com.workshop.models.Vase vase = tile.getVase();
        if (vase == null) return "";
        tile.setVase(null);
        currentGameData.getCurrentLivingThings().remove(vase);

        switch (vase.getType()) {
            case GARGANTUAR_VASE: {
                ZombieType gargType = ZombieType.fromString("gargantuar");
                if (gargType == null) gargType = ZombieType.DEFAULT;
                Zombie gargantuar = ZombieFactory.createNewZombie(gargType, tile);
                if (gargantuar.getPosition() != null) {
                    gargantuar.getPosition().x = col * 100 + 50;
                    gargantuar.getPosition().y = row * 100 + 50;
                }
                gargantuar.setRow(row);
                currentGameData.spawnZombie(gargantuar);
                return "A Gargantuar smashed out of the vase!";
            }
            case PLANT_VASE: {
                java.util.List<PlantType> allowed = currentGameData.getChosenPlants();
                if (allowed == null || allowed.isEmpty()) {
                    allowed = java.util.Arrays.asList(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.REPEATER);
                }
                PlantType wonPlant = allowed.get((int) (Math.random() * allowed.size()));
                currentGameData.getVaseHand().add(wonPlant);
                return "You found a " + wonPlant.getPlantName() + "! Pick it from your hand to plant it.";
            }
            case NORMAL:
            default: {
                Zombie zombie = ZombieFactory.createNewZombie(ZombieType.DEFAULT, tile);
                if (zombie.getPosition() != null) {
                    zombie.getPosition().x = col * 100 + 50;
                    zombie.getPosition().y = row * 100 + 50;
                }
                zombie.setRow(row);
                currentGameData.spawnZombie(zombie);
                return "A zombie was hiding in the vase!";
            }
        }
    }

    /**
     * نسخه‌ی گرافیکی: پرتاب گردوی بولینگ از نوار نقاله (Conveyor Belt) به داخل زمین
     * بر اساس منطق WallNutBowlingController هماهنگ با سیستم GameInputHandler
     */
    public String plantBowlingWallNut(int row, int col, int conveyorIndex) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();

        // ۱. بررسی اینکه آیا واقعاً در مود Wall-nut Bowling هستیم
        if (!(currentGameData.getCurrGame().getGameStrategy() instanceof com.workshop.models.gameStrategies.miniGames.WallNutBowling)) {
            return "This action is only available in Wall-nut Bowling mode!";
        }

        // ۲. محدودیت خط قرمز (گردوها فقط در ستون‌های ۰ تا ۲ قرار می‌گیرند)
        int redLineColumnLimit = 2;
        if (col > redLineColumnLimit) {
            return "You can only plant behind the red line (columns 0 to " + redLineColumnLimit + ")!";
        }

        // ۳. بررسی وضعیت نوار نقاله و معتبر بودن ایندکس انتخاب شده
        com.workshop.models.gameStrategies.miniGames.WallNutBowling strategy =
            (com.workshop.models.gameStrategies.miniGames.WallNutBowling) currentGameData.getCurrGame().getGameStrategy();
        java.util.List<com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (conveyorIndex < 0 || conveyorIndex >= conveyorBelt.size()) {
            return "Invalid conveyor belt item!";
        }

        // ۴. بررسی معتبر بودن کاشی (Tile)
        Tile targetTile = currentGameData.findTile(row, col);
        if (targetTile == null || service.tileIsOutOfWorld(targetTile)) {
            return GameMechanismErrors.INVALID_LOCATION.getString();
        }

        // ۵. دریافت گردو، تنظیم مختصات گرافیکی برای رندر درست در صفحه و استقرار آن در زمین
        com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut nutToPlant = conveyorBelt.get(conveyorIndex);

        if (nutToPlant.getPosition() == null) {
            nutToPlant.setPosition(new Vector2(col * 100 + 50, row * 100 + 50));
        } else {
            nutToPlant.getPosition().x = col * 100 + 50;
            nutToPlant.getPosition().y = row * 100 + 50;
        }

        if (targetTile.getBowlingWallNuts() != null) {
            targetTile.getBowlingWallNuts().add(nutToPlant);
            nutToPlant.setCurrentTile(targetTile);
        }

        // ۶. ثبت گردو در دیتای بازی و حذف آن از نوار نقاله
        currentGameData.registerEntity(nutToPlant);
        conveyorBelt.remove(conveyorIndex);

        return ""; // بازگرداندن استرینگ خالی به معنای موفقیت‌آمیز بودن پرتاب است
    }

    public String pluckPlant(int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        Tile tile = currentGameData.findTile(row, col);
        // ستون فرضیِ اسپاونِ زامبی (اندیسِ Game.PLAYABLE_COLS) قابل‌کاشت/برداشت نیست؛ درست مثل
        // plantPlant، این‌جا هم باید با پیام «تایل وجود ندارد» رد شود، نه این‌که چون findTile برایش
        // یک Tile غیر-null برمی‌گرداند، به‌اشتباه بگوید «گیاهی روی این خانه نیست»
        if (service.tileIsOutOfWorld(tile)) return GameMechanismErrors.INVALID_LOCATION.getString();
        if (tile.getPlant() == null) return GameMechanismErrors.NO_PLANT.getString();
        service.removePlant(tile.getPlant(), tile, currentGameData);
        return "";
    }

    // نسخه‌ی گرافیکی جمع‌کردن خورشید: با کلیک روی خانه‌ای که خورشید روی آن افتاده،
    // آن خورشید از روی صفحه حذف و به میزان مقدارش به sunAmount اضافه می‌شود
    // (منطق واقعی داخل Sun.collect()/CurrentGameData است؛ این متد فقط پل ورودی -> مدل است)
    public boolean collectSunAt(int row, int col) {
        if (!ensureActiveGame()) return false;
        ArrayList<Sun> suns = currentGameData.getSunsOnFloor();
        if (suns == null) return false;
        for (Sun sun : new ArrayList<>(suns)) {
            boolean matchesTargetTile = sun.getTile() != null
                    && sun.getTile().getCol() == col && sun.getTile().getRow() == row;
            if ((matchesTargetTile || (sun.getColumn() == col && sun.getRow() == row)) && canCollect(sun)) {
                sun.collect();
                return true;
            }
        }
        return false;
    }

    private boolean canCollect(Sun sun) {
        if (sun == null || !MatchSession.isInMatch() || sun.getOwner() == SunOwner.NEUTRAL) return true;
        MatchSession session = MatchSession.getCurrent();
        if (session == null) return true;
        if (session.isZombie()) return sun.getOwner() == SunOwner.ZOMBIE;
        return sun.getOwner() == SunOwner.PLANT;
    }

    // نسخه‌ی گرافیکی جمع‌کردن غذای گیاه: با کلیک روی خانه‌ای که غذای گیاه روی آن افتاده،
    // آن غذا از روی صفحه حذف و به میزان یک واحد به plantFoodCount اضافه می‌شود
    // (منطق واقعی داخل PlantFoodDrop.collect()/CurrentGameData است)
    public boolean collectPlantFoodAt(int row, int col) {
        if (!ensureActiveGame()) return false;
        List<PlantFoodDrop> drops = currentGameData.getPlantFoodDrops();
        if (drops == null) return false;
        for (PlantFoodDrop drop : new ArrayList<>(drops)) {
            Tile dropTile = drop.getTile();
            if (dropTile != null && dropTile.getRow() == row && dropTile.getCol() == col) {
                drop.collect();
                return true;
            }
        }
        return false;
    }

    public String feedPlant(int row, int col) {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        Tile targetTile = currentGameData.findTile(row, col);
        if ((targetTile == null) || (targetTile.getPlant() == null))
            return GameMenuMessages.INVALID_LOCATION.getFormatted();
        Plant targetPlant = targetTile.getPlantFoodTarget();
        if (targetPlant == null) return GameMenuMessages.NO_PLANT_IN_TILE.getFormatted();
        if (currentGameData.getPlantFoodCount() <= 0)
            return GameMenuMessages.NOT_ENOUGH_PLANT_FOOD.getFormatted();
        if (!targetPlant.hasFoodEffect())
            return GameMenuMessages.PLANT_HAS_NO_FOOD_EFFECT.getFormatted();
        currentGameData.decreasePlantFood();
        targetPlant.activatePlantFood();
        return "";
    }

    /**
     * دکمه‌ی Save در منوی پاز و دستور «save game».
     * 🌟 باگ‌فیکس سیو: فقط «پیشرفت بازیکن» ذخیره می‌شود (کوئست، کلکشن، سکه، چپتر/لول،
     * مینی‌گیم، میوپوینت و تنظیمات)، نه اسنپ‌شاتِ وضعیتِ مرحله. به همین دلیل در بازیِ
     * امتیازی (Score Game) هم مجاز است و دیگر پیامِ خطا نمی‌دهد.
     */
    public String saveGame() {
        return new PlayerSessionService().savePlayerProgress();
    }

    public String exitGameMenu() {
        String saveMessage =  ""; //saveGame();
        new PlayerSessionService().persistCurrentPlayer();
//        GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
        GeneralApp.getInstance().setCurrentGameData(null);
        return saveMessage;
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
