package models.quests;

import models.gameModels.enums.PlantCategory;
import models.gameModels.enums.PlantType;

/**
 * متغیرهای یک کوئست (ستون F جدول quests.xlsx).
 * به جای آبجکت Plant از اینام PlantType استفاده می‌شود.
 */
public class QuestVariable {
    private PlantType plantType;   // مثل: plant باز حرفه‌ای
    private PlantCategory family;  // خانواده‌ی گیاهان (کشتار خانوادگی، شکوفایی در محدودیت‌ها)
    private String chapterName;    // هرکدام از فصل‌های بازی (شکارچی chapter)
    private int number;            // مقادیر عددی مثل 3000-4000-5000 یا شماره سطر/ستون

    public static QuestVariable ofNumber(int n) {
        QuestVariable v = new QuestVariable();
        v.number = n;
        return v;
    }

    public static QuestVariable ofPlant(PlantType p) {
        QuestVariable v = new QuestVariable();
        v.plantType = p;
        return v;
    }

    public static QuestVariable ofFamily(PlantCategory f) {
        QuestVariable v = new QuestVariable();
        v.family = f;
        return v;
    }

    public static QuestVariable ofChapter(String chapterName) {
        QuestVariable v = new QuestVariable();
        v.chapterName = chapterName;
        return v;
    }

    public PlantType getPlantType() { return plantType; }
    public PlantCategory getFamily() { return family; }
    public String getChapterName() { return chapterName; }
    public int getNumber() { return number; }

    public void setPlantType(PlantType plantType) { this.plantType = plantType; }
    public void setFamily(PlantCategory family) { this.family = family; }
    public void setChapterName(String chapterName) { this.chapterName = chapterName; }
    public void setNumber(int number) { this.number = number; }
}
