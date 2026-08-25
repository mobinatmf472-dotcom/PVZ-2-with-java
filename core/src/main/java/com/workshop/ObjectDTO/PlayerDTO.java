package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import java.util.*;

public class PlayerDTO {
    public String username;
    public String passwordHash;
    public String nickname;
    public String email;
    public String gender;
    public int securityQuestionNumber;
    public String securityAnswer;
    public int coins;
    public int diamonds;
    public int pots;
    public int foodEffectsHave;
    public int gamesPlayed;
    public int levelsPassed;
    public int highestMewpoint;
    // بازی امتیازی تحت شبکه: false یعنی هنوز MioPoint بازی نکرده و نباید امتیازی در ستون My Point داشته باشد
    public boolean mioPointPlayed = false;
    public int passedMinigames;
    public int lastCompletedChapter;
    public int lastCompletedLevel;
    public int dailyQuestsDone;
    public int otherQuestsDone;
    public int hardness = 3;
    public List<PlantType> openedPlants = new ArrayList<>();
    public List<ZombieType> openedZombies = new ArrayList<>();
    public List<PlantType> seedPackets = new ArrayList<>();
    public Map<PlantType, Integer> plantLevels = new HashMap<>();
    public List<GameSaveDTO> activeGameSaves = new ArrayList<>();
    public Map<String, ChapterProgressDTO> chapterProgress = new HashMap<>();
    public Map<String, Integer> miniGameProgress = new HashMap<>();

    // 🌟 باگ‌فیکس سیو: تنظیمات بازیکن و پیشرفتِ کوئست‌ها هم داخل فایل سیو ذخیره می‌شوند.
    // (activeGameSaves فقط برای سازگاری با فایل‌های سیوِ قدیمی مانده و دیگر پر نمی‌شود)
    public int gameSpeed = 1;
    public boolean showGrid = false;
    public boolean debugMode = false;
    public List<com.workshop.ObjectDTO.QuestProgressDTO> questProgress = new ArrayList<>();
    public String questDailyDate;

}
