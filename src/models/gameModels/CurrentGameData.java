package models.gameModels;

import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;

import java.util.ArrayList;
<<<<<<< HEAD
import java.util.List;
=======
>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
import java.util.Map;

public class CurrentGameData {
    private int sunAmount;
<<<<<<< HEAD
    private ArrayList<Entity> currentLivingThings;
=======

    public ArrayList<Entity> getCurrentLivingThings() {
        return currentLivingThings;
    }

    public void setCurrentLivingThings(ArrayList<Entity> currentLivingThings) {
        this.currentLivingThings = currentLivingThings;
    }

    private ArrayList<Entity> currentLivingThings;
    private ArrayList<Plant> plants;

>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
    private ArrayList<Plant > implantedPlants;
    private Map<Plant,Integer> killsByPlant;
    private int killedZombies;
    private ArrayList<Plant> usedPlantsNumber=new ArrayList<>();
    private int ZombiesKilledInFirstColumn;
    private int ZombiesKilledWithLawnMover;

<<<<<<< HEAD
=======
    public boolean getElapsedTick() {
        return elapsedTick;
    }

    public void setElapsedTick(int elapsedTick) {
        this.elapsedTick = elapsedTick;
    }

    private int elapsedTick;

>>>>>>> 6fb4a13 (ZombiesAbilities has been updated)
    private void addEntity(Entity entity) {
        currentLivingThings.add(entity);
    }

}
