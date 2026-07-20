package models.quests;

import models.enums.QuestCategory;
import models.enums.QuestCondition;
import models.enums.QuestPriority;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.gameModels.enums.PlantCategory;
import models.gameModels.enums.PlantType;
import models.quests.qusetReward.Currency;
import models.quests.qusetReward.Inventory;
import models.quests.qusetReward.Unlockable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * سازنده و نگهدارنده‌ی همه‌ی کوئست‌ها - دقیقا بر اساس جدول quests.xlsx.
 * تغییر روز مثل منوی شاپ با LocalDate هندل می‌شود (checkAndUpdateDaily).
 */
public class QuestManager {

    private static QuestManager instance;
    private final List<Quest> quests = new ArrayList<>();
    private final Random random = new Random();

    /** مثل منوی شاپ: تاریخ آخرین بروزرسانی روزانه */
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

    /**
     * دقیقا مثل checkAndUpdateDaily منوی شاپ:
     * اگر روز عوض شده باشد، کوئست‌های روزانه با متغیرهای تصادفی جدید از نو ساخته می‌شوند
     * (مثل آفر روزانه‌ی شاپ که هر روز گیاه جدیدی انتخاب می‌کند).
     */
    private void checkAndUpdateDaily() {
        LocalDate today = LocalDate.now();
        if (lastDailyDate == null || !lastDailyDate.equals(today)) {
            lastDailyDate = today;
            quests.removeIf(q -> q.getCategory() == QuestCategory.DAILY);
            buildDailyQuests();
        }
    }

    private <T> T pick(T[] options) {
        return options[random.nextInt(options.length)];
    }

    /** کوئست‌های ماندگار (اصلی و چالشی) - فقط یک بار ساخته می‌شوند */
    private void buildPermanentQuests() {
        // شکارچی chapter | اصلی | بالا | پاداش: 10 پک دانه
        List<Chapter> allChapters = AdventureManager.getInstance().getChapters();
        String chapterName = allChapters.isEmpty() ? "Dark Ages"
                : allChapters.get(random.nextInt(allChapters.size())).getChapterName();
        quests.add(new Quest("Chapter Hunter", QuestCategory.MAIN, QuestPriority.HIGH,
                QuestCondition.CHAPTER_HUNTER, QuestVariable.ofChapter(chapterName),
                new Inventory(10), 50));

        // گیاه خوار اقتصادی | اصلی | بالا | پاداش: (20 - n) پک دانه
        int maxLostPlants = pick(new Integer[]{0, 1, 2, 3, 4, 5});
        quests.add(new Quest("Economic Herbivore", QuestCategory.MAIN, QuestPriority.HIGH,
                QuestCondition.ECONOMIC_DEFENDER, QuestVariable.ofNumber(maxLostPlants),
                new Inventory(20 - maxLostPlants), 1));

        // استاد دفاع | چالش (Epic) | بحرانی | پاداش: 200 الماس
        quests.add(new Quest("Defense Master", QuestCategory.EPIC, QuestPriority.CRITICAL,
                QuestCondition.DEFENSE_MASTER, null, new Currency(0, 200), 1));

        // سرعت عمل | اصلی | متوسط | پاداش: 500 سکه
        quests.add(new Quest("Quick Action", QuestCategory.MAIN, QuestPriority.MEDIUM,
                QuestCondition.FAST_KILLER, null, new Currency(500, 0), 10));

        // شب یا صبح | چالش (Epic) | بالا | پاداش: 20 الماس
        quests.add(new Quest("Night or Morning", QuestCategory.EPIC, QuestPriority.HIGH,
                QuestCondition.NIGHT_OR_DAY, null, new Currency(0, 20), 1));

        // وقت چمن‌زنی | چالش (Epic) | متوسط | پاداش: n الماس
        int mowerKills = pick(new Integer[]{10, 20, 30, 40, 50});
        quests.add(new Quest("Mowing Time", QuestCategory.EPIC, QuestPriority.MEDIUM,
                QuestCondition.LAWN_MOWER_MASTER, QuestVariable.ofNumber(mowerKills),
                new Currency(0, mowerKills), mowerKills));
    }

