package model.gameModels.entities.zombies;

import model.gameModels.Vec2;
import model.gameModels.effects.Effect;
import model.gameModels.entities.Armor;
import model.gameModels.entities.Living;
import model.gameModels.entities.Moveable;
import model.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import model.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovementStrategy;
import model.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import model.gameModels.enums.LandType;
import model.gameModels.enums.ZombieState;
import model.gameModels.enums.ZombieTagType;

import java.util.ArrayList;
import java.util.List;

public class Zombie extends Living implements Moveable {
    private String type;
    private Vec2 speed;
    private ZombieState zombieState;
    private List<ZombieAbility> abilities;
    private List<Effect> effects;
    private List<ZombieTagType> tags;
    private MovementStrategy movementStrategy;
    private AttackStrategy attackStrategy;
    private int row;
    private LandType land;
    private boolean CanSpawnPlantFood;
    private ArrayList<Armor> armors;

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

    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    public void destroyPushingObj(){}

    public void removeArmor(){}

    public void addArmor(){}

    public void update(){}
}
