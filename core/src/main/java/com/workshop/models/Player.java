package com.workshop.models;

import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.quests.Quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class Player {
    public Player(){
        ramApp = new RamApp();
    }

    public Player(String username, String passwordHash, String nickname, String email, String gender) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.gender = gender;
    }

    private RamApp ramApp;

    public Player(String testUser, String number) {
    }

    public Chapter getCurrChapter() {
        return currChapter;
    }

    private Chapter currChapter;
    private java.util.Map<String, Integer> miniGameProgress = new java.util.HashMap<>();
    private ArrayList<ZombieType> openedZombies = new ArrayList<>();
    private ArrayList<PlantType> openedPlants = new ArrayList<>();
    private String username;
    private String passwordHash;
    private String nickname;
    private String email;
    private String gender;
    private int securityQuestionNumber;
    private String securityAnswer;
    private int pots = 0;
    private ArrayList<Quest> quests = new ArrayList<>();

    private int coin = 100;
    private int gem = 0;
    private int foodEffectsHave = 0;
    private int gamesPlayed = 0;
    private int levelsPassed = 0;
    private int highestMewpoint = 0;
    // بازی امتیازی تحت شبکه: آیا کاربر حداقل یک دور MioPoint بازی کرده است؟
    private boolean mioPointPlayed = false;
    private ArrayList<PlantType> seedPackets = new ArrayList<>();
    private HashMap<String, com.workshop.ObjectDTO.ChapterProgressDTO> chapterProgress = new HashMap<>();
    private int passedMinigames = 0;

    private int lastCompletedChapter = 0;
    private int lastCompletedLevel = 0;
    private int dailyQuestsDone = 0;
    private int otherQuestsDone = 0;

    // 🌟 باگ‌فیکس سیو: پیشرفتِ کوئست‌ها هم جزء «پیشرفت بازیکن» است و باید ذخیره/بازیابی شود
    private java.util.List<com.workshop.ObjectDTO.QuestProgressDTO> questProgress = new ArrayList<>();
    private String questDailyDate;

    public java.util.List<com.workshop.ObjectDTO.QuestProgressDTO> getQuestProgress() { return questProgress; }

    public void setQuestProgress(java.util.List<com.workshop.ObjectDTO.QuestProgressDTO> questProgress) {
        this.questProgress = (questProgress != null) ? new ArrayList<>(questProgress) : new ArrayList<>();
    }

    public String getQuestDailyDate() { return questDailyDate; }

    public void setQuestDailyDate(String questDailyDate) { this.questDailyDate = questDailyDate; }

    public RamApp getRamApp() { return ramApp; }
    public void setRamApp(RamApp ramApp) { this.ramApp = ramApp; }

    public ArrayList<PlantType> getOpenedPlants() { return openedPlants; }
    public ArrayList<ZombieType> getOpenedZombies() {
        return openedZombies;
    }
    public ArrayList<PlantType> getSeedPackets() { return seedPackets; }

    public HashMap<String, com.workshop.ObjectDTO.ChapterProgressDTO> getChapterProgress() { return chapterProgress; }

    public int getCoin() { return coin; }
    public void setCoin(int coin) { this.coin = coin; }

    public int getGem() { return gem; }
    public void setGem(int gem) { this.gem = gem; }
    public int getPassedMinigames(){return passedMinigames;}

    public int getFoodEffectsHave() { return foodEffectsHave; }
    public void setFoodEffectsHave(int foodEffectsHave) { this.foodEffectsHave = foodEffectsHave; }
    public void increasePassedMinigames(){this.passedMinigames++;}

    public int getLastCompletedChapter() { return lastCompletedChapter; }
    public void setLastCompletedChapter(int chapter) { this.lastCompletedChapter = Math.max(0, chapter); }
    public int getLastCompletedLevel() { return lastCompletedLevel; }
    public void setLastCompletedLevel(int level) { this.lastCompletedLevel = Math.max(0, level); }

    public void recordLevelCompletion(int chapterNumber, int level) {
        this.lastCompletedChapter = chapterNumber;
        this.lastCompletedLevel = level;
    }

    public int getDailyQuestsDone() { return dailyQuestsDone; }
    public void setDailyQuestsDone(int count) { this.dailyQuestsDone = Math.max(0, count); }
    public void increaseDailyQuestsDone() { this.dailyQuestsDone++; }

    public int getOtherQuestsDone() { return otherQuestsDone; }
    public void setOtherQuestsDone(int count) { this.otherQuestsDone = Math.max(0, count); }
    public void increaseOtherQuestsDone() { this.otherQuestsDone++; }
    public java.util.Map<String, Integer> getMiniGameProgress() {
        return miniGameProgress;
    }

    public int getMiniGameUnlockedLevel(String miniGameName) {
        return miniGameProgress.getOrDefault(miniGameName, 1);
    }

    public void unlockMiniGameLevel(String miniGameName, int level) {
        int currentUnlocked = getMiniGameUnlockedLevel(miniGameName);
        if (level > currentUnlocked) {
            miniGameProgress.put(miniGameName, level);
        }
    }

    public void getLockedPlants() {}

    private HashMap<PlantType, Integer> plantLevels = new HashMap<>();

    public int getPlantLevel(PlantType type) {
        if (type == null) return 1;
        return plantLevels.getOrDefault(type, 1);
    }

    public void setPlantLevel(PlantType type, int level) {
        if (type == null) return;
        plantLevels.put(type, Math.max(1, Math.min(4, level)));
    }

    public HashMap<PlantType, Integer> getPlantLevels() { return plantLevels; }

    public int countSeedPackets(PlantType type) {
        int count = 0;
        for (PlantType plantType : seedPackets) {
            if (plantType == type) count++;
        }
        return count;
    }

    public boolean spendSeedPackets(PlantType type, int amount) {
        if (countSeedPackets(type) < amount) return false;
        int removed = 0;
        for (Iterator<PlantType> it = seedPackets.iterator(); it.hasNext() && removed < amount; ) {
            if (it.next() == type) {
                it.remove();
                removed++;
            }
        }
        return true;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGender() { return gender; }
    public int getSecurityQuestionNumber() { return securityQuestionNumber; }
    public void setSecurityQuestionNumber(int num) { this.securityQuestionNumber = num; }
    public String getSecurityAnswer() { return securityAnswer; }
    public void setSecurityAnswer(String answer) { this.securityAnswer = answer; }

    public int getCoins() { return coin; }
    public void setCoins(int coins) { this.coin = Math.max(0, coins); }
    public void addCoins(int amount) { if (amount > 0) this.coin += amount; }

    public int getDiamonds() { return gem; }
    public void setDiamonds(int diamonds) { this.gem = Math.max(0, diamonds); }
    public void addDiamonds(int amount) { if (amount > 0) this.gem += amount; }

    public int getPots() { return pots; }
    public void setPots(int pots) { this.pots = Math.max(0, pots); }
    public void addPots(int amount) { if (amount > 0) this.pots += amount; }

    public void unlockPlant(PlantType type) {
        if (type != null && !openedPlants.contains(type)) openedPlants.add(type);
    }

    public void unlockZombie(ZombieType type) {
        if (type != null && !openedZombies.contains(type)) openedZombies.add(type);
    }

    public int getGamesPlayed() { return gamesPlayed; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = Math.max(0, gamesPlayed); }
    public void increaseGamesPlayed() { this.gamesPlayed++; }

    public int getLevelsPassed() { return levelsPassed; }
    public void setLevelsPassed(int levelsPassed) { this.levelsPassed = Math.max(0, levelsPassed); }
    public void increaseLevelsPassed() { this.levelsPassed++; }

    public int getHighestMewpoint() { return highestMewpoint; }
    public void setHighestMewpoint(int highestMewpoint) { this.highestMewpoint = Math.max(0, highestMewpoint); }

    public boolean hasPlayedMioPoint() { return mioPointPlayed; }
    public void setMioPointPlayed(boolean mioPointPlayed) { this.mioPointPlayed = mioPointPlayed; }

    public void setPassedMinigames(int passedMinigames) {
        this.passedMinigames = passedMinigames;
    }
}
