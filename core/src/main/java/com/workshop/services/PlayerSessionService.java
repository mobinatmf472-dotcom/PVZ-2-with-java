package com.workshop.services;

import com.workshop.ObjectDTO.GameSaveDTO;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.*;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.net.ServerApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.workshop.models.enums.messages.GameMenuMessages;

public class PlayerSessionService {

    public static final boolean SNAPSHOT_GAME_SAVES_ENABLED = false;

    public Player createNewPlayer(Player player) {
        if (player == null) return null;
        // plant unlocked by default
        player.unlockPlant(PlantType.SUNFLOWER);
        player.unlockPlant(PlantType.PEASHOOTER);

        ServerApi.RegisterResult result = ServerApi.register(PlayerSaveMapper.toDTO(player));
        if (!result.success) {
            System.out.println("[NET] register failed: " + result.error);
            return null;
        }
        return establishSession(PlayerSaveMapper.fromDTO(result.player));
    }

    public Player establishSession(Player player) {
        if (player == null) return null;
        GeneralApp.getInstance().setCurrentPlayer(player);
        new AdventureProgressService().loadAdventureProgressFromPlayer();
        new QuestProgressService().loadQuestProgressFromPlayer(player);
        if (!SNAPSHOT_GAME_SAVES_ENABLED && player.getRamApp() != null) {
            // drop snapshots left over inside old save files
            player.getRamApp().getActiveGameSaves().clear();
        }
        return player;
    }


    public String savePlayerProgress() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return GameMenuMessages.NO_LOGGED_IN_PLAYER.getFormatted();
        collectProgress(player);

        boolean saved = ServerApi.saveProgress(PlayerSaveMapper.toDTO(player));
        if (!saved) {
            return "Error: could not reach server; progress is NOT saved!";
        }
        return GameMenuMessages.PROGRESS_SAVED.getFormatted();
    }

    private void collectProgress(Player player) {
        if (player == null) return;

        new AdventureProgressService().saveAdventureProgressToPlayer();

        new QuestProgressService().saveQuestProgressToPlayer(player);

        CurrentGameData data = GeneralApp.getCurrentGameData();
        if (data != null) unlockSeenObjects(player, data);

        if (MioPointService.isActive()) {
            player.setMioPointPlayed(true);
            if (MioPointService.getScore() > player.getHighestMewpoint()) {
                player.setHighestMewpoint(MioPointService.getScore());
            }
        }

        if (!SNAPSHOT_GAME_SAVES_ENABLED && player.getRamApp() != null) {
            player.getRamApp().getActiveGameSaves().clear();
        }
    }


    public void persistCurrentPlayer() {
        savePlayerProgress();
    }

    public void persistCurrentPlayerAsync() {
        final Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return;
        collectProgress(player);
        final com.workshop.ObjectDTO.PlayerDTO dto = PlayerSaveMapper.toDTO(player);
        Thread saveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ServerApi.saveProgress(dto);
                } catch (Exception exception) {
                    System.err.println("[NET] async save failed: " + exception.getMessage());
                }
            }
        }, "player-save");
        saveThread.setDaemon(true);
        saveThread.start();
    }

    @Deprecated
    public String saveCurrentGame() {
        return savePlayerProgress();
    }

    public boolean hasSavedGame(Player player, String chapterName, int level) {
        if (!SNAPSHOT_GAME_SAVES_ENABLED) return false;
        return player != null && player.getRamApp().findActiveGameSave(chapterName, level) != null;
    }

    public CurrentGameData loadSavedGame(Player player, String chapterName, int level) {
        if (!SNAPSHOT_GAME_SAVES_ENABLED || player == null) return null;
        GameSaveDTO dto = player.getRamApp().findActiveGameSave(chapterName, level);
        if (dto == null) return null;
        CurrentGameData data = GameSaveService.restore(dto);
        player.getRamApp().setCurrentGame(data.getCurrGame());
        return data;
    }

    public void clearSavedGame(Player player, String chapterName, int level) {
        clearSavedGame(player, chapterName, level, true);
    }

    public void clearSavedGame(Player player, String chapterName, int level, boolean persist) {
        if (player == null) return;
        if (player.getRamApp() != null) player.getRamApp().removeActiveGameSave(chapterName, level);
        if (persist) savePlayerProgress();
    }

    public void saveAndLogout() {
        Player player = GeneralApp.getCurrentPlayer();
        savePlayerProgress();
        if (player != null) {
            ServerApi.logout(player.getUsername());
        }
        GeneralApp.getInstance().setCurrentPlayer(null);
        GeneralApp.getInstance().setCurrentGameData(null);
    }

    public List<com.workshop.net.payload.LeaderboardEntry> loadLeaderboard() {
        List<com.workshop.net.payload.LeaderboardEntry> entries =
                new ArrayList<>(ServerApi.fetchLeaderboard());
        entries.sort(Comparator.comparing(entry -> entry.username == null ? "" : entry.username,
                String.CASE_INSENSITIVE_ORDER));
        return entries;
    }

    private void unlockSeenObjects(Player player, CurrentGameData data) {
        if (player == null || data == null) return;
        for (Entity entity : data.getCurrentLivingThings()) {
            if (entity instanceof Plant plant) player.unlockPlant(plant.getPlantType());
            else if (entity instanceof Zombie zombie) player.unlockZombie(zombie.getType());
        }
    }
}
