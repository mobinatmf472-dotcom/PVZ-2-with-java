package models.gameModels;

import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CurrentGameData {
    private int sunAmount;
    private ArrayList<Entity> currentLivingThings;
    private ArrayList<Plant > implantedPlants;
    private Map<Plant,Integer> killsByPlant;
    private int killedZombies;
    private ArrayList<Plant> usedPlantsNumber=new ArrayList<>();
    private int ZombiesKilledInFirstColumn;
    private int ZombiesKilledWithLawnMover;

    private void addEntity(Entity entity) {
        currentLivingThings.add(entity);
    }

}
