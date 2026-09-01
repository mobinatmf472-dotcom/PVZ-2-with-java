package com.workshop.models.gameModels.entities.zombies;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.effects.Hypnotized;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.ZombieAbilityTiming;
import com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.FlyingMovement;
import com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.NormalMovement;
import com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import com.workshop.models.gameModels.enums.*;
import com.workshop.services.ZombieCombatService;
import com.workshop.services.ZombieMovementService;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;

public class Zombie extends CombatLivings implements Moveable {

    private final ZombieType type;
    private Vector2 speed;
    private ZombieState zombieState;
    private final List<ZombieAbility> abilities = new ArrayList<>();
    private List<ZombieTagType> tags;
    private NormalMovement movementStrategy;
    private AttackStrategy attackStrategy;
    private int row;
    private int cost;
    private int eatDps;

    private CombatLivings target = null;

    private static final float HIT_FLASH_DURATION_SECONDS = 0.15f;
    private float hitFlashSecondsRemaining = 0f;

    private float abilityAnimationSecondsRemaining = 0f;

    public void triggerAbilityAnimation(float durationSeconds) {
        this.abilityAnimationSecondsRemaining = Math.max(this.abilityAnimationSecondsRemaining, durationSeconds);
    }

    private CombatLivings pendingAllstarKickTarget;

    public void beginAllstarKick(CombatLivings target, float durationSeconds) {
        this.pendingAllstarKickTarget = target;
        triggerAbilityAnimation(durationSeconds);
    }

    public boolean hasPendingAllstarKick() {
        return pendingAllstarKickTarget != null;
    }

    private ArrayList<ArmorType> armors;
    private ArrayList<Integer> armorsHp;

    private boolean isUnderWater = false;
    private boolean hasEatenPlant = false;
    private boolean isHypnotized;
    private boolean torchLit = false;
    private boolean dynamiteLit = false;
    private boolean comingFromBehind = false;
    private boolean barrelDroppedAsObstacle = false;
    private boolean hasThrownImp = false;
    public static final float EXPLORER_BURN_RANGE = 100f;

    public static final float Z_GROUND = 100f;
    private float z = Z_GROUND;
    private float speedZ = 0f;
    private boolean airborne = false;
    private float throwTargetX = -1f;

    private boolean killedByExplosion = false;
    private float deathAnimSecondsLeft = 0f;

    private boolean glowing = Math.random() < 0.05;

    public boolean isGlowing() { return glowing; }
    public void setGlowing(boolean glowing) { this.glowing = glowing; }

    private static final java.util.concurrent.atomic.AtomicInteger NET_ID_COUNTER =
            new java.util.concurrent.atomic.AtomicInteger(1);
    private int netId = NET_ID_COUNTER.getAndIncrement();

    public int getNetId() { return netId; }
    public void setNetId(int netId) { this.netId = netId; }

    // زامبی را بر اساس نوعش می‌سازد و توانایی‌هایش را تنظیم می‌کند
    public Zombie(ZombieType type, float xPosition, float yPosition) {
        super((int) Math.round(type.getFirstHp() * GeneralApp.difficultyIncreaseFactor()));
        this.type = type;
        this.row = (int)(yPosition / 100);

        this.cost = Math.max(1, (int) Math.round(type.getWaveCost() * GeneralApp.difficultyDecreaseFactor()));
        this.eatDps = (int) Math.round(type.getEatDps() * GeneralApp.difficultyIncreaseFactor());

        this.attackStrategy = type.createAttackStrategy();

        this.tags = new ArrayList<>(type.getTags());

        ZombieAbility ability = type.createAbility(this);
        if (ability != null) {
            ability.configureTiming(
                    ZombieAbilityTiming.actionDurationSeconds(type),
                    ZombieAbilityTiming.cooldownSeconds(type));
            this.abilities.add(ability);
        }

        this.armors = new ArrayList<>(type.getDefaultArmors());
        this.armorsHp = new ArrayList<>();
        ZombieCombatService.syncArmors(this);

        this.zombieState = ZombieState.MOVING;
        this.movementStrategy= new NormalMovement();

        this.position = new Vector2(xPosition, yPosition);
        this.speed = new Vector2((float) (-type.getSpeedPerTick() * GeneralApp.difficultyIncreaseFactor()), 0);
        this.isHypnotized = false;
        this.torchLit = hasTag(ZombieTagType.HAD_BURNER);
        this.dynamiteLit = type == ZombieType.PROSPECTOR;
    }

    public ArrayList<ArmorType> getArmorsRaw() { return armors; }
    public void setArmorsRaw(ArrayList<ArmorType> armors) { this.armors = armors; }
    public ArrayList<Integer> getArmorsHpRaw() { return armorsHp; }
    public void setArmorsHpRaw(ArrayList<Integer> armorsHp) { this.armorsHp = armorsHp; }

