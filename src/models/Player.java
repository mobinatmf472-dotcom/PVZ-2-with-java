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

    private int coin = 500;
    private int gem = 0;
    private int foodEffectsHave = 0;
    private ArrayList<Plant> seedPackets;

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

    public int getGem() {
        return gem;
    }

    public void setGem(int gem) {
        this.gem = gem;
    }

    public void setFoodEffectsHave(int foodEffectsHave) {
        this.foodEffectsHave = foodEffectsHave;
    }

    public int getFoodEffectsHave() {
        return foodEffectsHave;
    }

    public ArrayList<Plant> getSeedPackets() {
        return seedPackets;
    }

    private void getLockedPlants(){}
    private RamApp ramApp;

    public void getLockedPlants(){}
    //یه سری اینت برای کوئست ها که قعلا نیاز نیست
}
