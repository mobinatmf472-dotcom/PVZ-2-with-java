package models;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.ArrayList;

public class Player {
<<<<<<< HEAD
=======
    public RamApp getRamApp() {
        return ramApp;
    }

    public void setRamApp(RamApp ramApp) {
        this.ramApp = ramApp;
    }

>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
    private Chapter currChapter;
    private ArrayList<Zombie> openedZombies;
    private ArrayList<Plant> openedPlants;
    private User user;
    private ArrayList<Quest> quests;
<<<<<<< HEAD

    private void getLockedPlants(){}
=======
    private RamApp ramApp;

    public void getLockedPlants(){}
>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
    //یه سری اینت برای کوئست ها که قعلا نیاز نیست
}
