package models.gameModels.entities.zombies;

import ObjectDTO.ZombieDTO;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.effects.Hypnotized;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.Moveable;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.NormalMovement;
import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import models.gameModels.enums.*;

import java.util.ArrayList;
import java.util.List;

public class Zombie extends CombatLivings implements Moveable {

    private final ZombieType type; // final
    private Vec2 speed;
    private ZombieState zombieState;
    private final List<ZombieAbility> abilities = new ArrayList<>();
    private List<ZombieTagType> tags;
    private NormalMovement movementStrategy;
    private AttackStrategy attackStrategy; // final
    private int row;
    private LandType land;
    private boolean CanSpawnPlantFood; // final
    private int cost; // final
    private int eatDps; // final
    private int wavePointCost; // final

    private CombatLivings target = null;

    private ZombieState previousState;
    private int hitDurationTicks = 10;
    private int currentHitTick = 0;

    private ArrayList<ArmorType> armors;
    private ArrayList<Integer> armorsHp; // لیست موازی برای نگه داشتن جان هر آرمور

    private boolean isUnderWater = false;
    private boolean hasEatenPlant = false;
    private boolean isHypnotized;

    // کانستراکتور اصلی برای ساخت زامبی از روی دیتای ZombieType
    /**
     * کانستراکتور اصلی: زامبی با موقعیت دقیق پیکسلی (x,y) ساخته می‌شود.
     * ردیف از y مشتق می‌شود (row = y / 100).
     * برای ساخت روی تایل از ZombieFactory.createNewZombie استفاده کنید.
     */
    public Zombie(ZombieType type, float x, float y) {
        super(type.getFirstHp()); // مقداردهی HP اولیه
        this.type = type;         // استفاده از اینام ZombieType
        // ردیف از مختصات y مشتق می‌شود
        this.row = (int)(y / 100);

        // 🌟 مقادیر پایه از فایل اکسل (داخل اینام ZombieType)
        this.cost = type.getWaveCost();          // هزینه‌ای که از بودجه موج مصرف می‌شود
        this.wavePointCost = type.getWaveCost();
        this.eatDps = type.getEatDps();

        // مقداردهی استراتژی حمله
        this.attackStrategy = type.createAttackStrategy();

        // مقداردهی تگ‌ها
        this.tags = new ArrayList<>(type.getTags());

        // مقداردهی قابلیت‌های ویژه (Ability)
        ZombieAbility ability = type.createAbility(this);
        if (ability != null) {
            this.abilities.add(ability);
        }

        // مقداردهی آرمورهای پیش‌فرض
        this.armors = new ArrayList<>(type.getDefaultArmors());
        this.armorsHp = new ArrayList<>();
        syncArmors(); // همگام‌سازی لیست جان زره‌ها با آرمورهای اضافه شده

        // مقداردهی اولیه وضعیت
        this.zombieState = ZombieState.MOVING;
        this.movementStrategy= new NormalMovement();

        // موقعیت دقیق پیکسلی که از بیرون داده شده
        this.position = new Vec2(x, y);
        this.speed = new Vec2(-type.getSpeedPerTick(), 0);
        this.isHypnotized = false;
    }

    // ==========================================
    // متدهای مدیریت آرمور
    // ==========================================

    // این متد جادویی باعث میشه حتی اگر از کلاس‌های دیگه با getArmors().add زره اضافه کردید،
    // جان زره به طور خودکار به لیست armorsHp اضافه بشه تا ارور نگیرید!
    private void syncArmors() {
        if (armors == null) armors = new ArrayList<>();
        if (armorsHp == null) armorsHp = new ArrayList<>();

        while (armorsHp.size() < armors.size()) {
            armorsHp.add(armors.get(armorsHp.size()).getHp());
        }
        while (armorsHp.size() > armors.size()) {
            armorsHp.remove(armorsHp.size() - 1);
        }
    }

    public ArrayList<ArmorType> getArmors() {
        syncArmors();
        return armors;
    }

