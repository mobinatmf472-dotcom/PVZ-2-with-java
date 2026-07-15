package services;

import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.Game;
import models.enums.QuestEvent;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;
import models.quests.QuestManager;

/**
 * سیم‌کشی کوئست‌ها به رویدادهای بازی.
 * فقط دیسپچ رویداد به همه‌ی کوئست‌ها؛ منطق هر شرط داخل خود اینام QuestCondition است (بدون switch-case).
 * پاداش‌ها هنگام کامل شدن کوئست خودکار روی پروفایل بازیکن اعمال می‌شوند.
 */
public final class QuestService {

    private QuestService() {}

    /** دیسپچ یک رویداد به همه‌ی کوئست‌ها؛ پیام کوئست‌های کامل‌شده را برمی‌گرداند */
    private static <T> String dispatch(QuestEvent event, T payload) {
        StringBuilder sb = new StringBuilder();
        for (Quest q : QuestManager.getInstance().getQuests()) {
            sb.append(q.onEvent(event, payload));
        }
        return sb.toString();
    }

    /** جمع‌آوری خورشید (Daily Sun Collector) */
    public static String onSunCollected(int amount) {
        if (amount <= 0) return "";
        return dispatch(QuestEvent.SUN_COLLECTED, amount);
    }

    /** کشته شدن یک زامبی (Chapter Hunter، Quick Action، Almost Winner) */
    public static String onZombieKilled(Zombie zombie) {
        Chapter chapter = currentChapter();
        if (chapter != null) chapter.increaseKilledZombies(); // آمار کشتار فصل (برای لیدربورد هم استفاده می‌شود)
        return dispatch(QuestEvent.ZOMBIE_KILLED, zombie);
    }

    /** کشتن زامبی با چمن‌زن (Mowing Time) */
    public static String onLawnMowerKill() {
        return dispatch(QuestEvent.LAWN_MOWER_KILL, null);
    }

    /** باخت مرحله (ریست زنجیره Win after Win) */
    public static void onLevelLost() {
        dispatch(QuestEvent.LEVEL_LOST, null);
    }

    /** برد مرحله: ارزیابی همه‌ی کوئست‌های شرطی */
    public static String onLevelWon(Game game) {
        return dispatch(QuestEvent.LEVEL_WON, game);
    }

    private static Chapter currentChapter() {
        try {
            return AdventureManager.getInstance().getCurrentChapter();
        } catch (Exception e) {
            return null;
        }
    }
}
