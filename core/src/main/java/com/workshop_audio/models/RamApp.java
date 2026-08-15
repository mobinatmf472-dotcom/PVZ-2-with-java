package com.workshop.models;

import com.workshop.models.quests.Quest;
import com.workshop.ObjectDTO.GameSaveDTO;

import java.util.ArrayList;
import java.util.List;

public class RamApp {

    private int hardness = 3;
    private int gameSpeed = 1; // 1..3, phase 2 setting: how fast the game progresses
    private boolean showGrid = false; // phase 2 setting: draw red grid lines on the lawn
    private boolean debugMode = false; // phase 2 setting: reveal cheat buttons in-game
    private Game currentGame;
    private ArrayList<Quest> quests;
    private List<GameSaveDTO> activeGameSaves = new ArrayList<>();

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
    }

    public int getHardness() {
        return hardness;
    }

    public void setHardness(int hardness) {
        if (hardness >= 1 && hardness <= 5) this.hardness = hardness;
    }

    public int getGameSpeed() {
        return gameSpeed;
    }

    public void setGameSpeed(int gameSpeed) {
        if (gameSpeed >= 1 && gameSpeed <= 3) this.gameSpeed = gameSpeed;
    }

    public boolean isShowGrid() {
        return showGrid;
    }

    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
    }

    public boolean isDebugMode() {
        return debugMode;
    }

    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }

    public List<GameSaveDTO> getActiveGameSaves() { return activeGameSaves; }

    public GameSaveDTO findActiveGameSave(String chapterName, int level) {
        if (chapterName == null) return null;
        for (GameSaveDTO save : activeGameSaves) {
            if (save != null
                    && save.chapterLevel == level && chapterName.equalsIgnoreCase(save.chapterName)) return save;
        }
        return null;
    }

    public void putActiveGameSave(GameSaveDTO save) {
        if (save == null) return;
        removeActiveGameSave(save.chapterName, save.chapterLevel);
        activeGameSaves.add(save);
    }

    public boolean removeActiveGameSave(String chapterName, int level) {
        return activeGameSaves.removeIf(element -> element != null && element.chapterLevel == level
                && chapterName != null && chapterName.equalsIgnoreCase(element.chapterName));
    }

}
