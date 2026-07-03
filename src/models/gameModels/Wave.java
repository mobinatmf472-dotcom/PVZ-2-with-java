package models.gameModels;

import models.GeneralApp;
import models.gameModels.entities.zombies.Zombie;

import java.util.List;

public class Wave {
    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getWaveCost() {
        return WaveCost;
    }

    public void setWaveCost(int waveCost) {
        WaveCost = waveCost;
    }

    public List<Zombie> getZombies() {
        return zombies;
    }

    public void setZombies(List<Zombie> zombies) {
        this.zombies = zombies;
    }
    public boolean isAllSpwaned() {
        return allSpwaned;
    }

    public void setAllSpwaned(boolean allSpwaned) {
        this.allSpwaned = allSpwaned;
    }


    private int index;
    private int WaveCost; //the difficulty
    private List<Zombie> zombies;

    private boolean allSpwaned = false;

    public void determineTheZombies() {
        int cost = this.WaveCost;
        List<Zombie> zombies1 = GeneralApp.getCurrentGame().getAllowedZombies();

        while (cost > 0) {
            int rand = (int) (Math.random() * 100) % zombies1.size();

            if (cost < 200) {
                int count = cost / 50;
                for (int i = 0; i < count; i++) {
                    zombies.add(factory simple zombie);
                }
                break;
            }

            if (cost - zombies1.get(rand).getCost() >= 0) {
                this.zombies.add(zombies1.get(rand));
                cost -= zombies1.get(rand).getCost();
            } else {
                continue;
            }
        }
    }

}
