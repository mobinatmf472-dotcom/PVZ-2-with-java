package models;

import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.quests.Quest;

import java.util.ArrayList;

public class Player {
    public Player(){
        ramApp = new RamApp();
    }
    private RamApp ramApp;
    private Chapter currChapter;
    // \u06cc\u06a9 \u0633\u062a\u0627\u0631\u0647: \u0627\u06cc\u0646\u0627\u0645 \u0628\u0647 \u062c\u0627\u06cc \u0622\u0628\u062c\u06a9\u062a \u2014 \u0632\u0627\u0645\u0628\u06cc/\u06af\u06cc\u0627\u0647 \u0648\u0627\u0642\u0639\u06cc \u0641\u0642\u0637 \u0645\u0648\u0642\u0639 \u0648\u0631\u0648\u062f \u0628\u0647 \u0632\u0645\u06cc\u0646 \u0633\u0627\u062e\u062a\u0647 \u0645\u06cc\u200c\u0634\u0648\u062f
    private ArrayList<ZombieType> openedZombies = new ArrayList<>();
    private ArrayList<PlantType> openedPlants = new ArrayList<>();
    private User user;
    private ArrayList<Quest> quests = new ArrayList<>();

    private int coin = 500;
    private int gem = 0;
    private int foodEffectsHave = 0;
    private ArrayList<PlantType> seedPackets = new ArrayList<>();

    public RamApp getRamApp() { return ramApp; }
    public void setRamApp(RamApp ramApp) { this.ramApp = ramApp; }

    public ArrayList<PlantType> getOpenedPlants() { return openedPlants; }
    public ArrayList<ZombieType> getOpenedZombies() {
        return openedZombies;
    }
    public ArrayList<PlantType> getSeedPackets() { return seedPackets; }

    public int getCoin() { return coin; }
    public void setCoin(int coin) { this.coin = coin; }

    public int getGem() { return gem; }
    public void setGem(int gem) { this.gem = gem; }

    public int getFoodEffectsHave() { return foodEffectsHave; }
    public void setFoodEffectsHave(int foodEffectsHave) { this.foodEffectsHave = foodEffectsHave; }

    public void getLockedPlants() {}

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