    /** HP of each armor (parallel to getArmors()); used by the zombies info command. */
    public ArrayList<Integer> getArmorsHp() {
        syncArmors();
        return armorsHp;
    }

    public void setArmors(ArrayList<ArmorType> armors) {
        this.armors = armors;
        this.armorsHp = new ArrayList<>();
        syncArmors();
    }

    // ==========================================
    // متدهای مدیریت دریافت دمیج (عادی و مستقیم)
    // ==========================================

    // دریافت دمیج عادی (اول زره‌ها دمیج می‌خورند)
    public void takeDamage(int damage) {
        if (zombieState != null && zombieState == ZombieState.DEAD) return;

        syncArmors();
        int remainingDamage = damage;

        // دمیج اول به بیرونی‌ترین زره (آخرین عضو لیست) می‌خورد
        for (int i = armors.size() - 1; i >= 0; i--) {
            if (remainingDamage <= 0) break;

            int currentArmorHp = armorsHp.get(i);
            if (currentArmorHp > remainingDamage) {
                armorsHp.set(i, currentArmorHp - remainingDamage);
                remainingDamage = 0;
            } else {
                remainingDamage -= currentArmorHp;
                armors.remove(i);
                armorsHp.remove(i);
            }
        }

        // اگر دمیجی از زره‌ها عبور کرد، از جان خود زامبی کم می‌شود
        if (remainingDamage > 0) {
            this.hp -= remainingDamage;
        }

        checkOrHit();
    }

    // دریافت دمیج مستقیم (بای‌پس کردن زره‌ها، مناسب برای سم و قارچ‌های بنفش)
    public void takeDamageDirectly(int damage) {
        if (zombieState != null && zombieState == ZombieState.DEAD) return;

        this.hp -= damage;
        checkOrHit();
    }

    // unified hp: external decreaseHP goes through the zombie damage flow so that
    // death is always handled by update() -> dying() (not Living.die() directly)
    @Override
    public void decreaseHP(int decreasing) {
        takeDamageDirectly(decreasing);
    }

    private void checkOrHit() {

            if (this.zombieState != ZombieState.HIT) {
                this.previousState = this.zombieState;
            }
            this.zombieState = ZombieState.HIT;
            this.currentHitTick = 0;
    }

    public String dying() {
        // 🌟 die() به صورت خودکار زامبی را از تمام لیست‌های CurrentGameData و تایلش حذف می‌کند
        die();
        this.zombieState = ZombieState.DEAD;

        // شمارش زامبی‌های کشته‌شده در این مرحله (برای مرحله ویژه نبرد زمان‌دار و آمار)
        if (CurrentGameData.getCurrentGameData() != null) {
            CurrentGameData.getCurrentGameData().increaseKilledZombies();
        }

        // برگرداندن خورشیدهای دزدیده‌شده هنگام مرگ
        for (ZombieAbility ability : abilities) {
            if (ability instanceof models.gameModels.entities.zombies.zombieAbilities.StealSun stealSunAbility) {
                stealSunAbility.returnSuns();
            }
        }

        // Barrel Roller (doc): if the zombie dies before its barrel breaks, the barrel stays
        // in place as a tile feature (just like a grave). Straight shots hit it, zombies walk through it.
        if (type == ZombieType.BARREL_ROLLER && getArmors().contains(ArmorType.BARREL)
                && CurrentGameData.getCurrentGameData() != null) {
            Tile[][] gamePlay = CurrentGameData.getCurrentGameData().getGamePlay();
            int barrelRow = getRow();
            int barrelCol = getColumn();
            if (barrelRow >= 0 && barrelRow < gamePlay.length && barrelCol >= 0 && barrelCol < gamePlay[barrelRow].length
                    && gamePlay[barrelRow][barrelCol] != null && !gamePlay[barrelRow][barrelCol].hasBarrel()) {
                gamePlay[barrelRow][barrelCol].setBarrel(new models.gameModels.entities.Barrel());
                CurrentGameData.postMessage(String.format("The barrel remains at (%d, %d)", barrelCol, barrelRow));
            }
        }

        models.gameModels.CurrentGameData.postMessage(type + " died!");

        // 🌟 طبق داک: با کشته شدن زامبی ۱۰٪ شانس درپ آیتم وجود دارد
        // آپدیت پیشرفت کوئست‌ها (شکارچی chapter، سرعت عمل، تقریبا پیروز)
        String questMessages = services.QuestService.onZombieKilled(this);
        String dropMessage = rollItemDrop();
        String result = questMessages + dropMessage;
        // چون صداکننده‌های dying() خروجی را چاپ نمی‌کنند، پیام دراپ/کوئست همین‌جا چاپ می‌شود
        if (!result.isEmpty()) {
            CurrentGameData.postMessage(result);
        }
        return result;
    }

