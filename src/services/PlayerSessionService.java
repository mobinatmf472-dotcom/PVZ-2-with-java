package services;

import ObjectDTO.GameSaveDTO;
import dataBase.UserLoader;
import models.*;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;

import java.util.List;
import models.enums.messages.GameMenuMessages;

public class PlayerSessionService {
    private final UserLoader userLoader = new UserLoader();

    public Player createNewPlayer(Player player) {
        if (player == null) return null;
        // بعد از ثبت‌نام فقط این دو گیاه باز هستند؛ همه زامبی‌ها قفل و دیده‌نشده می‌مانند
        player.unlockPlant(PlantType.SUNFLOWER);
        player.unlockPlant(PlantType.PEASHOOTER);
        userLoader.savePlayer(player);
        GeneralApp.getInstance().setCurrentPlayer(player);
        return player;
    }

    public Player login(String username) {
        Player player = userLoader.loadPlayer(username);
        if (player != null) {
            GeneralApp.getInstance().setCurrentPlayer(player);
            new AdventureProgressService().loadAdventureProgressFromPlayer();
        }
        return player;
    }

    public void persistCurrentPlayer() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) userLoader.savePlayer(player);
    }

    public String saveCurrentGame() {
        Player player = GeneralApp.getCurrentPlayer();
        CurrentGameData data = GeneralApp.getCurrentGameData();
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        if (player == null) return GameMenuMessages.NO_LOGGED_IN_PLAYER.getFormatted();
        if (data == null || data.getCurrGame() == null || chapter == null) return GameMenuMessages.NO_RUNNING_GAME_TO_SAVE.getFormatted();
        GameSaveDTO dto = GameSaveService.createDTO(data, chapter.getChapterName());
        if (dto == null) return GameMenuMessages.NO_RUNNING_GAME_TO_SAVE.getFormatted();
        unlockSeenObjects(player, data);
        player.getRamApp().putActiveGameSave(dto);
        userLoader.savePlayer(player);
        return GameMenuMessages.GAME_SAVED_FOR.getFormatted(dto.chapterName, dto.chapterLevel);
    }

    public boolean hasSavedGame(Player player, String chapterName, int level) {
        return player != null && player.getRamApp().findActiveGameSave(chapterName, level) != null;
    }

    public CurrentGameData loadSavedGame(Player player, String chapterName, int level) {
        if (player == null) return null;
        GameSaveDTO dto = player.getRamApp().findActiveGameSave(chapterName, level);
        if (dto == null) return null;
        CurrentGameData data = GameSaveService.restore(dto);
        player.getRamApp().setCurrentGame(data.getCurrGame());
        return data;
    }

    public void clearSavedGame(Player player, String chapterName, int level) {
        if (player == null) return;
        player.getRamApp().removeActiveGameSave(chapterName, level);
        userLoader.savePlayer(player);
    }

    public void saveAndLogout() {
        saveCurrentGame();
        persistCurrentPlayer();
        GeneralApp.getInstance().setCurrentPlayer(null);
        GeneralApp.getInstance().setCurrentGameData(null);
    }

    public List<Player> loadAllPlayers() { return userLoader.loadAllPlayers(); }

    private void unlockSeenObjects(Player player, CurrentGameData data) {
        if (player == null || data == null) return;
        for (Entity entity : data.getCurrentLivingThings()) {
            if (entity instanceof Plant plant) player.unlockPlant(plant.getPlantType());
            else if (entity instanceof Zombie zombie) player.unlockZombie(zombie.getType());
        }
    }
}
