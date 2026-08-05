package com.workshop.dataBase;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

public class PlayerSaveMapper {
    public static PlayerDTO toDTO(Player player) {
        PlayerDTO dto = new PlayerDTO();
        dto.username = player.getUsername();
        dto.passwordHash = player.getPasswordHash();
        dto.nickname = player.getNickname();
        dto.email = player.getEmail();
        dto.gender = player.getGender();
        dto.securityQuestionNumber = player.getSecurityQuestionNumber();
        dto.securityAnswer = player.getSecurityAnswer();
        dto.coins = player.getCoins();
        dto.diamonds = player.getDiamonds();
        dto.pots = player.getPots();
        dto.passedMinigames = player.getPassedMinigames();
        dto.lastCompletedChapter = player.getLastCompletedChapter();
        dto.lastCompletedLevel = player.getLastCompletedLevel();
        dto.dailyQuestsDone = player.getDailyQuestsDone();
        dto.otherQuestsDone = player.getOtherQuestsDone();
        dto.foodEffectsHave = player.getFoodEffectsHave();
        dto.gamesPlayed = player.getGamesPlayed();
        dto.levelsPassed = player.getLevelsPassed();
        dto.highestMewpoint = player.getHighestMewpoint();
        dto.hardness = player.getRamApp() != null ? player.getRamApp().getHardness() : 3;
        dto.openedPlants.addAll(player.getOpenedPlants());
        dto.openedZombies.addAll(player.getOpenedZombies());
        dto.seedPackets.addAll(player.getSeedPackets());
        dto.plantLevels.putAll(player.getPlantLevels());
        if (player.getRamApp() != null) dto.activeGameSaves.addAll(player.getRamApp().getActiveGameSaves());
        if (player.getChapterProgress() != null) dto.chapterProgress.putAll(player.getChapterProgress());

        // 🌟 باگ‌فیکس سیو: پیشرفت مینی‌گیم‌ها هم باید داخل فایل سیو برود
        if (player.getMiniGameProgress() != null) dto.miniGameProgress.putAll(player.getMiniGameProgress());
        return dto;
    }

    public static Player fromDTO(PlayerDTO dto) {
        Player player = new Player(dto.username, dto.passwordHash, dto.nickname, dto.email, dto.gender);
        player.setSecurityQuestionNumber(dto.securityQuestionNumber);
        player.setSecurityAnswer(dto.securityAnswer);
        player.setCoins(dto.coins);
        player.setDiamonds(dto.diamonds);
        player.setPots(dto.pots);
        player.setPassedMinigames(dto.passedMinigames);
        player.setLastCompletedChapter(dto.lastCompletedChapter);
        player.setLastCompletedLevel(dto.lastCompletedLevel);
        player.setDailyQuestsDone(dto.dailyQuestsDone);
        player.setOtherQuestsDone(dto.otherQuestsDone);
        player.setFoodEffectsHave(dto.foodEffectsHave);
        player.setGamesPlayed(dto.gamesPlayed);
        player.setLevelsPassed(dto.levelsPassed);
        player.setHighestMewpoint(dto.highestMewpoint);
        if (dto.openedPlants != null) for (PlantType plantType : dto.openedPlants) player.unlockPlant(plantType);
        if (dto.openedZombies != null) for (ZombieType plantType2 : dto.openedZombies) player.unlockZombie(plantType2);
        if (dto.seedPackets != null) player.getSeedPackets().addAll(dto.seedPackets);
        if (dto.plantLevels != null) player.getPlantLevels().putAll(dto.plantLevels);
        if (dto.chapterProgress != null) player.getChapterProgress().putAll(dto.chapterProgress);

        // 🌟 باگ‌فیکس سیو: برگرداندن پیشرفت مینی‌گیم‌ها هنگام لود سشن بعدی
        if (dto.miniGameProgress != null) player.getMiniGameProgress().putAll(dto.miniGameProgress);
        if (player.getRamApp() != null) {
            player.getRamApp().setHardness(dto.hardness);
            if (dto.activeGameSaves != null) player.getRamApp().getActiveGameSaves().addAll(dto.activeGameSaves);
        }
        return player;
    }
}
