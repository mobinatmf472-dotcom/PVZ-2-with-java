package models.gameModels.entities.zombies;

import models.gameModels.Vec2;
import models.gameModels.effects.Effect;
import models.gameModels.entities.Living;
import models.gameModels.entities.Moveable;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.NormalMovement;
import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.LandType;
import models.gameModels.enums.ZombieState;
import models.gameModels.enums.ZombieTagType;

import java.util.ArrayList;
import java.util.List;

public class Zombie extends Living implements Moveable {
    public String getType() {
        return type;
    }

    private String type;//final
    private Vec2 speed;
    private ZombieState zombieState;

    public List<ZombieAbility> getAbilities() {
        return abilities;
    }

    public void setAbilities(List<ZombieAbility> abilities) {
        this.abilities = abilities;
    }

    private List<ZombieAbility> abilities;//final
    private List<Effect> effects;
    private List<ZombieTagType> tags;
    private NormalMovement movementStrategy;
    private AttackStrategy attackStrategy;//final
    private int row;
    private LandType land;
    private boolean CanSpawnPlantFood;//final
//    private ArrayList<Armor> armors;
    private int cost;//final
    private int eatDps;//final
    private int hitPoints;//final
    private int wavePointCost;//final

    public ArrayList<ArmorType> getArmor() {
        return armor;
    }

    public void setArmor(ArrayList<ArmorType> armor) {
        this.armor = armor;
    }

    private ArrayList<ArmorType> armor;

    public boolean isUnderWater() {
        return isUnderWater;
    }

    public void setUnderWater(boolean underWater) {
        isUnderWater = underWater;
    }

    private boolean isUnderWater = false;

    public void setHasEatenPlant(boolean hasEatenPlant) {
        this.hasEatenPlant = hasEatenPlant;
    }

    public boolean isHasEatenPlant() {
        return hasEatenPlant;
    }

    private boolean hasEatenPlant = false;

    @Override
    public void changePosition(Vec2 distance) {

    }

    public Vec2 getSpeed() {
        return speed;
    }

    public void setSpeed(Vec2 speed) {
        this.speed = speed;
    }

    public ZombieState getZombieState() {
        return zombieState;
    }

    public void setZombieState(ZombieState zombieState) {
        this.zombieState = zombieState;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public LandType getLand() {
        return land;
    }

    public boolean isCanSpawnPlantFood() {
        return CanSpawnPlantFood;
    }

    @Override
    public int getHp(){
        //toComplete
        return 0;
    }

    public void setMovementStrategy(NormalMovement movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    public void destroyPushingObj(){}

    public void removeArmor(){}

    public void addArmor(){}

    public int getCost() {
        return cost;
    }

    public int getEatDps() {
        return eatDps;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getWavePointCost() {
        return wavePointCost;
    }

    public void update(){}
}
