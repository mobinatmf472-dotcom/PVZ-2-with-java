package com.workshop.models;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.List;

public class Game {

    public static final int ROWS = 5;
    public static final int PLAYABLE_COLS = 9;
    public static final int TOTAL_COLS = 10;

    // Conversion factor between the old tick-based simulation and the new
    // delta-time (seconds) based one: 10 ticks == 1 second.
    public static final float TICKS_PER_SECOND = 10f;

    private Tile[][] gameplay;
    private int chapterLevel, chapter;
    private List<ZombieType> allowedZombies;
    private List<PlantType> allowedPlants = new ArrayList<>();
    private List<Sun> gameSuns = new ArrayList<>();
    private float elapsedTime; // was elapsedTick (int)
    private List<Wave> waves;

    private GameStrategyType strategyType;

    private SpecialLevelType specialLevelType = SpecialLevelType.NONE;
    private int timedWarTargetKills;
    private float timedWarDurationSeconds; // was timedWarDurationTicks (10 ticks = 1 second)
    private int maxPlantLosses;

    public SpecialLevelType getSpecialLevelType() { return specialLevelType; }
    public void setSpecialLevelType(SpecialLevelType specialLevelType) { this.specialLevelType = specialLevelType; }
    public int getTimedWarTargetKills() { return timedWarTargetKills; }
    public void setTimedWarTargetKills(int timedWarTargetKills) { this.timedWarTargetKills = timedWarTargetKills; }
    public float getTimedWarDurationSeconds() { return timedWarDurationSeconds; }
    public void setTimedWarDurationSeconds(float timedWarDurationSeconds) { this
            .timedWarDurationSeconds = timedWarDurationSeconds; }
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

        for (int index = 0; index < ROWS; index++) {
            for (int innerIndex = 0; innerIndex < TOTAL_COLS; innerIndex++) {
                gameplay[index][innerIndex] = new Tile(TileType.NORMAL, index, innerIndex);
            }
        }

        this.elapsedTime = 0;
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

    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(float elapsedTime) {
        this.elapsedTime = elapsedTime;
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

    public String update(float delta) {
        elapsedTime += delta;
        StringBuilder stringBuilder = new StringBuilder();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();

        if (gameData != null && gameData.getCurrentLivingThings() != null) {
            List<Entity> livingThingsCopy = new ArrayList<>(gameData.getCurrentLivingThings());

            for (Entity entity : livingThingsCopy) {
                if (entity != null) {
                    String updateResult = entity.update(delta);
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