    public ArrayList<ArmorType> getArmors() { return ZombieCombatService.getArmors(this); }

    public ArrayList<Integer> getArmorsHp() { return ZombieCombatService.getArmorsHp(this); }

    public boolean hasMetallicArmor() { return ZombieCombatService.hasMetallicArmor(this); }

    // خلع یک شیء فلزی بیرونی (آخرین زره فلزی) همراه با HP متناظرش — بدون CME و بدون به هم ریختن armorsHp
    public boolean stealOneMetallicArmor() { return ZombieCombatService.stealOneMetallicArmor(this); }

    public int stealAllMetallicArmors() { return ZombieCombatService.stealAllMetallicArmors(this); }

    public void takeDamage(int damage) {
        ZombieCombatService.applyDamage(this, damage, false);
    }

    public void takeDamageHittingBarrel(int damage) {
        ZombieCombatService.applyDamage(this, damage, true);
    }

    public void takeDamageDirectly(int damage) {
        if (isDeadOrDying()) return;

        this.hp -= damage;
        triggerHitFlash();
    }

    public void takeExplosionDamage(int damage) {
        if (isDeadOrDying()) return;
        takeDamage(damage);
        this.killedByExplosion = (this.hp <= 0);
    }

    @Override
    public void decreaseHP(int decreasing) {
        takeDamageDirectly(decreasing);
    }

    private void triggerHitFlash() {
        this.hitFlashSecondsRemaining = HIT_FLASH_DURATION_SECONDS;
    }

    public void setHitFlashActive(boolean active) {
        this.hitFlashSecondsRemaining = active ? HIT_FLASH_DURATION_SECONDS : 0f;
    }

    public float getHitFlashSecondsRemaining() { return hitFlashSecondsRemaining; }
    public void setHitFlashSecondsRemaining(float seconds) { this.hitFlashSecondsRemaining = seconds; }

    public String dying() { return ZombieCombatService.dying(this); }

    private float spawnTime = -1;
    private float spawnX = -1f;
    public float getSpawnTime() { return spawnTime; }
    public void setSpawnTime(float spawnTime) { this.spawnTime = spawnTime; }
    public float getSpawnX() { return spawnX; }
    public void setSpawnX(float spawnX) { this.spawnX = spawnX; }

    // ستون‌هایی که زامبی از نقطهٔ ورود به سمت خانه جلو آمده (زامبی‌ها به چپ می‌روند)
    public float getColumnsAdvanced() {
        if (spawnX < 0f || position == null) return 0f;
        return (spawnX - position.x) / 100f;
    }

    public boolean hasAdvancedAtLeast(float columns) {
        return getColumnsAdvanced() >= columns;
    }

    private com.workshop.models.gameModels.enums.ZombieAttackFx attackFx =
            com.workshop.models.gameModels.enums.ZombieAttackFx.NONE;
    private float attackFxSeconds = 0f;

    public void setAttackFx(com.workshop.models.gameModels.enums.ZombieAttackFx fx) {
        this.attackFx = (fx == null)
                ? com.workshop.models.gameModels.enums.ZombieAttackFx.NONE : fx;
        this.attackFxSeconds = 0f;
    }

    public void clearAttackFx() {
        this.attackFx = com.workshop.models.gameModels.enums.ZombieAttackFx.NONE;
        this.attackFxSeconds = 0f;
    }

    public com.workshop.models.gameModels.enums.ZombieAttackFx getAttackFx() {
        return attackFx;
    }

    public float getAttackFxSeconds() {
        return attackFxSeconds;
    }

    public void setAttackFxSeconds(float seconds) { this.attackFxSeconds = seconds; }

    // هر فریم حرکت، حمله و توانایی‌های زامبی را بر اساس delta به‌روز می‌کند
    public void update(float delta) { ZombieCombatService.update(this, delta); }

    public boolean shouldPassThroughPlant(Plant plant) {
        return type == ZombieType.DODO && FlyingMovement.isDodoObstacle(plant);
    }

    public boolean isUnderWater() { return isUnderWater; }
    public void setUnderWater(boolean underWater) { this.isUnderWater = underWater; }

    public boolean isFlyingNow() {
        if (airborne) return true;
        return movementStrategy != null
                && movementStrategy.getFlyingMovement() != null
                && !movementStrategy.getFlyingMovement().isOnGround();
    }

    public boolean isDeadOrDying() { return ZombieCombatService.isDeadOrDying(this); }

    public boolean isNearFinishLine() { return ZombieCombatService.isNearFinishLine(this); }

    public boolean isIgnoredByForwardProjectiles() { return ZombieCombatService.isIgnoredByForwardProjectiles(this); }

