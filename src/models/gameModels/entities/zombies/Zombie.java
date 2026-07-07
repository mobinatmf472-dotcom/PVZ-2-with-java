package models.gameModels.entities.zombies;

import models.gameModels.Vec2;
import models.gameModels.effects.Effect;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.Moveable;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.NormalMovement;
import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.LandType;
import models.gameModels.enums.ZombieState;
import models.gameModels.enums.ZombieTagType;

import java.util.ArrayList;
import java.util.List;

public class Zombie extends CombatLivings implements Moveable {

    private String type;//final
    private Vec2 speed;
    private ZombieState zombieState;//come
    private final List<ZombieAbility> abilities= new ArrayList<>();
    private List<ZombieTagType> tags;
    private NormalMovement movementStrategy;
    private AttackStrategy attackStrategy;//final
    private int row;
    private LandType land;
    private boolean CanSpawnPlantFood;//final
//    private ArrayList<Armor> armors;
    private int cost;//final
    private int eatDps;//final
    private int hp;

    private int hitPoints;//final
    private int wavePointCost;//final
    private Plant target=null;
    private ZombieState previousState;
    private int hitDurationTicks = 10;
    private int currentHitTick = 0;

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
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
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

    public String getType() {
        return type;
    }

    public List<ZombieAbility> getAbilities() {
        return abilities;
    }

    public void setHitPoints(int hitPoints) {
        this.hitPoints = hitPoints;
    }

    public void setWavePointCost(int wavePointCost) {
        this.wavePointCost = wavePointCost;
    }

    public Plant getTarget() {
        return target;
    }

    public void prepareForAttacking(Plant target) {
        this.target = target;
        zombieState = ZombieState.ATTACKING;
    }

    public boolean hasTag(ZombieTagType tag){
         return tags.contains(tag);
    }

    private void updateHit() {
        if (zombieState == ZombieState.HIT) {
            currentHitTick++;

            if (currentHitTick >= hitDurationTicks) {
                if (previousState != null) {
                    zombieState = previousState;
                } else {
                    // استفاده از استیت دقیق شما برای بازگشت به حرکت
                    zombieState = ZombieState.MOVING;
                }
                currentHitTick = 0;
            }
        }
    }

    public void update(){
        if (zombieState != null && zombieState.toString().equals("DEAD")) {
            return;
        }

        // ۲. آپدیت تایمر وضعیت Hit
        updateHit();

        // ۳. (اختیاری) توقف حرکت و حمله در حین پخش انیمیشن ضربه
        if (zombieState == ZombieState.HIT) {
            return; // اگر می‌خواهی زامبی موقع ضربه خوردن هم به حرکتش ادامه بده، این خط رو پاک کن
        }

        //update speed( if attacking-> 0)
        for (ZombieAbility ability: abilities){
            ability.update();
        }


        updateEffects();

        if (zombieState==ZombieState.ATTACKING)
            attackStrategy.attack(target);

        if ( target==null){
            // come
            zombieState= ZombieState.MOVING;
        }
        // abilities must be done
        changePosition(speed);
    }

    // abilities deleting themselves

}
