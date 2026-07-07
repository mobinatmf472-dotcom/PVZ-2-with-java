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
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Sun> gameSuns;
    private int elapsedTick;
    private List<Wave> waves;
    private GameStrategy gameStrategy;


    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
    }

    private Game currentGame;
    private ArrayList<Quest> quests;

    public void setCurrentMenu(MenuMode currentMenu) {
        this.currentMenu = currentMenu;
    }

    public MenuMode getCurrentMenu() {
        return currentMenu;
    }

    private MenuMode currentMenu;

    //hold ramMemory
}
