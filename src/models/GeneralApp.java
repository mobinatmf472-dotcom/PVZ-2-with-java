package models;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.List;

public class GeneralApp {
    private static Chapter firstChapter;
    private static List<Plant> allPlants;
    private static List<Zombie> allZombies;
    private static List<Quest> allQuest;
    private static Player currentPlayer;
    private static Game currentGame;
    private static CurrentGameData currentGameData;
    public static Game getCurrentGame() {
        return currentGame;
    }

    public static Player getCurrentPlayer() {
        return currentPlayer;
    }

    public static CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    private static void createChapters(){}
}
