package models.gameModels.entities.zombies;

import models.gameModels.Vec2;
import models.gameModels.effects.Effect;
import models.gameModels.entities.Armor;
import models.gameModels.entities.Living;
import models.gameModels.entities.Moveable;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovementStrategy;
import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import models.gameModels.enums.LandType;
import models.gameModels.enums.ZombieState;
import models.gameModels.enums.ZombieTagType;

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