    /**
     * طبق داک: هر زامبی که کشته می‌شود با شانس ۱۰٪ یکی از این‌ها را درپ می‌کند:
     * ۱ الماس یا ۵۰ سکه یا ۱ گلدان (به صورت تصادفی). آیتم مستقیم به دارایی یوزر اضافه می‌شود.
     * پیام درپ برگردانده می‌شود (رشته خالی یعنی چیزی درپ نشده).
     */
    private String rollItemDrop() {
        java.util.Random random = new java.util.Random();
        if (random.nextInt(100) >= 10) return ""; // فقط ۱۰٪ مواقع

        models.Player player = models.GeneralApp.getCurrentPlayer();
        if (player == null) return "";

        switch (random.nextInt(3)) {
            case 0 -> {
                player.addCoins(50);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(50,"coin", player.getCoins(), "coin");
            }
            case 1 -> {
                player.addDiamonds(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1,"diamond", player.getDiamonds(), "diamond");
            }
            default -> {
                player.addPots(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1,"pot", player.getPots(), "pot");
            }
        }
    }

    private void updateHit() {
        if (zombieState == ZombieState.HIT) {
            currentHitTick++;

            if (currentHitTick >= hitDurationTicks) {
                if (previousState != null) {
                    zombieState = previousState;
                } else {
                    zombieState = ZombieState.MOVING;
                }
                currentHitTick = 0;
            }
        }
    }

    // ==========================================
    // متد اصلی آپدیت
    // ==========================================

    // Score game: the tick this zombie entered the field (for the quick-kill scoring pattern)
    private int spawnTick = -1;
    public int getSpawnTick() { return spawnTick; }

    public String update() {
        StringBuilder output= new StringBuilder();
        if (zombieState != null && zombieState == ZombieState.DEAD) {
            return "";
        }
        if (spawnTick < 0 && CurrentGameData.getCurrentGameData() != null) {
            spawnTick = CurrentGameData.getCurrentGameData().getElapsedTick();
        }
        if (this.hp <= 0) {
            return buildDeathOutput(output);
        }

        if (movementStrategy != null) {
            movementStrategy.updateStrategies(this, CurrentGameData.getCurrentGameData());
            movementStrategy.applyMovement(this);
        }
        updateHit();

        // HIT is now only a visual state; it no longer freezes the zombie (stunlock fix)

        // frozen zombies are completely stopped: no abilities, no biting (doc)
        boolean frozenSolid = isFrozenSolid();

        if (!frozenSolid) {
            for (int i = abilities.size() - 1; i >= 0; i--) {
                abilities.get(i).update();
            }
        }

        updateEffects();

        releaseFinishedTarget();
        attackTarget(frozenSolid);
        moveWhenNoTarget();
        return output.toString();
    }

    /** death message + drops + score (MioPoint) once hp reaches 0 */
    private String buildDeathOutput(StringBuilder output) {
        String dropMessage = dying();
        services.MioPointService.onZombieKilled(this);
        output.append(GameMechanismMessages.ZOMBIE_DEAD.getFormatted(type.getZombieName(), getColumn(), getRow()));
        if (dropMessage != null && !dropMessage.isEmpty()) {
            output.append(dropMessage);
        }
        return output.toString();
    }

