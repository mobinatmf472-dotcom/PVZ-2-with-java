package models;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.ArrayList;

public class Player {
    private Chapter currChapter;
    private ArrayList<Zombie> openedZombies;
    private ArrayList<Plant> openedPlants;
    private User user;
    private ArrayList<Quest> quests;

    private void getLockedPlants(){}
    //یه سری اینت برای کوئست ها که قعلا نیاز نیست
}
