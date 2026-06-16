package models;

import models.enums.MenuMode;
import models.gameModels.Wave;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import models.quests.Quest;

import java.util.ArrayList;
import java.util.List;

public class RamApp {
    private int hardness;
    private int sunAmount;
<<<<<<< HEAD
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Sun> gameSuns;
    private int elapsedTick;
    private List<Wave> waves;
    private GameStrategy gameStrategy;
=======

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
    }

    private Game currentGame;
>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
    private ArrayList<Quest> quests;
    private MenuMode currMenu;

    //hold ramMemory
}
