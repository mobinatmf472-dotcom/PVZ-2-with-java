package models;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.quests.Quest;

import java.util.ArrayList;

public class Player {
    private RamApp ramApp;
    private Chapter currChapter;
    private ArrayList<Zombie> openedZombies = new ArrayList<>();
    private ArrayList<Plant> openedPlants = new ArrayList<>();
    private User user;
    private ArrayList<Quest> quests = new ArrayList<>();

    private int coin = 500;
    private int gem = 0;
    private int foodEffectsHave = 0;
    // حتما باید نمونه‌سازی شود
    private ArrayList<Plant> seedPackets = new ArrayList<>();

    public RamApp getRamApp() { return ramApp; }
    public void setRamApp(RamApp ramApp) { this.ramApp = ramApp; }

    public ArrayList<Plant> getOpenedPlants() { return openedPlants; }
    public ArrayList<Plant> getSeedPackets() { return seedPackets; }

    public int getCoin() { return coin; }
    public void setCoin(int coin) { this.coin = coin; }

    public int getGem() { return gem; }
    public void setGem(int gem) { this.gem = gem; }

    public int getFoodEffectsHave() { return foodEffectsHave; }
    public void setFoodEffectsHave(int foodEffectsHave) { this.foodEffectsHave = foodEffectsHave; }

    public void getLockedPlants() {}
}