    public boolean isAirborne() { return airborne; }
    public void setAirborne(boolean airborne) { this.airborne = airborne; }
    public float getZ() { return z; }
    public void setZ(float z) { this.z = z; }
    public float getSpeedZ() { return speedZ; }
    public void setSpeedZ(float speedZ) { this.speedZ = speedZ; }
    public float getThrowTargetX() { return throwTargetX; }
    public void setThrowTargetX(float throwTargetX) { this.throwTargetX = throwTargetX; }
    public boolean isKilledByExplosion() { return killedByExplosion; }
    public float getDeathAnimSecondsLeft() { return deathAnimSecondsLeft; }
    public void setDeathAnimSecondsLeft(float seconds) { this.deathAnimSecondsLeft = seconds; }

    public float getHeightAboveGround() {
        return airborne ? Math.max(0f, Z_GROUND - z) : 0f;
    }

    public AttackStrategy getAttackStrategy() {
        return attackStrategy;
    }

    public String getAttackAnimClipName() { return ZombieCombatService.getAttackAnimClipName(this); }

    public String getAbilityAnimClipName() { return ZombieCombatService.getAbilityAnimClipName(this); }

    // این زامبی را با یک قوس فرضی روی محور z به سمت targetX پرتاب می‌کند (پرتاب ایمپ)
    public void launchTowards(float targetX) {
        ZombieMovementService.launchTowards(this, targetX, null);
    }

    public void launchTowards(float targetX, Vector2 throwOffset) {
        ZombieMovementService.launchTowards(this, targetX, throwOffset);
    }

    public boolean isSubmerged() { return ZombieMovementService.isSubmerged(this); }

    public boolean isFrozenSolid() {
        for (Effect effect : getEffects()) {
            if (effect instanceof ZombieFrozen) return true;
        }
        return false;
    }

    public boolean isHasEatenPlant() { return hasEatenPlant; }
    public void setHasEatenPlant(boolean hasEatenPlant) { this.hasEatenPlant = hasEatenPlant; }

    public static final float ARCADE_MACHINE_FRONT_OFFSET = 170f;

    public boolean isPushingArcadeMachine() {
        return type == ZombieType.ARCADE
                && armors != null
                && armors.contains(ArmorType.ARCADE_MACHINE);
    }

    public boolean isPushingIceBlocks() {
        return type == ZombieType.TROGLOBITE && !getPushedIceChain().isEmpty();
    }

    public boolean isPushingObject() {
        return isPushingArcadeMachine() || isPushingIceBlocks();
    }

    public float getCollisionX() { return ZombieMovementService.getCollisionX(this); }

    public float getPushFrontX() { return ZombieMovementService.getPushFrontX(this); }

    public List<Zombie> getPushedIceChain() { return ZombieMovementService.getPushedIceChain(this); }

    public boolean pushFrontReached(Plant plant) { return ZombieMovementService.pushFrontReached(this, plant); }

    public Vector2 getSpeed() { return speed; }
    public void setSpeed(Vector2 speed) { this.speed = speed; }

    public ZombieState getZombieState() { return zombieState; }
    public void setZombieState(ZombieState zombieState) { this.zombieState = zombieState; }

    // انیمیتور با این متد می‌فهمد آیا همین الان باید جلوه‌ی روشن‌شدنِ رنگِ ضربه رویِ انیمیشنِ
    // واقعیِ در حال پخش (هرچه که باشد) اعمال شود یا نه؛ خودِ zombieState/انیمیشن دست‌نخورده می‌ماند
    public boolean isHit() { return hitFlashSecondsRemaining > 0f; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }

    // =================================================================
    // گردباد (فصل مصر باستان): وقتی AncientEgyptStrategy.onZombieEntering زامبی را چند خانه
    // جلوتر می‌اندازد، این تایمر برای مدتی (پیش‌فرض AncientEgyptChapter.TORNADO_DELAY_SECONDS)
    // حرکتِ زامبی را کاملاً متو��ف می‌کند تا انیمیشنِ گردباد رویش پخش شود؛ بعد از اتمامِ آن،
    // زامبی طبیعی شروع به حرکت می‌کند. GameView از isInTornado() برای رسمِ جلوه‌ی گردباد
    // (به‌صورت یک پاسِ جداگانه، روی همه‌چیزِ دیگرِ صفحه) استفاده می‌کند.
    // =================================================================
    private float tornadoDelaySeconds = 0f;

    public boolean isInTornado() {
        return tornadoDelaySeconds > 0f;
    }

    public void startTornadoDelay(float durationSeconds) {
        this.tornadoDelaySeconds = Math.max(this.tornadoDelaySeconds, durationSeconds);
    }

    public float getTornadoDelaySeconds() { return tornadoDelaySeconds; }
    public void setTornadoDelaySeconds(float seconds) { this.tornadoDelaySeconds = seconds; }

    public ZombieType getType() { return type; }

    @Override
    public int getHp() { return hp; }

