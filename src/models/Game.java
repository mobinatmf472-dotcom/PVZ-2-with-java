package models;

import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;
import models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.List;

public class Game {

    public static final int ROWS = 5;
    public static final int PLAYABLE_COLS = 9;
    public static final int TOTAL_COLS = 10;

    private Tile[][] gameplay;
    private int chapterLevel, chapter;
    private List<ZombieType> allowedZombies;
    private List<PlantType> allowedPlants = new ArrayList<>();
    private List<Sun> gameSuns = new ArrayList<>();
    private int elapsedTick;
    private List<Wave> waves;

    private GameStrategyType strategyType;

    private SpecialLevelType specialLevelType = SpecialLevelType.NONE;
    private int timedWarTargetKills;
    private int timedWarDurationTicks;
    private int maxPlantLosses;

    public SpecialLevelType getSpecialLevelType() { return specialLevelType; }
    public void setSpecialLevelType(SpecialLevelType specialLevelType) { this.specialLevelType = specialLevelType; }
    public int getTimedWarTargetKills() { return timedWarTargetKills; }
    public void setTimedWarTargetKills(int timedWarTargetKills) { this.timedWarTargetKills = timedWarTargetKills; }
    public int getTimedWarDurationTicks() { return timedWarDurationTicks; }
    public void setTimedWarDurationTicks(int timedWarDurationTicks) { this.timedWarDurationTicks = timedWarDurationTicks; }
    public int getMaxPlantLosses() { return maxPlantLosses; }
    public void setMaxPlantLosses(int maxPlantLosses) { this.maxPlantLosses = maxPlantLosses; }

    private boolean scoreGame = false;
    public boolean isScoreGame() { return scoreGame; }
    public void setScoreGame(boolean scoreGame) { this.scoreGame = scoreGame; }
    private GameStrategy gameStrategy;

    private boolean surroundingSetUp = false;

    public boolean isSurroundingSetUp() { return surroundingSetUp; }

    public void setSurroundingSetUp(boolean surroundingSetUp) { this.surroundingSetUp = surroundingSetUp; }

    private CurrentGameData currentGameData;

    public Game(List<ZombieType> allowedZombies, List<Wave> waves,
                int chapter, int chapterLevel, GameStrategyType strategyType) {
        gameplay = new Tile[ROWS][TOTAL_COLS];

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < TOTAL_COLS; j++) {
                gameplay[i][j] = new Tile(TileType.NORMAL, i, j);
            }
        }

        this.elapsedTick = 0;
        this.chapter = chapter;
        this.chapterLevel = chapterLevel;
        this.allowedZombies = allowedZombies;
        this.waves = waves;

        this.strategyType = (strategyType != null) ? strategyType : GameStrategyType.NORMAL;
        this.gameStrategy = this.strategyType.createStrategy(this);
    }

    public Tile[][] getGameplay() {
        return gameplay;
    }

    public void setGameplay(Tile[][] gameplay) {
        this.gameplay = gameplay;
    }

    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    public int getElapsedTime() {
        return elapsedTick;
    }

    public GameStrategy getGameStrategy() {
        return gameStrategy;
    }

    public GameStrategyType getStrategyType() {
        return strategyType;
    }

    public List<Sun> getSuns() {
        return gameSuns;
    }

    public String update() {
        StringBuilder stringBuilder = new StringBuilder();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();

        if (gameData != null && gameData.getCurrentLivingThings() != null) {
            List<Entity> livingThingsCopy = new ArrayList<>(gameData.getCurrentLivingThings());

            for (Entity entity : livingThingsCopy) {
                if (entity != null) {
                    String updateResult = entity.update();
                    if (updateResult != null && !updateResult.isEmpty()) {
                        stringBuilder.append(updateResult).append("\n");
                    }
                }
            }
        }
        if (gameData != null) syncZombieTiles(gameData);

        return stringBuilder.toString();
    }

    private void syncZombieTiles(CurrentGameData gameData) {
        Tile[][] grid = gameData.getGamePlay();
        if (grid == null) return;
        for (Tile[] rowTiles : grid) {
            for (Tile tile : rowTiles) {
                if (tile != null && tile.getZombies() != null) tile.getZombies().clear();
            }
        }
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie == null || zombie.getHp() <= 0) continue;
            Tile tile = gameData.findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null && !tile.getZombies().contains(zombie)) tile.addZombie(zombie);
        }
    }

    public List<ZombieType> getAllowedZombies() {
        return allowedZombies;
    }

    public List<PlantType> getAllowedPlants() {
        return allowedPlants;
    }

    public void setAllowedPlants(List<PlantType> allowedPlants) {
        this.allowedPlants = (allowedPlants != null) ? allowedPlants : new ArrayList<>();
    }

    public List<Sun> getGameSuns() {
        return gameSuns;
    }

    public int getElapsedTick() {
        return elapsedTick;
    }

    public void setElapsedTick(int elapsedTick) {
        this.elapsedTick = elapsedTick;
    }

    public int getChapterLevel() {
        return chapterLevel;
    }

    public int getChapter() { return chapter; }

    public List<Wave> getWaves() {
        return waves;
    }

    private boolean gameOver = false;

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }
}
