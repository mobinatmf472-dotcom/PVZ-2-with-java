package models.gameModels;

import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CurrentGameData {
    private int sunAmount;
    private int elapsedTick;
    private ArrayList<Entity> currentLivingThings;// شاید این لازم نباشه
    private ArrayList<Plant > implantedPlants;
    private Map<Plant,Integer> killsByPlant;
    private int killedZombies;
    private ArrayList<Plant> usedPlantsNumber=new ArrayList<>();
    private int ZombiesKilledInFirstColumn;
    private int ZombiesKilledWithLawnMover;
    private static  CurrentGameData currentGameData;
    private Tile[][] gamePlay= new Tile[5][9];
    private ArrayList<Plant> plants= new ArrayList<>();
    private ArrayList<Zombie> zombies= new ArrayList<>();
    private ArrayList<Sun> sunsOnFloor= new ArrayList<>();
    private List<Projectile> projectiles;

    public Tile[][] getGamePlay() {
        return gamePlay;
    }

    private void addEntity(Entity entity) {
        currentLivingThings.add(entity);
    }

    public static CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public int getElapsedTick() {
        return elapsedTick;
    }

    public ArrayList<Entity> getCurrentLivingThings() {
        return currentLivingThings;
    }

    public Tile findTile(int x, int y){
        return gamePlay[x][y];
    }

    public void setTile(int x , int y, Tile newTile){
        gamePlay[x][y]= newTile;
    }

    public ArrayList<Plant> getPlants() {
        return plants;
    }

    public ArrayList<Zombie> getZombies() {
        return zombies;
    }

    public void increaseSun(int increasingAmount){
        sunAmount += increasingAmount;
    }

    public void decreaseSun(int decreasingAmount){
        sunAmount -= decreasingAmount;
    }

    public int getSunAmount() {
        return sunAmount;
    }

    public ArrayList<Sun> getSunsOnFloor() {
        return sunsOnFloor;
    }

    public List<Projectile> getProjectiles(){
        return projectiles;
    }
}
