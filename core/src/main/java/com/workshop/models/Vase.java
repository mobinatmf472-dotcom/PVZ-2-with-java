package com.workshop.models;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.badlogic.gdx.math.Vector2;

public class Vase extends Entity {
    public enum Type { NORMAL, PLANT_VASE, GARGANTUAR_VASE }

    private Type type;
    private PlantType containedSeed;
    private ZombieType containedZombie;
    private boolean isBroken = false;


    public Vase(Type type, int row, int col) {
        this.type = type;
        this.setPosition(new Vector2(0, 0));
        this.getPosition().x = col * 100 + 50;
        this.getPosition().y = row * 100 + 50;

        switch (type) {
            case NORMAL -> {
                int rand = (int)(Math.random() * 100);
                int xPosition = rand % 3;
                if (xPosition == 0) {
                    containedZombie = null;
                    containedSeed = null;
                } else if (xPosition == 1) {
                    containedZombie = null;
                    int plantsSize = GeneralApp.getInstance().getAllPlants().size();
                    if (plantsSize > 0) {
                        containedSeed = GeneralApp.getInstance().getAllPlants().get(rand % plantsSize);
                    }
                } else {
                    containedSeed = null;
                    int zombiesSize = GeneralApp.getInstance().getAllZombies().size();
                    if (zombiesSize > 0) {
                        containedZombie = GeneralApp.getInstance().getAllZombies().get(rand % zombiesSize);
                    }
                }
            }
            case PLANT_VASE -> {
                containedZombie = null;
                int plantsSize = GeneralApp.getInstance().getAllPlants().size();
                if (plantsSize > 0) {
                    containedSeed = GeneralApp.getInstance().getAllPlants().get((int)(Math.random() * plantsSize));
                }
            }
            case GARGANTUAR_VASE -> {
                containedSeed = null;
                containedZombie = ZombieType.GARGANTUAR;
            }
        }
    }

    @Override
    public void update(float delta) {
    }

    public Type getType() { return type; }
    public boolean isBroken() { return isBroken; }
    public void setBroken(boolean broken) { isBroken = broken; }

    public static class SeedPacketDrop extends Entity {
        private PlantType plantType;
        private float aliveSeconds = 0f;
        private final float maxLifetimeSeconds = 15f; // was 150 ticks (10 ticks = 1 second)

        public SeedPacketDrop(PlantType plantType, int row, int col) {
            this.plantType = plantType;
            this.getPosition().x = col * 100 + 50;
            this.getPosition().y = row * 100 + 50;
        }

        public PlantType getPlantType() {
            return plantType;
        }

        @Override
        public void update(float delta) {
            aliveSeconds += delta;
            if (aliveSeconds >= maxLifetimeSeconds) {
                CurrentGameData.getCurrentGameData().unregisterEntity(this);
            }
        }
    }
}
