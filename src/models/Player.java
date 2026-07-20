package models;

import models.gameChapters.Chapter;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.quests.Quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class Player {
    public Player(){
        ramApp = new RamApp();
    }

    // ادغام User در Player: سازنده ثبت‌نام با اطلاعات حساب
    public Player(String username, String passwordHash, String nickname, String email, String gender) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.gender = gender;
    }

    private RamApp ramApp;

    public Chapter getCurrChapter() {
        return currChapter;
    }

    private Chapter currChapter;
    private java.util.Map<String, Integer> miniGameProgress = new java.util.HashMap<>();
    // \u06cc\u06a9 \u0633\u062a\u0627\u0631\u0647: \u0627\u06cc\u0646\u0627\u0645 \u0628\u0647 \u062c\u0627\u06cc \u0622\u0628\u062c\u06a9\u062a \u2014 \u0632\u0627\u0645\u0628\u06cc/\u06af\u06cc\u0627\u0647 \u0648\u0627\u0642\u0639\u06cc \u0641\u0642\u0637 \u0645\u0648\u0642\u0639 \u0648\u0631\u0648\u062f \u0628\u0647 \u0632\u0645\u06cc\u0646 \u0633\u0627\u062e\u062a\u0647 \u0645\u06cc\u200c\u0634\u0648\u062f
    private ArrayList<ZombieType> openedZombies = new ArrayList<>();
    private ArrayList<PlantType> openedPlants = new ArrayList<>();
    // ================== اطلاعات حساب (ادغام‌شده از کلاس User) ==================
    private String username;
    private String passwordHash;
    private String nickname;
    private String email;
    private String gender;
    private int securityQuestionNumber;
    private String securityAnswer;
    private int pots = 0; // گلدان‌هایی که زامبی‌ها دراپ می‌کنند
    private ArrayList<Quest> quests = new ArrayList<>();

    private int coin = 100;
    private int gem = 0;
    private int foodEffectsHave = 0;
    private int gamesPlayed = 0;
    private int levelsPassed = 0;
    private int highestMewpoint = 0;
    private ArrayList<PlantType> seedPackets = new ArrayList<>();
    private HashMap<String, ObjectDTO.ChapterProgressDTO> chapterProgress = new HashMap<>();
    private int passedMinigames = 0;

    // 🌟 فیلدهای لیدربرد (طبق داک): آخرین مرحله/فصل انجام‌شده + شمارش جدای کوئست‌های روزانه و غیرروزانه
    private int lastCompletedChapter = 0; // 0 یعنی هنوز هیچ مرحله‌ای تمام نشده
    private int lastCompletedLevel = 0;
    private int dailyQuestsDone = 0;
    private int otherQuestsDone = 0;

    public RamApp getRamApp() { return ramApp; }
    public void setRamApp(RamApp ramApp) { this.ramApp = ramApp; }

    public ArrayList<PlantType> getOpenedPlants() { return openedPlants; }
    public ArrayList<ZombieType> getOpenedZombies() {
        return openedZombies;
    }
    public ArrayList<PlantType> getSeedPackets() { return seedPackets; }

    public HashMap<String, ObjectDTO.ChapterProgressDTO> getChapterProgress() { return chapterProgress; }
    public void setChapterProgress(HashMap<String, ObjectDTO.ChapterProgressDTO> chapterProgress) {
        this.chapterProgress = chapterProgress != null ? chapterProgress : new HashMap<>();
    }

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

    /** ثبت آخرین مرحله/فصلی که بازیکن با موفقیت تمام کرده (برای لیدربرد) */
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
    // 🌟 برای سیو/لود پیشرفت مینی‌گیم‌ها (PlayerSaveMapper) و تراول لاگ
    public java.util.Map<String, Integer> getMiniGameProgress() {
        return miniGameProgress;
    }

    public int getMiniGameUnlockedLevel(String miniGameName) {
        // به صورت پیش‌فرض مرحله ۱ باز است
        return miniGameProgress.getOrDefault(miniGameName, 1);
    }

    public void unlockMiniGameLevel(String miniGameName, int level) {
        int currentUnlocked = getMiniGameUnlockedLevel(miniGameName);
        // فقط اگر مرحله‌ای که می‌خواهیم باز کنیم بالاتر از پیشرفت فعلی است، آن را آپدیت کن
        if (level > currentUnlocked) {
            miniGameProgress.put(miniGameName, level);
        }
    }

    public void getLockedPlants() {}

    // ================== لول انواع گیاهان (ویژگی نوع، نه شی کاشته‌شده) ==================
    // لول در منوی کلکسیون روی «نوع گیاه» قرار می‌گیرد؛ هر گیاه تازه‌کاشته‌شده با لول فعلی نوعش به دنیا می‌آید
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

    /** تعداد seed packet های موجود از یک نوع گیاه */
    public int countSeedPackets(PlantType type) {
        int count = 0;
        for (PlantType p : seedPackets) {
            if (p == type) count++;
        }
        return count;
    }

    /** مصرف seed packet؛ اگر کافی نباشد false برمی‌گرداند و چیزی کم نمی‌شود */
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

    // ================== متدهای حساب (ادغام‌شده از کلاس User) ==================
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

    // ---- سکه: همان کیف پول coin (دیگر دو کیف پول جدا نداریم) ----
    public int getCoins() { return coin; }
    public void setCoins(int coins) { this.coin = Math.max(0, coins); }
    public void addCoins(int amount) { if (amount > 0) this.coin += amount; }
    public boolean spendCoins(int amount) {
        if (amount < 0 || coin < amount) return false;
        this.coin -= amount;
        return true;
    }

    // ---- الماس: همان gem ----
    public int getDiamonds() { return gem; }
    public void setDiamonds(int diamonds) { this.gem = Math.max(0, diamonds); }
    public void addDiamonds(int amount) { if (amount > 0) this.gem += amount; }
    public boolean spendDiamonds(int amount) {
        if (amount < 0 || gem < amount) return false;
        this.gem -= amount;
        return true;
    }

    // ---- گلدان (Pot) ----
    public int getPots() { return pots; }
    public void setPots(int pots) { this.pots = Math.max(0, pots); }
    public void addPots(int amount) { if (amount > 0) this.pots += amount; }
    public boolean spendPots(int amount) {
        if (amount < 0 || pots < amount) return false;
        this.pots -= amount;
        return true;
    }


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

    public void setCurrChapter(Chapter headChapter) {
        currChapter = headChapter;
    }

    public void setPassedMinigames(int passedMinigames) {
        this.passedMinigames = passedMinigames;
    }
}
