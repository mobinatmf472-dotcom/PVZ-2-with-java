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
        dto.mioPointPlayed = player.hasPlayedMioPoint();
        // 🌟 باگ‌فیکس سیو: تنظیمات بازیکن (سختی، سرعت بازی، گرید، دیباگ) هم ذخیره می‌شود
        if (player.getRamApp() != null) {
            dto.hardness = player.getRamApp().getHardness();
            dto.gameSpeed = player.getRamApp().getGameSpeed();
            dto.showGrid = player.getRamApp().isShowGrid();
            dto.debugMode = player.getRamApp().isDebugMode();
        }
        dto.openedPlants.addAll(player.getOpenedPlants());
        dto.openedZombies.addAll(player.getOpenedZombies());
        dto.seedPackets.addAll(player.getSeedPackets());
        dto.plantLevels.putAll(player.getPlantLevels());
        // 🌟 باگ‌فیکس سیو (درخواست کاربر): هیچ اسنپ‌شاتی از وضعیتِ زنده‌ی بازی داخل فایل سیو
        // نوشته نمی‌شود. فقط «پیشرفت بازیکن» ذخیره می‌شود، پس dto.activeGameSaves عمدا خالی می‌ماند.
        if (player.getChapterProgress() != null) dto.chapterProgress.putAll(player.getChapterProgress());

        // 🌟 باگ‌فیکس سیو: پیشرفت مینی‌گیم‌ها هم باید داخل فایل سیو برود
        if (player.getMiniGameProgress() != null) dto.miniGameProgress.putAll(player.getMiniGameProgress());

        // 🌟 باگ‌فیکس سیو: پیشرفت کوئست‌ها (درصد، کامل‌شدن، پاداشِ گرفته‌شده) + تاریخِ کوئست‌های روزانه
        if (player.getQuestProgress() != null) dto.questProgress.addAll(player.getQuestProgress());
        dto.questDailyDate = player.getQuestDailyDate();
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
        player.setMioPointPlayed(dto.mioPointPlayed);
        if (dto.openedPlants != null) for (PlantType plantType : dto.openedPlants) player.unlockPlant(plantType);
        if (dto.openedZombies != null) for (ZombieType plantType2 : dto.openedZombies) player.unlockZombie(plantType2);
        if (dto.seedPackets != null) player.getSeedPackets().addAll(dto.seedPackets);
        if (dto.plantLevels != null) player.getPlantLevels().putAll(dto.plantLevels);
        if (dto.chapterProgress != null) player.getChapterProgress().putAll(dto.chapterProgress);

        // 🌟 باگ‌فیکس سیو: برگرداندن پیشرفت مینی‌گیم‌ها هنگام لود سشن بعدی
        if (dto.miniGameProgress != null) player.getMiniGameProgress().putAll(dto.miniGameProgress);
        // 🌟 باگ‌فیکس سیو: برگرداندن پیشرفتِ کوئست‌ها
        if (dto.questProgress != null) player.setQuestProgress(dto.questProgress);
        player.setQuestDailyDate(dto.questDailyDate);
        if (player.getRamApp() != null) {
            player.getRamApp().setHardness(dto.hardness);
            player.getRamApp().setGameSpeed(dto.gameSpeed <= 0 ? 1 : dto.gameSpeed);
            player.getRamApp().setShowGrid(dto.showGrid);
            player.getRamApp().setDebugMode(dto.debugMode);
            // اسنپ‌شات‌های باقی‌مانده در فایل‌های سیوِ قدیمی نادیده گرفته می‌شوند تا مرحله از اول شروع شود
            player.getRamApp().getActiveGameSaves().clear();
        }
        return player;
    }
}
