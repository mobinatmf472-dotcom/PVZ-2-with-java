package com.workshop.services;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.RamApp;

public class SettingsService {
    public static final int DEFAULT_DIFFICULTY = 3;

    private RamApp ramApp() {
        Player player = GeneralApp.getCurrentPlayer();
        return player != null ? player.getRamApp() : null;
    }

    public int getCurrentDifficulty() {
        RamApp ram = ramApp();
        return ram != null ? ram.getHardness() : DEFAULT_DIFFICULTY;
    }

    public void updateDifficulty(int level) {
        RamApp ram = ramApp();
        if (ram != null) ram.setHardness(level);
    }

    public int getGameSpeed() {
        RamApp ram = ramApp();
        return ram != null ? ram.getGameSpeed() : 1;
    }

    public void updateGameSpeed(int speed) {
        RamApp ram = ramApp();
        if (ram != null) ram.setGameSpeed(speed);
    }

    public boolean isShowGrid() {
        RamApp ram = ramApp();
        return ram != null && ram.isShowGrid();
    }

    public void setShowGrid(boolean showGrid) {
        RamApp ram = ramApp();
        if (ram != null) ram.setShowGrid(showGrid);
    }

    public boolean isDebugMode() {
        RamApp ram = ramApp();
        return ram != null && ram.isDebugMode();
    }

    public void setDebugMode(boolean debugMode) {
        RamApp ram = ramApp();
        if (ram != null) ram.setDebugMode(debugMode);
    }

}
