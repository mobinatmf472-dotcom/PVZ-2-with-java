package models;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.List;

public class GeneralApp {
    private Chapter firstChapter;
    private List<Plant> allPlants;
    private List<Zombie> allZombies;
    private List<Quest> allQuest;
    private static Chapter firstChapter;
    private static List<Plant> allPlants;
    private static List<Zombie> allZombies;
    private static List<Quest> allQuest;

    public static Player getCurrentPlayer() {
        return currentPlayer;
    }

    public static void setCurrentPlayer(Player currentPlayer) {
        GeneralApp.currentPlayer = currentPlayer;
    }

    private static Player currentPlayer;

    private void createChapters(){}
}