    // سینکِ مسابقه‌ی دونفره: firstHpِ میزبان روی کلاینتِ آینه‌ای اورراید می‌شود تا درصدِ جانِ
    // ظاهری (ریختنِ دست/سر و...) برای هر دو بازیکن یکی باشد، حتی اگر سختیِ بازیِ دو طرف فرق کند.
    // مقدارِ <= 0 یعنی اوررایدی فعال نیست (حالتِ عادی تک‌نفره/میزبان).
    private int maxHpOverride = -1;
    public void setMaxHpOverride(int maxHp) { this.maxHpOverride = maxHp; }

    @Override
    public int getFirstHp() {
        return maxHpOverride > 0 ? maxHpOverride : super.getFirstHp();
    }

    public int getCost() { return cost; }
    public int getEatDps() { return eatDps; }
    public List<ZombieAbility> getAbilities() { return abilities; }

    public CombatLivings getTarget() { return target; }
    public void setTarget(CombatLivings target) { this.target = target; }

    public NormalMovement getMovementStrategy() { return movementStrategy; }

    public void updateCombatEffects(float delta) { updateEffects(delta); }

    public float getAbilityAnimationSecondsRemaining() { return abilityAnimationSecondsRemaining; }
    public void setAbilityAnimationSecondsRemaining(float seconds) {
        this.abilityAnimationSecondsRemaining = seconds;
    }

    public CombatLivings getPendingAllstarKickTarget() { return pendingAllstarKickTarget; }
    public void setPendingAllstarKickTarget(CombatLivings target) { this.pendingAllstarKickTarget = target; }

    public void forceStopAttackingIfTargeting(CombatLivings removedTarget) {
        ZombieCombatService.forceStopAttackingIfTargeting(this, removedTarget);
    }

    public void prepareForAttacking(CombatLivings target) {
        ZombieCombatService.prepareForAttacking(this, target);
    }

    public boolean hasTag(ZombieTagType tag) {
        if (tags == null) return false;
        return tags.contains(tag);
    }

    public boolean didDropBarrelAsObstacle() {
        return barrelDroppedAsObstacle;
    }

    public void setBarrelDroppedAsObstacle(boolean dropped) { this.barrelDroppedAsObstacle = dropped; }

    public boolean hasAttachedBarrel() { return ZombieCombatService.hasAttachedBarrel(this); }

    public boolean hasThrownImp() {
        return hasThrownImp;
    }

    public void markImpThrown() {
        this.hasThrownImp = true;
    }

    public boolean isTorchLit() { return torchLit; }

    public void extinguishTorch() {
        if (!hasTag(ZombieTagType.HAD_BURNER)) return;
        torchLit = false;
    }

    public void lightTorch() {
        if (!hasTag(ZombieTagType.HAD_BURNER)) return;
        torchLit = true;
    }

    public boolean isDynamiteLit() { return dynamiteLit; }
    public void setDynamiteLit(boolean dynamiteLit) { this.dynamiteLit = dynamiteLit; }

    public boolean isComingFromBehind() { return comingFromBehind; }
    public void setComingFromBehind(boolean comingFromBehind) { this.comingFromBehind = comingFromBehind; }

    public void extinguishDynamite() {
        if (type != ZombieType.PROSPECTOR || comingFromBehind) return;
        dynamiteLit = false;
    }

    public boolean isJugglerSpinning() {
        for (ZombieAbility ability : abilities) {
            if (ability instanceof com.workshop.models.gameModels.entities.zombies.zombieAbilities.DefenceSpin spin
                    && spin.isSpinning()) return true;
        }
        return false;
    }

    public void beginJugglerSpin() {
        for (ZombieAbility ability : abilities) {
            if (ability instanceof com.workshop.models.gameModels.entities.zombies.zombieAbilities.DefenceSpin spin) {
                spin.beginSpin();
                return;
            }
        }
    }

    public boolean isHypnotized() { return isHypnotized; }
    public void setHypnotized(boolean hypnotized) {
        this.isHypnotized = hypnotized;
        if (hypnotized) {
            for (Effect effect : effects) {
                if (effect instanceof Hypnotized) return;
            }
            effects.add(new Hypnotized());
        }
    }

    // زامبی را به ردیف مقصد جابه‌جا می‌کند
    public void moveToRow(int newRow) {
        ZombieMovementService.moveToRow(this, newRow);
    }

    public void shiftLane() {
        ZombieMovementService.shiftLane(this);
    }

    public Tile getTile(){
        return CurrentGameData.getCurrentGameData().findTile(getRow(), getColumn());
    }

    // وضعیت زامبی را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public ZombieDTO toDTO() {
        return ZombieMovementService.toDTO(this);
    }

    public void restoreFromDTO(ZombieDTO dto) {
        ZombieMovementService.restoreFromDTO(this, dto);
    }
}
