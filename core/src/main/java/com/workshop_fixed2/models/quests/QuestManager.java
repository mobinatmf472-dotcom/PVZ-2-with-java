package com.workshop.models.quests;

import com.workshop.models.enums.QuestCategory;
import com.workshop.models.enums.QuestCondition;
import com.workshop.models.enums.QuestPriority;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.quests.qusetReward.Currency;
import com.workshop.models.quests.qusetReward.Inventory;
import com.workshop.models.quests.qusetReward.Unlockable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
public class QuestManager {

    private static QuestManager instance;
    private final List<Quest> quests = new ArrayList<>();
    private final Random random = new Random();

    private LocalDate lastDailyDate;

    private QuestManager() {
        buildPermanentQuests();
        buildDailyQuests();
        lastDailyDate = LocalDate.now();
    }

    public static QuestManager getInstance() {
        if (instance == null) instance = new QuestManager();
        return instance;
    }

    private void checkAndUpdateDaily() {
        LocalDate today = LocalDate.now();
        if (lastDailyDate == null || !lastDailyDate.equals(today)) {
            lastDailyDate = today;
            quests.removeIf(element -> element.getCategory() == QuestCategory.DAILY);
            buildDailyQuests();
        }
    }

    private <T> T pick(T[] options) {
        return options[random.nextInt(options.length)];
    }

    // لیست کوئست‌های دائمی را می‌سازد
    private void buildPermanentQuests() {
        List<Chapter> allChapters = AdventureManager.getInstance().getChapters();
        String chapterName = allChapters.isEmpty() ? "Dark Ages"
                : allChapters.get(random.nextInt(allChapters.size())).getChapterName();
        quests.add(new Quest("Chapter Hunter", QuestCategory.MAIN, QuestPriority.HIGH,
                QuestCondition.CHAPTER_HUNTER, QuestVariable.ofChapter(chapterName),
                new Inventory(10), 50));

        int maxLostPlants = pick(new Integer[]{0, 1, 2, 3, 4, 5});
        quests.add(new Quest("Economic Herbivore", QuestCategory.MAIN, QuestPriority.HIGH,
                QuestCondition.ECONOMIC_DEFENDER, QuestVariable.ofNumber(maxLostPlants),
                new Inventory(20 - maxLostPlants), 1));

        quests.add(new Quest("Defense Master", QuestCategory.EPIC, QuestPriority.CRITICAL,
                QuestCondition.DEFENSE_MASTER, null, new Currency(0, 200), 1));

        quests.add(new Quest("Quick Action", QuestCategory.MAIN, QuestPriority.MEDIUM,
                QuestCondition.FAST_KILLER, null, new Currency(500, 0), 10));

        quests.add(new Quest("Night or Morning", QuestCategory.EPIC, QuestPriority.HIGH,
                QuestCondition.NIGHT_OR_DAY, null, new Currency(0, 20), 1));

        int mowerKills = pick(new Integer[]{10, 20, 30, 40, 50});
        quests.add(new Quest("Mowing Time", QuestCategory.EPIC, QuestPriority.MEDIUM,
                QuestCondition.LAWN_MOWER_MASTER, QuestVariable.ofNumber(mowerKills),
                new Currency(0, mowerKills), mowerKills));
    }

    // لیست کوئست‌های روزانه را می‌سازد
    private void buildDailyQuests() {
        int sunAmount = pick(new Integer[]{3000, 4000, 5000});
        quests.add(new Quest("Daily Sun Collector", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.DAILY_SUN_COLLECTOR, QuestVariable.ofNumber(sunAmount),
                new Currency(sunAmount / 100, 0), sunAmount));

        PlantType killerPlant = pick(new PlantType[]{PlantType.PEASHOOTER, PlantType.FUME_SHROOM,
                PlantType.CABBAGE_PULT, PlantType.BONK_CHOY});
        quests.add(new Quest("Pro Plant Player", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.PLANT_SPECIALIST, QuestVariable.ofPlant(killerPlant),
                new Unlockable(null), 10));

        quests.add(new Quest("Only Cactus", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.ONLY_CACTUS, null, new Currency(0, 20), 10));

        quests.add(new Quest("Pro Demolisher", QuestCategory.DAILY, QuestPriority.LOW,
                QuestCondition.DEMOLITION_PRO, null, new Currency(100, 0), 3));

        quests.add(new Quest("Symmetry", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.SYMMETRY, null, new Currency(500, 0), 1));

        PlantCategory killerFamily = pick(new PlantCategory[]{PlantCategory.SHOOTER, PlantCategory.LOBBER,
                PlantCategory.EXPLOSIVE, PlantCategory.MELEE});
        quests.add(new Quest("Family Massacre", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.FAMILY_KILLER, QuestVariable.ofFamily(killerFamily),
                new Currency(1000, 0), 1));

        PlantCategory bannedFamily = pick(new PlantCategory[]{PlantCategory.SHOOTER, PlantCategory.LOBBER,
                PlantCategory.EXPLOSIVE, PlantCategory.WALL_NUT});
        quests.add(new Quest("Blooming in Limits", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.BLOOM_IN_LIMITS, QuestVariable.ofFamily(bannedFamily),
                new Currency(0, 100), 1));

        buildDailySessionQuests();
    }

    // کوئست‌های روزانه‌ی این نشست بازی را می‌سازد
    private void buildDailySessionQuests() {

        quests.add(new Quest("Win after Win", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.WIN_STREAK, null, new Currency(5000, 0), 5));

        quests.add(new Quest("Almost Winner", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.ALMOST_WINNER, null, new Currency(300, 0), 10));

        quests.add(new Quest("No OCD", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.NO_SYMMETRY, null, new Currency(800, 0), 1));

        quests.add(new Quest("Cloudy Day", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.CLOUDY_DAY, null, new Currency(0, 10), 1));

        quests.add(new Quest("One Column Less", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_COLUMN, QuestVariable.ofNumber(1 + random.nextInt(9)),
                new Currency(0, 10), 1));

        quests.add(new Quest("Defenseless Row", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_ROW, QuestVariable.ofNumber(1 + random.nextInt(5)),
                new Currency(0, 20), 1));

        quests.add(new Quest("Defenseless Cross", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_CROSS, QuestVariable.ofNumber(1 + random.nextInt(5)),
                new Currency(0, 25), 1));
    }

    public LocalDate getLastDailyDate() { return lastDailyDate; }

    public void setLastDailyDate(LocalDate lastDailyDate) { this.lastDailyDate = lastDailyDate; }

    /** پیدا کردن کوئست با نام، برای برگرداندنِ پیشرفتِ سیوشده. */
    public Quest findQuest(String questName) {
        if (questName == null) return null;
        for (Quest quest : quests) {
            if (questName.equalsIgnoreCase(quest.getQuestName())) return quest;
        }
        return null;
    }

    public List<Quest> getQuests() {
        checkAndUpdateDaily();
        return quests;
    }

    public List<Quest> getByCategory(QuestCategory category) {
        checkAndUpdateDaily();
        List<Quest> out = new ArrayList<>();
        for (Quest quest : quests) {
            if (quest.getCategory() == category) out.add(quest);
        }
        out.sort(Comparator.comparingInt(element -> element.getPriority().getRank()));
        return out;
    }
}
