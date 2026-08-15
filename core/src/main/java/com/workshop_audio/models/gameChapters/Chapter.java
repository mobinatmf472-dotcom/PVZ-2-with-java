package com.workshop.models.gameChapters;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.enums.GameStrategyType;

import java.util.ArrayList;
import java.util.List;

public abstract class Chapter {

    public static final int LEVELS_PER_CHAPTER = 4;

    public static final int IMPLEMENTED_LEVELS = 3;

    private final String chapterName;
    private final int chapterNumber;

    private final List<Game> gamesChapter = new ArrayList<>();

    private int currentLevel = 1;

    private int completedLevels = 0;

    private Chapter nextChapter;

    private boolean unlocked;

    private int killedZombies;

    protected Chapter(String chapterName, int chapterNumber, boolean unlocked) {
        this.chapterName = chapterName;
        this.chapterNumber = chapterNumber;
        this.unlocked = unlocked;
    }

    // لول خواسته‌شده را همراه نقشه و موج‌های زامبی می‌سازد
    public Game buildLevel(int level) {
        if (level < 1 || level > LEVELS_PER_CHAPTER) {
            throw new IllegalArgumentException("Level must be between 1 and " + LEVELS_PER_CHAPTER);
        }

        Game game = new Game(
                new ArrayList<>(getAllowedZombies(level)),
                new ArrayList<>(),
                chapterNumber,
                level,
                getStrategyType(level)
        );

        configureSpecialLevel(game, level);

        game.setAllowedPlants(new ArrayList<>(getAllowedPlants(level)));

        CurrentGameData gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);

        int[] waveCosts = getWaveCosts(level);
        for (int index = 0; index < waveCosts.length; index++) {
            game.getWaves().add(new Wave(waveCosts[index], index));
        }

        setUpLevelGround(game, level);

        if (game.getGameStrategy() != null) {
            game.getGameStrategy().setUpSurrounding();
        }
        game.setSurroundingSetUp(true);

        gamesChapter.add(game);
        return game;
    }

    protected abstract List<ZombieType> getAllowedZombies(int level);

    protected abstract List<PlantType> getAllowedPlants(int level);

    protected abstract int[] getWaveCosts(int level);

    protected abstract GameStrategyType getStrategyType(int level);

    protected abstract void setUpLevelGround(Game game, int level);

    public void completeCurrentLevel() {
        completedLevels = Math.max(completedLevels, currentLevel);
        if (currentLevel < IMPLEMENTED_LEVELS) {
            currentLevel++;
        } else if (nextChapter != null) {
            nextChapter.setUnlocked(true);
        }
    }

    public boolean isLevelUnlocked(int level) {
        return unlocked && level <= completedLevels + 1;
    }

    public String getChapterName() { return chapterName; }
    public int getChapterNumber() { return chapterNumber; }
    public List<Game> getGamesChapter() { return gamesChapter; }

    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }

    public int getCompletedLevels() { return completedLevels; }
    public void setCompletedLevels(int completedLevels) { this.completedLevels = completedLevels; }

    public Chapter getNextChapter() { return nextChapter; }
    public void setNextChapter(Chapter nextChapter) { this.nextChapter = nextChapter; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public int getKilledZombies() { return killedZombies; }
    public void increaseKilledZombies() { this.killedZombies++; }

    protected void configureSpecialLevel(Game game, int level) {
    }

    public void setKilledZombies(int killedZombies) {
        this.killedZombies = killedZombies;
    }
}