    /** drop the current target once it is dead or cat-cursed */
    private void releaseFinishedTarget() {
        if (target != null && (target.getHp() <= 0
                || (target instanceof models.gameModels.entities.plants.Plant
                    && ((models.gameModels.entities.plants.Plant) target).isCatCursed()))) {
            // the zombie finished eating/killing a plant (used by the Allstar slow-down)
            if (target instanceof models.gameModels.entities.plants.Plant && target.getHp() <= 0) {
                hasEatenPlant = true;
            }
            target = null;
            zombieState = ZombieState.MOVING;
        }
    }

    /** bite the current target (enraged newspaper zombie eats ~3x faster - doc) */
    private void attackTarget(boolean frozenSolid) {
        if (target != null && attackStrategy != null && !frozenSolid) {
            if (type == ZombieType.NEWS_PAPER && (armors == null || armors.isEmpty())) {
                attackStrategy.attack(target);
                attackStrategy.attack(target);
            }
            attackStrategy.attack(target);
        }
    }

    /** keep walking (or flying) when there is no target */
    private void moveWhenNoTarget() {
        if (target == null) {
            // Fisherman: stays fixed once it reaches the rightmost playable column (doc)
            if (type == ZombieType.FISHERMAN && position != null && speed != null
                    && position.x <= (models.Game.PLAYABLE_COLS - 1) * 100f) {
                speed.x = 0;
            }
            zombieState = isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING;
            changePosition(speed);
        }
    }

    // ==========================================
    // گترها و سترها
    // ==========================================

    public boolean isUnderWater() { return isUnderWater; }
    public void setUnderWater(boolean underWater) { this.isUnderWater = underWater; }

    /** Is this zombie currently flying (Dodo over an obstacle / launched Prospector)? */
    public boolean isFlyingNow() {
        return movementStrategy != null
                && movementStrategy.getFlyingMovement() != null
                && !movementStrategy.getFlyingMovement().isOnGround();
    }

    /** Snorkel: true while it moves under a water tile; only lobbed shots can hit it (doc). */
    public boolean isSubmerged() {
        if (!hasTag(ZombieTagType.CAN_GO_UNDER_WATER)) return false;
        if (target != null || zombieState == ZombieState.ATTACKING) return false;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;
        Tile tile = gameData.findTile(getRow(), getColumn());
        return tile != null && tile.getType() == TileType.WATER;
    }

    /** True while the ZombieFrozen effect is active: a frozen zombie does nothing at all. */
    public boolean isFrozenSolid() {
        for (models.gameModels.effects.Effect effect : getEffects()) {
            if (effect instanceof models.gameModels.effects.ZombieFrozen) return true;
        }
        return false;
    }

    public boolean isHasEatenPlant() { return hasEatenPlant; }
    public void setHasEatenPlant(boolean hasEatenPlant) { this.hasEatenPlant = hasEatenPlant; }

    public Vec2 getSpeed() { return speed; }
    public void setSpeed(Vec2 speed) { this.speed = speed; }

    public ZombieState getZombieState() { return zombieState; }
    public void setZombieState(ZombieState zombieState) { this.zombieState = zombieState; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }

    public ZombieType getType() { return type; }

    public LandType getLand() { return land; }

    public boolean isCanSpawnPlantFood() { return CanSpawnPlantFood; }

    @Override
    public int getHp() { return hp; }

    public void setMovementStrategy(NormalMovement movementStrategy) { this.movementStrategy = movementStrategy; }

    public void destroyPushingObj() {}
    public void removeArmor() {} // این‌ها را در آینده می‌توانید با منطق جدید هماهنگ کنید
    public void addArmor() {}

    public int getCost() { return cost; }
    public int getEatDps() { return eatDps; }
    public int getWavePointCost() { return wavePointCost; }
    public List<ZombieAbility> getAbilities() { return abilities; }

