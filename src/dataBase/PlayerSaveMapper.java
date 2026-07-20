package dataBase;

import ObjectDTO.PlayerDTO;
import models.Player;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

public class PlayerSaveMapper {
    public static PlayerDTO toDTO(Player p) {
        PlayerDTO dto = new PlayerDTO();
        dto.username = p.getUsername();
        dto.passwordHash = p.getPasswordHash();
        dto.nickname = p.getNickname();
        dto.email = p.getEmail();
        dto.gender = p.getGender();
        dto.securityQuestionNumber = p.getSecurityQuestionNumber();
        dto.securityAnswer = p.getSecurityAnswer();
        dto.coins = p.getCoins();
        dto.diamonds = p.getDiamonds();
        dto.pots = p.getPots();
        dto.passedMinigames = p.getPassedMinigames();
        dto.lastCompletedChapter = p.getLastCompletedChapter();
        dto.lastCompletedLevel = p.getLastCompletedLevel();
        dto.dailyQuestsDone = p.getDailyQuestsDone();
        dto.otherQuestsDone = p.getOtherQuestsDone();
        dto.foodEffectsHave = p.getFoodEffectsHave();
        dto.gamesPlayed = p.getGamesPlayed();
        dto.levelsPassed = p.getLevelsPassed();
        dto.highestMewpoint = p.getHighestMewpoint();
        dto.hardness = p.getRamApp() != null ? p.getRamApp().getHardness() : 3;
        dto.openedPlants.addAll(p.getOpenedPlants());
        dto.openedZombies.addAll(p.getOpenedZombies());
        dto.seedPackets.addAll(p.getSeedPackets());
        dto.plantLevels.putAll(p.getPlantLevels());
        if (p.getRamApp() != null) dto.activeGameSaves.addAll(p.getRamApp().getActiveGameSaves());
        if (p.getChapterProgress() != null) dto.chapterProgress.putAll(p.getChapterProgress());

        // 🌟 باگ‌فیکس سیو: پیشرفت مینی‌گیم‌ها هم باید داخل فایل سیو برود
        if (p.getMiniGameProgress() != null) dto.miniGameProgress.putAll(p.getMiniGameProgress());
        return dto;
    }

    public static Player fromDTO(PlayerDTO dto) {
        Player p = new Player(dto.username, dto.passwordHash, dto.nickname, dto.email, dto.gender);
        p.setSecurityQuestionNumber(dto.securityQuestionNumber);
        p.setSecurityAnswer(dto.securityAnswer);
        p.setCoins(dto.coins);
        p.setDiamonds(dto.diamonds);
        p.setPots(dto.pots);
        p.setPassedMinigames(dto.passedMinigames);
        p.setLastCompletedChapter(dto.lastCompletedChapter);
        p.setLastCompletedLevel(dto.lastCompletedLevel);
        p.setDailyQuestsDone(dto.dailyQuestsDone);
        p.setOtherQuestsDone(dto.otherQuestsDone);
        p.setFoodEffectsHave(dto.foodEffectsHave);
        p.setGamesPlayed(dto.gamesPlayed);
        p.setLevelsPassed(dto.levelsPassed);
        p.setHighestMewpoint(dto.highestMewpoint);
        if (dto.openedPlants != null) for (PlantType t : dto.openedPlants) p.unlockPlant(t);
        if (dto.openedZombies != null) for (ZombieType t : dto.openedZombies) p.unlockZombie(t);
        if (dto.seedPackets != null) p.getSeedPackets().addAll(dto.seedPackets);
        if (dto.plantLevels != null) p.getPlantLevels().putAll(dto.plantLevels);
        if (dto.chapterProgress != null) p.getChapterProgress().putAll(dto.chapterProgress);

        // 🌟 باگ‌فیکس سیو: برگرداندن پیشرفت مینی‌گیم‌ها هنگام لود سشن بعدی
        if (dto.miniGameProgress != null) p.getMiniGameProgress().putAll(dto.miniGameProgress);
        if (p.getRamApp() != null) {
            p.getRamApp().setHardness(dto.hardness);
            if (dto.activeGameSaves != null) p.getRamApp().getActiveGameSaves().addAll(dto.activeGameSaves);
        }
        return p;
    }
}
