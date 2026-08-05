package com.workshop.models.quests;

import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantType;

public class QuestVariable {
    private PlantType plantType;
    private PlantCategory family;
    private String chapterName;
    private int number;

    public static QuestVariable ofNumber(int count) {
        QuestVariable questVariable = new QuestVariable();
        questVariable.number = count;
        return questVariable;
    }

    public static QuestVariable ofPlant(PlantType plantType) {
        QuestVariable questVariable = new QuestVariable();
        questVariable.plantType = plantType;
        return questVariable;
    }

    public static QuestVariable ofFamily(PlantCategory plantCategory) {
        QuestVariable questVariable = new QuestVariable();
        questVariable.family = plantCategory;
        return questVariable;
    }

    public static QuestVariable ofChapter(String chapterName) {
        QuestVariable questVariable = new QuestVariable();
        questVariable.chapterName = chapterName;
        return questVariable;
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
