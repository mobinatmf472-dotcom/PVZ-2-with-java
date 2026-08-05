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

}
