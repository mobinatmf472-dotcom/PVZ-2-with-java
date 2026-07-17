package models.gameModels;

import factories.ZombieFactory;
import models.GeneralApp;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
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

    // Score game: seedable random source so the daily zombie generation is identical for all users
    private static java.util.Random scoreRandom = null;
    public static void setScoreRandom(java.util.Random random) { scoreRandom = random; }
    private static double rnd() { return scoreRandom != null ? scoreRandom.nextDouble() : Math.random(); }

    public Wave (int waveCost, int index) {
        setWaveCost(waveCost);
        setIndex(index);
        determineTheZombies();
    }
    public Wave(int waveCost, int index, List<ZombieType> zombies1) {
        setWaveCost(waveCost);
        setIndex(index);
        this.zombies1 = zombies1;
        determineTheZombies();
    }


    private int index;
    private int WaveCost; //the difficulty
    private List<Zombie> zombies = new ArrayList<>();
    List<ZombieType> zombies1 = GeneralApp.getCurrentGameData().getCurrGame().getAllowedZombies();

    private boolean allSpwaned = false;
    private int allHp=0;

    public void determineTheZombies() {
        int cost = this.WaveCost;

        // اطمینان از اینکه دیتای بازی وجود دارد
        if (GeneralApp.getInstance().getCurrentGameData() == null ||
                GeneralApp.getInstance().getCurrentGameData().getCurrGame() == null) {
            return;
        }

        while (cost > 0) {
            int rand = (int) (rnd() * 100) % zombies1.size();

            if (cost < 200) {
                // fill the remaining budget with basic zombies: random row 0..4,
                // real zombie hp added to allHp, and the cost actually deducted
                while (cost >= ZombieType.DEFAULT.getWaveCost()) {
                    int spawnRow = (int) (rnd() * 5);
                    Tile  tile = GeneralApp.getCurrentGameData().findTile(spawnRow,9);
                    Zombie zombie=ZombieFactory.createNewZombie(ZombieType.DEFAULT,tile);
                    zombies.add(zombie);
                    if (zombie.getPosition() != null) {
                        zombie.getPosition().x = 9*100 + 50;
                        zombie.getPosition().y = spawnRow * 100 + 50;
                    }
                    zombie.setRow(spawnRow);

                    allHp += zombie.getHp();
                    cost -= zombie.getCost();
                }
                break;
            }
            int spawnRow = (int) (rnd() * 5); // random row per zombie (was: index % 5)
            Tile  tile = GeneralApp.getCurrentGameData().findTile(spawnRow,9);
            Zombie zombie = tile != null ? ZombieFactory.createNewZombie(zombies1.get(rand), tile) : null;

            if (zombie != null && cost - zombie.getCost() >= 0) {
                this.zombies.add(zombie);
                allHp += zombie.getHp();
                cost -= zombie.getCost();

                if (zombie.getPosition() != null) {
                    zombie.getPosition().x = 9*100 + 50; // آخرین ستون زمین
                    zombie.getPosition().y = spawnRow * 100 + 50;
                }
                zombie.setRow(spawnRow);
            }
            else {
                continue;
            }
        }
    }

    public int getAllHp() {
        return allHp;
    }

    public void setAllHp(int allHp) {
        this.allHp = allHp;
    }
}