    public CombatLivings getTarget() { return target; }

    public void prepareForAttacking(CombatLivings target) {
        this.target = target;
        zombieState = ZombieState.ATTACKING;
    }

    public boolean hasTag(ZombieTagType tag) {
        if (tags == null) return false;
        return tags.contains(tag);
    }

    public boolean isHypnotized() { return isHypnotized; }
    public void setHypnotized(boolean hypnotized) {
        effects.add(new Hypnotized());
        this.isHypnotized = hypnotized;
    }

    // ==========================================
    // جابجایی بین لاین‌ها (Garlic / Sweet Potato)
    // ==========================================

    public void moveToRow(int newRow) {
        if (newRow < 0 || newRow > 4 || newRow == this.row) return;
        if (zombieState != null && zombieState == ZombieState.DEAD) return;

        Tile oldTile = getTile();
        if (oldTile != null) {
            oldTile.removeZombie(this);
        }

        if (getPosition() != null) {
            getPosition().y += (newRow - this.row) * 100;
        }
        this.row = newRow;

        Tile newTile = getTile();
        if (newTile != null && !newTile.getZombies().contains(this)) {
            newTile.addZombie(this);
        }

        this.target = null;
        this.zombieState = ZombieState.MOVING;
    }

    public void shiftLane() {
        int delta = new java.util.Random().nextBoolean() ? 1 : -1;
        if (this.row + delta < 0 || this.row + delta > 4) {
            delta = -delta;
        }
        moveToRow(this.row + delta);
    }

    public Tile getTile(){
        return CurrentGameData.getCurrentGameData().findTile(getRow(), getColumn());
    }


    /**
     * تبدیل وضعیت فعلی زامبی به یک شیء سبک DTO جهت ذخیره در فایل JSON.
     * @return داده‌های تفکیک‌شده زامبی
     */
    public ZombieDTO toDTO() {
        ZombieDTO dto = new ZombieDTO();

        dto.zombieType = this.type;
        dto.hp = this.hp;
        dto.zombieState = this.zombieState;
        dto.row = this.row;

        // ذخیره موقعیت دقیق پیکسلی زامبی
        if (this.position != null) {
            dto.x = this.position.x;
            dto.y = this.position.y;
        }

        dto.isUnderWater = this.isUnderWater;
        dto.hasEatenPlant = this.hasEatenPlant;
        dto.isHypnotized = this.isHypnotized;

        // شبیه‌سازی و کپی عمیق زره‌ها و جان آن‌ها
        dto.armors = (this.armors != null) ? new ArrayList<>(this.armors) : new ArrayList<>();
        dto.armorsHp = (this.armorsHp != null) ? new ArrayList<>(this.armorsHp) : new ArrayList<>();

        return dto;
    }

    /**
     * اعمال اطلاعات فایل سیو و بازگردانی وضعیت زامبی روی آبجکت خام.
     * @param dto اطلاعات لود شده زامبی از فایل JSON
     */
    public void restoreFromDTO(ZombieDTO dto) {
        this.hp = dto.hp;
        this.zombieState = dto.zombieState;
        this.isUnderWater = dto.isUnderWater;
        this.hasEatenPlant = dto.hasEatenPlant;
        this.row = dto.row;

        // استفاده از متد داخلی خودت برای فعال‌سازی ویژگی هیپنوتیزم
        if (dto.isHypnotized) {
            this.setHypnotized(true);
        }

        // بازنویسی مستقیم موقعیت پیکسلی روی شیء پوزیشن اصلی زامبی
        if (this.position != null) {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }

        // بازیابی وضعیت دقیق زره‌ها و جان باقی‌مانده آن‌ها در لحظه سیو
        this.armors = (dto.armors != null) ? new ArrayList<>(dto.armors) : new ArrayList<>();
        this.armorsHp = (dto.armorsHp != null) ? new ArrayList<>(dto.armorsHp) : new ArrayList<>();
    }
}
