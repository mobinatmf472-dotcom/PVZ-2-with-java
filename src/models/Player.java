package models;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.ArrayList;

public class Player {
    public RamApp getRamApp() {
        return ramApp;
    }

    public void setRamApp(RamApp ramApp) {
        this.ramApp = ramApp;
    }
    private Chapter currChapter;
    private ArrayList<Zombie> openedZombies;
    private ArrayList<Plant> openedPlants;
    private User user;//
    private ArrayList<Quest> quests;

    private void getLockedPlants(){}
    private RamApp ramApp;

    public void getLockedPlants(){}
    //یه سری اینت برای کوئست ها که قعلا نیاز نیست
}
