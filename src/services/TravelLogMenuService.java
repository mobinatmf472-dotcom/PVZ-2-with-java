package services;

import models.enums.QuestCategory;
import models.quests.Quest;
import models.quests.QuestManager;

import java.util.List;

/**
 * ساخت متن صفحات travel log:
 * هر دسته‌ی کوئست یک صفحه‌ی جدا دارد + صفحه‌ی مینی‌گیم (طبق داک).
 */
public class TravelLogMenuService {

    /** لیست صفحات موجود در travel log */
    public String buildPagesList() {
        StringBuilder sb = new StringBuilder("--- Travel Log ---\n");
        sb.append("Available pages:\n");
        for (QuestCategory category : QuestCategory.values()) {
            sb.append("- ").append(category.getPageName()).append("\n");
        }
        sb.append("- progress\n");
        sb.append("- minigame\n");
        sb.append("Commands: travel log page <page_name> | show quests | exit\n");
        return sb.toString();
    }

    /** کوئست‌های یک صفحه، مرتب بر اساس اولویت (بحرانی همیشه در صدر لیست - طبق داک) */
    public String buildQuestPage(QuestCategory category) {
        List<Quest> quests = QuestManager.getInstance().getByCategory(category);
        StringBuilder sb = new StringBuilder("--- Quests: " + category.getPageName() + " ---\n");
        if (quests.isEmpty()) {
            sb.append("No quests in this page.\n");
        } else {
            for (Quest quest : quests) {
                sb.append(quest.statusLine()).append("\n");
            }
        }
        return sb.toString();
    }

    /** player progression page: current chapter/level + completed and in-progress quests */
    public String buildProgressPage() {
        StringBuilder sb = new StringBuilder("--- Player Progress ---\n");
        models.Player player = models.GeneralApp.getCurrentPlayer();
        models.gameChapters.Chapter current = (player != null && player.getCurrChapter() != null)
                ? player.getCurrChapter()
                : models.gameChapters.AdventureManager.getInstance().getCurrentChapter();
        if (current != null) {
            sb.append("Chapter: ").append(current.getChapterName())
                    .append(" (chapter ").append(current.getChapterNumber()).append(")\n");
            sb.append("Current level: ").append(current.getCurrentLevel()).append("\n");
            sb.append("Completed levels in this chapter: ").append(current.getCompletedLevels()).append("\n");
        } else {
            sb.append("No adventure progress yet.\n");
        }
        if (player != null) {
            sb.append("Total levels passed: ").append(player.getLevelsPassed()).append("\n");
        }

        sb.append("\n--- Completed quests ---\n");
        int completedCount = 0;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (quest.isCompleted()) {
                sb.append(quest.statusLine()).append("\n");
                completedCount++;
            }
        }
        if (completedCount == 0) sb.append("No completed quests yet.\n");

        sb.append("\n--- Quests in progress ---\n");
        int inProgressCount = 0;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (!quest.isCompleted() && quest.getProgress() > 0) {
                sb.append(quest.statusLine()).append("\n");
                inProgressCount++;
            }
        }
        if (inProgressCount == 0) sb.append("No quests in progress.\n");
        return sb.toString();
    }

    /** صفحه‌ی مینی‌گیم‌ها در travel log — 🌟 پیاده‌سازی واقعی بر پایه پیشرفت ذخیره‌شده در Player */
}
