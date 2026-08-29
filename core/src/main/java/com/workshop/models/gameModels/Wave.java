package com.workshop.models.gameModels;

import com.workshop.factories.ZombieFactory;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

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
        return waveCost;
    }

    public void setWaveCost(int waveCost) {
        this.waveCost = waveCost;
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
    private int waveCost;
    private List<Zombie> zombies = new ArrayList<>();
    List<ZombieType> zombies1 = GeneralApp.getCurrentGameData().getCurrGame().getAllowedZombies();

    private boolean allSpwaned = false;
    private int allHp=0;

    // زامبی‌های این موج را مشخص می‌کند
    public void determineTheZombies() {
        int cost = this.waveCost;

        if (GeneralApp.getInstance().getCurrentGameData() == null ||
                GeneralApp.getInstance().getCurrentGameData().getCurrGame() == null) {
            return;
        }

        while (cost > 0) {
            int rand = (int) (rnd() * 100) % zombies1.size();

            if (cost < 200) {
                fillRemainderWithBasicZombies(cost);
                break;
            }
            int spawnRow = (int) (rnd() * 5);
            Tile  tile = GeneralApp.getCurrentGameData().findTile(spawnRow,9);
            Zombie zombie = tile != null ? ZombieFactory.createNewZombie(zombies1.get(rand), tile) : null;

            if (zombie != null && cost - zombie.getCost() >= 0) {
                this.zombies.add(zombie);
                allHp += zombie.getHp();
                cost -= zombie.getCost();
                placeZombieAtSpawn(zombie, spawnRow);
            }
            else {
                continue;
            }
        }
    }

    private void fillRemainderWithBasicZombies(int cost) {
        int basicZombieCost = Math.max(1, (int) Math.round(
                ZombieType.DEFAULT.getWaveCost() * GeneralApp.difficultyDecreaseFactor()));
        while (cost >= basicZombieCost) {
            int spawnRow = (int) (rnd() * 5);
            Tile  tile = GeneralApp.getCurrentGameData().findTile(spawnRow,9);
            Zombie zombie=ZombieFactory.createNewZombie(ZombieType.DEFAULT,tile);
            zombies.add(zombie);
            allHp += zombie.getHp();
            cost -= zombie.getCost();
            placeZombieAtSpawn(zombie, spawnRow);
        }
    }

    private void placeZombieAtSpawn(Zombie zombie, int spawnRow) {
        if (zombie.getPosition() != null) {
            // ستون ۹ ستون فرضی ورود است؛ King باید یک ستون جلوتر (اولین ستون اصلی) بایستد
            int spawnCol = zombie.getType() == ZombieType.KING ? 8 : 9;
            zombie.getPosition().x = spawnCol * 100 + 50;
            zombie.getPosition().y = spawnRow * 100 + 50;
        }
        zombie.setRow(spawnRow);
    }

    public int getAllHp() {
        return allHp;
    }
}
