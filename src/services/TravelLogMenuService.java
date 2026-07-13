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

    /** صفحه‌ی مینی‌گیم‌ها در travel log */
    public String buildMinigamePage() {
        return "--- Mini-games ---\n- Vasebreaker (3 levels) // to complete\n";
    }
}