    /** کوئست‌های روزانه - هر روز با متغیرهای تصادفی جدید از نو ساخته می‌شوند */
    private void buildDailyQuests() {
        // آفتاب گیر روزانه | متوسط | پاداش: sun_amount / 100 سکه
        int sunAmount = pick(new Integer[]{3000, 4000, 5000});
        quests.add(new Quest("Daily Sun Collector", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.DAILY_SUN_COLLECTOR, QuestVariable.ofNumber(sunAmount),
                new Currency(sunAmount / 100, 0), sunAmount));

        // plant باز حرفه‌ای | بالا | پاداش: گیاه جدید شانسی
        PlantType killerPlant = pick(new PlantType[]{PlantType.PEASHOOTER, PlantType.FUME_SHROOM, PlantType.CABBAGE_PULT, PlantType.BONK_CHOY});
        quests.add(new Quest("Pro Plant Player", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.PLANT_SPECIALIST, QuestVariable.ofPlant(killerPlant),
                new Unlockable(null), 10));

        // only cactus | بالا | پاداش: 20 الماس
        quests.add(new Quest("Only Cactus", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.ONLY_CACTUS, null, new Currency(0, 20), 10));

        // تخریب گر حرفه ای | کم | پاداش: 100 سکه
        quests.add(new Quest("Pro Demolisher", QuestCategory.DAILY, QuestPriority.LOW,
                QuestCondition.DEMOLITION_PRO, null, new Currency(100, 0), 3));

        // تقارن | بالا | پاداش: 500 سکه
        quests.add(new Quest("Symmetry", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.SYMMETRY, null, new Currency(500, 0), 1));

        // کشتار خانوادگی | متوسط | پاداش: 1000 سکه
        PlantCategory killerFamily = pick(new PlantCategory[]{PlantCategory.SHOOTER, PlantCategory.LOBBER, PlantCategory.EXPLOSIVE, PlantCategory.MELEE});
        quests.add(new Quest("Family Massacre", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.FAMILY_KILLER, QuestVariable.ofFamily(killerFamily),
                new Currency(1000, 0), 1));

        // شکوفایی در محدودیت‌ها | بالا | پاداش: 100 الماس
        PlantCategory bannedFamily = pick(new PlantCategory[]{PlantCategory.SHOOTER, PlantCategory.LOBBER, PlantCategory.EXPLOSIVE, PlantCategory.WALL_NUT});
        quests.add(new Quest("Blooming in Limits", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.BLOOM_IN_LIMITS, QuestVariable.ofFamily(bannedFamily),
                new Currency(0, 100), 1));

        buildDailySessionQuests();
    }

    /** Daily quests - part 2 (split so every method stays under 50 lines) */
    private void buildDailySessionQuests() {

        // برد پشت برد | متوسط | پاداش: 5000 سکه
        quests.add(new Quest("Win after Win", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.WIN_STREAK, null, new Currency(5000, 0), 5));

        // تقریبا پیروز | متوسط | پاداش: 300 سکه
        quests.add(new Quest("Almost Winner", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.ALMOST_WINNER, null, new Currency(300, 0), 10));

        // OCD نمن | متوسط | پاداش: 800 سکه
        quests.add(new Quest("No OCD", QuestCategory.DAILY, QuestPriority.MEDIUM,
                QuestCondition.NO_SYMMETRY, null, new Currency(800, 0), 1));

        // روز ابری | بالا | پاداش: 10 الماس
        quests.add(new Quest("Cloudy Day", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.CLOUDY_DAY, null, new Currency(0, 10), 1));

        // یه ستون کمتر | بالا | پاداش: 10 الماس
        quests.add(new Quest("One Column Less", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_COLUMN, QuestVariable.ofNumber(1 + random.nextInt(9)),
                new Currency(0, 10), 1));

        // سطر بی دفاع | بالا | پاداش: 20 الماس
        quests.add(new Quest("Defenseless Row", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_ROW, QuestVariable.ofNumber(1 + random.nextInt(5)),
                new Currency(0, 20), 1));

        // صلیب بی دفاع | بالا | پاداش: 25 الماس
        quests.add(new Quest("Defenseless Cross", QuestCategory.DAILY, QuestPriority.HIGH,
                QuestCondition.EMPTY_CROSS, QuestVariable.ofNumber(1 + random.nextInt(5)),
                new Currency(0, 25), 1));
    }

    public List<Quest> getQuests() {
        checkAndUpdateDaily();
        return quests;
    }

    /** کوئست‌های یک دسته، مرتب بر اساس اولویت (بحرانی در صدر) */
    public List<Quest> getByCategory(QuestCategory category) {
        checkAndUpdateDaily();
        List<Quest> out = new ArrayList<>();
        for (Quest q : quests) {
            if (q.getCategory() == category) out.add(q);
        }
        out.sort(Comparator.comparingInt(q -> q.getPriority().getRank()));
        return out;
    }

    /** ریست دستی کوئست‌های روزانه (بروزرسانی خودکار با checkAndUpdateDaily انجام می‌شود) */
    public void resetDailyQuests() {
        for (Quest q : quests) {
            if (q.getCategory() == QuestCategory.DAILY) q.reset();
        }
    }

    /** برای لیدربورد: تعداد کوئست‌های روزانه/غیرروزانه‌ی انجام‌شده */
    public int countCompleted(boolean daily) {
        checkAndUpdateDaily();
        int count = 0;
        for (Quest q : quests) {
            boolean isDaily = q.getCategory() == QuestCategory.DAILY;
            if (q.isCompleted() && isDaily == daily) count++;
        }
        return count;
    }
}
