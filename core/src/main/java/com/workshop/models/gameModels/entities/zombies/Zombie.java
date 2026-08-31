package com.workshop.models.gameModels.entities.zombies;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.enums.messages.GameMechanismMessages;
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
    private LandType land;
    private boolean canSpawnPlantFood;
    private int cost;
    private int eatDps;
    private int wavePointCost;

    private CombatLivings target = null;

    // طبق اصلاحِ منطق: ضربه‌خوردن دیگر یک استیتِ جداگانه (ZombieState.HIT) نیست، چون دو استیت
    // نمی‌توانند هم‌زمان روی یک موجودیت باشند و این با USING_ABILITY/ATTACKING/... تداخل پیدا
    // می‌کرد (مثلاً وسطِ کارِ خاص ضربه می‌خورد و کارش قطع می‌شد). حالا zombieState همیشه همان کارِ
    // واقعی (حرکت/حمله/کارِ خاص/...) را نشان می‌دهد و با ضربه‌خوردن عوض نمی‌شود؛ این تایمر فقط
    // یک جلوه‌ی بصریِ مستقل (روشن‌شدنِ رنگ در انیمیتور) را کنترل می‌کند.
    private static final float HIT_FLASH_DURATION_SECONDS = 0.15f;
    private float hitFlashSecondsRemaining = 0f;

    // فیکسِ باگ: moveWhenNoTarget() هر فریمِ بدونِ targetِ نبرد، zombieState را به MOVING/FLYING
    // برمی‌گرداند؛ توانایی‌های خاص (دزدیدنِ خورشید، پرتابِ ایمپ/پرتابه و ...) هیچ راهی نداشتند که
    // حالتِ USING_ABILITY را حتی برای یک فریم زنده نگه دارند تا انیماتور کلیپِ کارِ خاص را پخش
    // کند. این تایمر همان «رزروِ» حالت است: توانایی‌ها هر وقت کارِ خاصشان را انجام می‌دهند
    // triggerAbilityAnimation را صدا می‌زنند (به‌جای ست‌کردنِ مستقیمِ zombieState).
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

    private void finishAllstarKickIfNeeded() {
        if (pendingAllstarKickTarget == null) return;
        if (abilityAnimationSecondsRemaining > 0f) return;
        CombatLivings kickTarget = pendingAllstarKickTarget;
        pendingAllstarKickTarget = null;
        hasEatenPlant = true;
        if (kickTarget instanceof Plant plant && plant.getHp() > 0) {
            plant.die();
        } else if (kickTarget instanceof Zombie hypnotized && !hypnotized.isDeadOrDying()) {
            hypnotized.takeDamage(Math.max(1, hypnotized.getHp()));
        }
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
    private static final float PROSPECTOR_DYNAMITE_SECONDS = 10f;
    public static final float EXPLORER_BURN_RANGE = 100f;

    // --- Fake z-axis physics (thrown imps), same convention as Projectile ---
    public static final float Z_GROUND = 100f;
    // همان GRAVITY / speedZ اولیه‌ی پرتابه‌های lobber و اختاپوس تا قوس پرواز شبیه آن‌ها باشد
    private static final float THROW_GRAVITY = 6.0f;
    private static final float THROW_INITIAL_SPEED_Z = -40f;
    private float z = Z_GROUND;
    private float speedZ = 0f;
    private boolean airborne = false;
    private float throwTargetX = -1f;

    // --- death visuals ---
    private boolean killedByExplosion = false;
    private float deathAnimSecondsLeft = 0f;
    //to do: مدت ماندگاری بدن برای پخش انیمیشن مرگ — به درخواست کاربر از ۱ به ۲ ثانیه افزایش یافت
    private static final float DEATH_ANIM_SECONDS = 1.6f;
    private static final float POWDER_ANIM_SECONDS = 1.5f;

    // zombies closer than this (pixels) to the house are "near the finish line"
    private static final float NEAR_FINISH_LINE_X = 150f;

    // glowing zombie (doc: 5% chance on spawn; drops a plant food on death)
    // دیگر final نیست: در مسابقه‌ی دونفره باید از سمتِ میزبان سینک شود تا هر دو کلاینت
    // یک چیز ببینند (و در دوئل کلاً غیرفعال می‌شود چون دراپِ غذا فقط سمتِ میزبان دیده می‌شد)
    private boolean glowing = Math.random() < 0.05;

    public boolean isGlowing() { return glowing; }
    public void setGlowing(boolean glowing) { this.glowing = glowing; }

    // شناسه‌ی یکتای شبکه برای سینکِ مسابقه‌ی دونفره: جفت‌کردنِ پایدارِ زامبی‌ها بین اسنپ‌شات‌ها.
    // سمتِ آینه (کلاینتی که زمین را از اسنپ‌شات می‌بیند) با setNetId شناسه‌ی میزبان را کپی می‌کند.
    private static final java.util.concurrent.atomic.AtomicInteger NET_ID_COUNTER =
            new java.util.concurrent.atomic.AtomicInteger(1);
    private int netId = NET_ID_COUNTER.getAndIncrement();

    public int getNetId() { return netId; }
    public void setNetId(int netId) { this.netId = netId; }

    // طبقِ درخواستِ کاربر: زامبی‌هایی که فودافکت رها می‌کنند (glowing) باید از همان لحظه‌ی ورود
    // به بازی ظاهرِ متمایز (سبز) داشته باشند؛ ZombieAnimator.resolveTint این را چک می‌کند
    public boolean isGlowing() {
        return glowing;
    }

    // زامبی را بر اساس نوعش می‌سازد و توانایی‌هایش را تنظیم می‌کند
    public Zombie(ZombieType type, float xPosition, float yPosition) {
        super((int) Math.round(type.getFirstHp() * GeneralApp.difficultyIncreaseFactor()));
        this.type = type;
        this.row = (int)(yPosition / 100);

        this.cost = Math.max(1, (int) Math.round(type.getWaveCost() * GeneralApp.difficultyDecreaseFactor()));
        this.wavePointCost = this.cost;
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
        syncArmors();

        this.zombieState = ZombieState.MOVING;
        this.movementStrategy= new NormalMovement();

        this.position = new Vector2(xPosition, yPosition);
        this.speed = new Vector2((float) (-type.getSpeedPerTick() * GeneralApp.difficultyIncreaseFactor()), 0);
        this.isHypnotized = false;
        this.torchLit = hasTag(ZombieTagType.HAD_BURNER);
        this.dynamiteLit = type == ZombieType.PROSPECTOR;
    }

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

    public ArrayList<Integer> getArmorsHp() {
        syncArmors();
        return armorsHp;
    }

    public boolean hasMetallicArmor() {
        syncArmors();
        for (ArmorType armorType : armors) {
            if (armorType != null && armorType.isMetallic()) return true;
        }
        return false;
    }

    // خلع یک شیء فلزی بیرونی (آخرین زره فلزی) همراه با HP متناظرش — بدون CME و بدون به هم ریختن armorsHp
    public boolean stealOneMetallicArmor() {
        syncArmors();
        for (int index = armors.size() - 1; index >= 0; index--) {
            ArmorType armorType = armors.get(index);
            if (armorType != null && armorType.isMetallic()) {
                armors.remove(index);
                if (index < armorsHp.size()) armorsHp.remove(index);
                syncArmors();
                return true;
            }
        }
        return false;
    }

    public int stealAllMetallicArmors() {
        int stolen = 0;
        while (stealOneMetallicArmor()) stolen++;
        return stolen;
    }

    // آسیب واردشده به زامبی را با درنظرگرفتن زره اعمال می‌کند.
    // دبهٔ Barrel Roller فقط با تیر مستقیم shooter آسیب می‌بیند؛ بقیهٔ ضربه‌ها از دبه رد می‌شوند.
    public void takeDamage(int damage) {
        applyDamage(damage, false);
    }

    public void takeDamageHittingBarrel(int damage) {
        applyDamage(damage, true);
    }

    private void applyDamage(int damage, boolean hitBarrel) {
        if (isDeadOrDying()) return;

        syncArmors();
        int remainingDamage = damage;

        for (int index = armors.size() - 1; index >= 0; index--) {
            if (remainingDamage <= 0) break;
            ArmorType armorType = armors.get(index);
            if (!hitBarrel && armorType == ArmorType.BARREL) continue;

            int currentArmorHp = armorsHp.get(index);
            if (currentArmorHp > remainingDamage) {
                armorsHp.set(index, currentArmorHp - remainingDamage);
                remainingDamage = 0;
            } else {
                remainingDamage -= currentArmorHp;
                armors.remove(index);
                armorsHp.remove(index);
                // شوالیه: کلاهخود و شانه‌بند با یک ضربه با هم غیب نشوند
                if (type == ZombieType.KNIGHT) {
                    remainingDamage = 0;
                }
            }
        }

        if (remainingDamage > 0) {
            this.hp -= remainingDamage;
        }

        triggerHitFlash();
    }

    public void takeDamageDirectly(int damage) {
        if (isDeadOrDying()) return;

        this.hp -= damage;
        triggerHitFlash();
    }

    // Damage dealt by an explosion: if this kills the zombie, it turns to powder
    // (POWDERED state) instead of playing the normal death animation.
    public void takeExplosionDamage(int damage) {
        if (isDeadOrDying()) return;
        takeDamage(damage);
        this.killedByExplosion = (this.hp <= 0);
    }

    @Override
    public void decreaseHP(int decreasing) {
        takeDamageDirectly(decreasing);
    }

    // فقط تایمرِ جلوه‌ی روشن‌شدنِ رنگ را ریست می‌کند؛ zombieState دست‌نخورده می‌ماند تا هر کاری
    // (حرکت/حمله/کارِ خاص/...) که در حال انجام بود بدونِ وقفه ادامه پیدا کند
    private void triggerHitFlash() {
        this.hitFlashSecondsRemaining = HIT_FLASH_DURATION_SECONDS;
    }

    /**
     * سینکِ شبکه: سمتِ آینه‌ایِ مسابقه‌ی دونفره فلشِ ضربه را مستقیماً از روی اسنپ‌شاتِ میزبان
     * روشن/خاموش می‌کند (چون آنجا update() و در نتیجه takeDamage هرگز اجرا نمی‌شود).
     */
    public void setHitFlashActive(boolean active) {
        this.hitFlashSecondsRemaining = active ? HIT_FLASH_DURATION_SECONDS : 0f;
    }

    // مرگ زامبی را پردازش می‌کند: جایزه، پیام مرگ و حذف از بازی
    // The body stays on the board for a short death/powder animation; the entity
    // is actually unregistered when deathAnimSecondsLeft runs out in update().
    public String dying() {
        if (isDeadOrDying()) return "";
        this.hp = 0;
        this.zombieState = killedByExplosion ? ZombieState.POWDERED : ZombieState.DEAD;
        this.deathAnimSecondsLeft = killedByExplosion ? POWDER_ANIM_SECONDS : DEATH_ANIM_SECONDS;

        if (CurrentGameData.getCurrentGameData() != null) {
            CurrentGameData.getCurrentGameData().increaseKilledZombies();
        }

        for (ZombieAbility ability : abilities) {
            if (ability instanceof com.workshop.models.gameModels.entities.zombies.zombieAbilities.StealSun stealSunAbility) {
                stealSunAbility.returnSuns();
            }
        }

        dropBarrelAsObstacleIfNeeded();

        com.workshop.models.gameModels.CurrentGameData.postMessage(type + " died!");
        if (killedByExplosion) {
            com.workshop.models.gameModels.CurrentGameData.postMessage(type + " was powdered by the explosion!");
        }

        if (glowing && CurrentGameData.getCurrentGameData() != null) {
            CurrentGameData gameData = CurrentGameData.getCurrentGameData();
            // the plant food falls on the ground at the zombie's tile and the
            // player picks it up manually (like suns) instead of getting it instantly
            Tile foodTile = gameData.findTile(getRow(), getColumn());
            if (foodTile != null) {
                new com.workshop.models.gameModels.entities.PlantFoodDrop(foodTile);
                CurrentGameData.postMessage(type + " dropped a plant food! pick it up from the ground.");
                // طبقِ درخواستِ کاربر: پیامِ سفیدِ «Collect plantfood!» پایینِ صفحه (جدا از پیامِ
                // قرمزِ بالا) هر بار که این زامبی غذای گیاه روی زمین می‌اندازد نشان داده شود
                CurrentGameData.postCollectPlantFoodMessage();
            } else {
                gameData.increasePlantFood();
            }
        }

        String questMessages = com.workshop.services.QuestService.onZombieKilled(this);
        String dropMessage = rollItemDrop();
        String result = questMessages + dropMessage;
        if (!result.isEmpty()) {
            CurrentGameData.postMessage(result);
        }
        return result;
    }

    // شانس افتادن آیتم از زامبی مرده را محاسبه می‌کند
    private String rollItemDrop() {
        java.util.Random random = new java.util.Random();
        if (random.nextInt(100) >= 10) return "";

        com.workshop.models.Player player = com.workshop.models.GeneralApp.getCurrentPlayer();
        if (player == null) return "";

        switch (random.nextInt(3)) {
            case 0 -> {
                player.addCoins(50);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(50,"coin", player.getCoins(), "coin");
            }
            case 1 -> {
                player.addDiamonds(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1, "diamond", player.getDiamonds(),
                        "diamond");
            }
            default -> {
                player.addPots(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1,"pot", player.getPots(), "pot");
            }
        }
    }

    // فقط تایمرِ ف��شِ رنگی را جلو می‌برد؛ دیگر هیچ استیتی را عوض نمی‌کند
    private void updateHitFlash(float delta) {
        if (hitFlashSecondsRemaining > 0f) {
            hitFlashSecondsRemaining = Math.max(0f, hitFlashSecondsRemaining - delta);
        }
    }

    private float spawnTime = -1;
    private float spawnX = -1f;
    public float getSpawnTime() { return spawnTime; }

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

    // هر فریم حرکت، حمله و توانایی‌های زامبی را بر اساس delta به‌روز می‌کند
    public void update(float delta) {
        if (zombieState == ZombieState.DEAD || zombieState == ZombieState.POWDERED) {
            // let the death/powder animation play out, then remove the body
            deathAnimSecondsLeft -= delta;
            if (deathAnimSecondsLeft <= 0f) {
                die(); // unregisters the entity from the game
            }
            return;
        }
        if (airborne) {
            updateThrownPhysics(delta);
            return;
        }
        if (spawnTime < 0 && CurrentGameData.getCurrentGameData() != null) {
            spawnTime = CurrentGameData.getCurrentGameData().getElapsedTime();
            if (position != null) spawnX = position.x;
        }
        updateProspectorDynamite();
        if (attackFx != com.workshop.models.gameModels.enums.ZombieAttackFx.NONE) {
            attackFxSeconds += delta;
        }
        if (this.hp <= 0) {
            handleDeath();
            return;
        }

        if (tornadoDelaySeconds > 0f) {
            // هنوز داخلِ گردباد معلق است: نه حرکت می‌کند، نه حمله می‌کند؛ فقط تایمر جلو می‌رود.
            // بدنه‌ی زامبی هم طبق GameView.renderRowZombies در همین حالت متوقف نشان داده می‌شود و
            // انیمیشنِ گردبادِ جداگانه (ZombieAnimator.drawTornadoEffect) رویش پخش می‌شود.
            tornadoDelaySeconds -= delta;
            return;
        }

        if (movementStrategy != null) {
            movementStrategy.updateStrategies(this, CurrentGameData.getCurrentGameData());
            movementStrategy.applyMovement(this, delta);
        }
        updateHitFlash(delta);

        boolean frozenSolid = isFrozenSolid();

        if (!frozenSolid) {
            for (int index = abilities.size() - 1; index >= 0; index--) {
                abilities.get(index).update(delta);
            }
        }

        if (abilityAnimationSecondsRemaining > 0f) {
            abilityAnimationSecondsRemaining = Math.max(0f, abilityAnimationSecondsRemaining - delta);
            zombieState = ZombieState.USING_ABILITY;
        }
        finishAllstarKickIfNeeded();

        updateEffects(delta);

        releaseFinishedTarget();
        // وسط کار خاص (مثلاً پرتاب ایمپ) حمله قطع شود تا smash و throw با هم قاطی نشوند
        if (abilityAnimationSecondsRemaining <= 0f) {
            attackTarget(frozenSolid, delta);
        }
        moveWhenNoTarget(delta);
    }

    private void handleDeath() {
        dying();
        com.workshop.services.MioPointService.onZombieKilled(this);
    }

    public boolean shouldPassThroughPlant(Plant plant) {
        return type == ZombieType.DODO && FlyingMovement.isDodoObstacle(plant);
    }

    private void releaseFinishedTarget() {
        if (target instanceof Plant plant && shouldPassThroughPlant(plant)) {
            target = null;
            zombieState = isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING;
            return;
        }
        if (target != null && (target.getHp() <= 0
                || (target instanceof com.workshop.models.gameModels.entities.plants.Plant
                    && ((Plant) target).isCatCursed()))) {
            if (target instanceof com.workshop.models.gameModels.entities.plants.Plant && target.getHp() <= 0) {
                hasEatenPlant = true;
            }
            target = null;
            zombieState = ZombieState.MOVING;
        }
    }

    private void attackTarget(boolean frozenSolid, float delta) {
        if (target instanceof Plant plant && shouldPassThroughPlant(plant)) {
            target = null;
            return;
        }
        if (target != null && attackStrategy != null && !frozenSolid) {
            if (type == ZombieType.NEWS_PAPER && (armors == null || armors.isEmpty())) {
                attackStrategy.attack(target, delta);
                attackStrategy.attack(target, delta);
            }
            attackStrategy.attack(target, delta);
        }
    }

    private void moveWhenNoTarget(float delta) {
        if (target == null) {
            if (type == ZombieType.FISHERMAN && position != null && speed != null) {
                float stopX = (Game.PLAYABLE_COLS - 1) * 100f + 50f;
                if (position.x <= stopX) {
                    position.x = stopX;
                    speed.x = 0;
                }
            }
            // فیکسِ باگ: تا وقتی تایمرِ USING_ABILITY تمام نشده این‌جا حالت را برنگردان — وگرنه
            // همان فریمی که یک توانایی حالت را به USING_ABILITY تغییر می‌داد، همین‌جا (چون target
            // معمولاً null است) بلافاصله دوباره MOVING می‌شد و انیماتور هرگز کلیپِ کارِ خاص را نمی‌دید
            if (abilityAnimationSecondsRemaining <= 0f) {
                zombieState = isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING;
            } else if (!(type == ZombieType.JUGGLER && isJugglerSpinning())) {
                // فیکسِ باگ: زامبی وقتی در حالِ انجامِ یک توانایی خاص (USING_ABILITY) است باید
                // کاملاً بی‌حرکت بماند، نه اینکه همچنان طبقِ speed جلو برود
                // ژانگولر حین spin باید سریع‌تر جلو برود، نه اینکه وایسد
                return;
            }
            // `speed` keeps its old per-tick meaning; scale by delta * TICKS_PER_SECOND
            // so continuous movement matches the previous per-tick pace.
            float ticksElapsed = delta * Game.TICKS_PER_SECOND;
            float dx = speed.x * ticksElapsed;
            changePosition(new Vector2(dx, speed.y * ticksElapsed));
            if (type == ZombieType.FISHERMAN && position != null) {
                float stopX = (Game.PLAYABLE_COLS - 1) * 100f + 50f;
                if (position.x <= stopX) {
                    position.x = stopX;
                    if (speed != null) speed.x = 0;
                    dx = 0f;
                }
            }
            pushIceChain(dx);
        }
    }

    public boolean isUnderWater() { return isUnderWater; }
    public void setUnderWater(boolean underWater) { this.isUnderWater = underWater; }

    public boolean isFlyingNow() {
        if (airborne) return true;
        return movementStrategy != null
                && movementStrategy.getFlyingMovement() != null
                && !movementStrategy.getFlyingMovement().isOnGround();
    }

    public boolean isDeadOrDying() {
        return zombieState == ZombieState.DEAD || zombieState == ZombieState.POWDERED;
    }

    // The view tints zombies near the house (e.g. reddish) so the player notices the danger.
    public boolean isNearFinishLine() {
        if (comingFromBehind) return false;
        return !isDeadOrDying() && position != null && position.x <= NEAR_FINISH_LINE_X;
    }

    public boolean isIgnoredByForwardProjectiles() {
        return isComingFromBehind();
    }

    public boolean isAirborne() { return airborne; }
    public float getZ() { return z; }
    public boolean isKilledByExplosion() { return killedByExplosion; }

    public float getHeightAboveGround() {
        return airborne ? Math.max(0f, Z_GROUND - z) : 0f;
    }

    public AttackStrategy getAttackStrategy() {
        return attackStrategy;
    }

    public String getAttackAnimClipName() {
        return attackStrategy != null ? attackStrategy.getCurrentAnimClipName() : null;
    }

    public String getAbilityAnimClipName() {
        if (abilities == null) return null;
        for (ZombieAbility ability : abilities) {
            String clipName = ability.getCurrentAnimClipName();
            if (clipName != null) return clipName;
        }
        return null;
    }

    // این زامبی را با یک قوس فرضی روی محور z به سمت targetX پرتاب می‌کند (پرتاب ایمپ)
    public void launchTowards(float targetX) {
        launchTowards(targetX, null);
    }

    public void launchTowards(float targetX, Vector2 throwOffset) {
        if (position == null) return;
        airborne = true;
        zombieState = ZombieState.FLYING;
        this.throwTargetX = targetX;
        this.z = Z_GROUND - 20f;
        this.speedZ = THROW_INITIAL_SPEED_Z;
        if (throwOffset != null && throwOffset.y != 0f) {
            this.z -= throwOffset.y;
        }
        if (speed == null) speed = new Vector2();
        speed.x = 0f;
        speed.y = 0f;
        aimThrownHorizontalSpeed();
    }

    private float remainingThrowFlightTicks() {
        float a = 0.5f * THROW_GRAVITY;
        float b = speedZ;
        float c = z - Z_GROUND;
        float discriminant = b * b - 4f * a * c;
        if (discriminant < 0f || a <= 0f) return -1f;
        return (-b + (float) Math.sqrt(discriminant)) / (2f * a);
    }

    private void aimThrownHorizontalSpeed() {
        if (position == null || throwTargetX < 0f) return;
        if (speed == null) speed = new Vector2();
        float remainingTicks = remainingThrowFlightTicks();
        if (remainingTicks <= 0.01f) {
            if (Z_GROUND - z <= 8f) {
                position.x = throwTargetX;
                speed.x = 0f;
            }
            return;
        }
        speed.x = (throwTargetX - position.x) / remainingTicks;
        speed.y = 0f;
    }

    private void updateThrownPhysics(float delta) {
        float ticksElapsed = delta * Game.TICKS_PER_SECOND;
        if (position != null) {
            position.y = row * 100f + 50f;
        }
        aimThrownHorizontalSpeed();
        changePosition(new Vector2(speed != null ? speed.x * ticksElapsed : 0f, 0f));
        speedZ += THROW_GRAVITY * ticksElapsed;
        z += speedZ * ticksElapsed;
        if (z >= Z_GROUND) {
            z = Z_GROUND;
            speedZ = 0f;
            airborne = false;
            if (position != null && throwTargetX >= 0f) {
                position.x = throwTargetX;
                position.y = row * 100f + 50f;
            }
            throwTargetX = -1f;
            speed = new Vector2((float) (-type.getSpeedPerTick() * GeneralApp.difficultyIncreaseFactor()), 0);
            zombieState = ZombieState.MOVING;
            CurrentGameData.postMessage(type + " landed!");
        }
    }

    public boolean isSubmerged() {
        if (!hasTag(ZombieTagType.CAN_GO_UNDER_WATER)) return false;
        if (target != null || zombieState == ZombieState.ATTACKING) return false;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;
        Tile tile = gameData.findTile(getRow(), getColumn());
        return tile != null && tile.getType() == TileType.WATER;
    }

    public boolean isFrozenSolid() {
        for (Effect effect : getEffects()) {
            if (effect instanceof ZombieFrozen) return true;
        }
        return false;
    }

    public boolean isHasEatenPlant() { return hasEatenPlant; }
    public void setHasEatenPlant(boolean hasEatenPlant) { this.hasEatenPlant = hasEatenPlant; }

    public static final float ARCADE_MACHINE_FRONT_OFFSET = 170f;
    private static final float ICE_CONNECT_GAP = 120f;
    private static final float ICE_FRONT_INSET = 50f;
    private static final float PLANT_HIT_RADIUS = 50f;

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

    public float getCollisionX() {
        if (position == null) return 0f;
        if (isPushingArcadeMachine()) {
            return isHypnotized()
                    ? position.x + ARCADE_MACHINE_FRONT_OFFSET
                    : position.x - ARCADE_MACHINE_FRONT_OFFSET;
        }
        return position.x;
    }

    public float getPushFrontX() {
        if (position == null) return 0f;
        if (isPushingArcadeMachine()) {
            return isHypnotized()
                    ? position.x + ARCADE_MACHINE_FRONT_OFFSET
                    : position.x - ARCADE_MACHINE_FRONT_OFFSET;
        }
        List<Zombie> iceChain = getPushedIceChain();
        if (!iceChain.isEmpty()) {
            Zombie leftmost = iceChain.get(iceChain.size() - 1);
            if (leftmost.getPosition() != null) {
                return leftmost.getPosition().x - ICE_FRONT_INSET;
            }
        }
        return position.x;
    }

    public List<Zombie> getPushedIceChain() {
        List<Zombie> chain = new ArrayList<>();
        if (type != ZombieType.TROGLOBITE || position == null) return chain;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || gameData.getZombies() == null) return chain;

        List<Zombie> inFront = new ArrayList<>();
        for (Zombie other : gameData.getZombies()) {
            if (other == null || other == this || other.isDeadOrDying()) continue;
            if (other.getRow() != getRow()) continue;
            if (!other.isFrozenSolid()) continue;
            if (other.getPosition() == null) continue;
            if (other.getPosition().x >= position.x) continue;
            inFront.add(other);
        }
        inFront.sort((a, b) -> Float.compare(b.getPosition().x, a.getPosition().x));
        float cursor = position.x;
        for (Zombie ice : inFront) {
            if (cursor - ice.getPosition().x <= ICE_CONNECT_GAP) {
                chain.add(ice);
                cursor = ice.getPosition().x;
            } else {
                break;
            }
        }
        return chain;
    }

    private void pushIceChain(float dx) {
        if (dx == 0f) return;
        for (Zombie ice : getPushedIceChain()) {
            if (ice.getPosition() == null) continue;
            ice.getPosition().x += dx;
            ice.getPosition().y = position.y;
            ice.setRow(getRow());
        }
    }

    public boolean pushFrontReached(Plant plant) {
        if (plant == null || plant.getPosition() == null || position == null) return false;
        if (plant.getRow() != getRow()) return false;
        float frontX = getPushFrontX();
        return frontX <= plant.getPosition().x + PLANT_HIT_RADIUS
                && position.x >= plant.getPosition().x;
    }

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
    // حرکتِ زامبی را کاملاً متوقف می‌کند تا انیمیشنِ گردباد رویش پخش شود؛ بعد از اتمامِ آن،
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

    public ZombieType getType() { return type; }

    public LandType getLand() { return land; }

    public boolean isCanSpawnPlantFood() { return canSpawnPlantFood; }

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

    public void setMovementStrategy(NormalMovement movementStrategy) { this.movementStrategy = movementStrategy; }

    public void destroyPushingObj() {}
    public void removeArmor() {}
    public void addArmor() {}

    public int getCost() { return cost; }
    public int getEatDps() { return eatDps; }
    public int getWavePointCost() { return wavePointCost; }
    public List<ZombieAbility> getAbilities() { return abilities; }

    public CombatLivings getTarget() { return target; }

    // فیکسِ باگ: اگر بازیکن گیاهی را که همین الان توسطِ این زامبی خورده می‌شود با بیل بکند،
    // زامبی نباید به «خوردن» ادامه دهد. GameMechanismServices.removePlant این متد را برایِ همه‌ی
    // زامبی‌ها صدا می‌زند؛ اگر هدفِ فعلیِ همین زامبی دقیقاً همان گیاهِ کنده‌شده باشد، هدف پاک شده
    // و زامبی به حرکتِ عادی برمی‌گردد (نه اینکه بی‌هدف در حالتِ حمله بماند)
    public void forceStopAttackingIfTargeting(CombatLivings removedTarget) {
        if (removedTarget != null && target == removedTarget) {
            target = null;
            zombieState = isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING;
        }
    }

    public void prepareForAttacking(CombatLivings target) {
        this.target = target;
        zombieState = ZombieState.ATTACKING;
    }

    public boolean hasTag(ZombieTagType tag) {
        if (tags == null) return false;
        return tags.contains(tag);
    }

    public boolean didDropBarrelAsObstacle() {
        return barrelDroppedAsObstacle;
    }

    public boolean hasAttachedBarrel() {
        return type == ZombieType.BARREL_ROLLER
                && !barrelDroppedAsObstacle
                && getArmors().contains(ArmorType.BARREL);
    }

    public boolean hasThrownImp() {
        return hasThrownImp;
    }

    public void markImpThrown() {
        this.hasThrownImp = true;
    }

    private void dropBarrelAsObstacleIfNeeded() {
        if (type != ZombieType.BARREL_ROLLER || barrelDroppedAsObstacle) return;
        syncArmors();
        int barrelIndex = armors.indexOf(ArmorType.BARREL);
        if (barrelIndex < 0) return;

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;
        Tile[][] gamePlay = gameData.getGamePlay();
        int barrelRow = getRow();
        int barrelCol = getColumn();
        if (gamePlay == null || barrelRow < 0 || barrelRow >= gamePlay.length
                || barrelCol < 0 || barrelCol >= gamePlay[barrelRow].length
                || gamePlay[barrelRow][barrelCol] == null) {
            return;
        }

        int remainingBarrelHp = barrelIndex < armorsHp.size() ? armorsHp.get(barrelIndex) : ArmorType.BARREL.getHp();
        if (!gamePlay[barrelRow][barrelCol].hasBarrel()) {
            com.workshop.models.gameModels.entities.Barrel leftover =
                    new com.workshop.models.gameModels.entities.Barrel();
            leftover.setHp(Math.max(1, remainingBarrelHp));
            gamePlay[barrelRow][barrelCol].setBarrel(leftover);
            CurrentGameData.postMessage(String.format("The barrel remains at (%d, %d)", barrelCol, barrelRow));
        }

        armors.remove(barrelIndex);
        if (barrelIndex < armorsHp.size()) armorsHp.remove(barrelIndex);
        syncArmors();
        barrelDroppedAsObstacle = true;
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

    public boolean isComingFromBehind() { return comingFromBehind; }

    public void extinguishDynamite() {
        if (type != ZombieType.PROSPECTOR || comingFromBehind) return;
        dynamiteLit = false;
    }

    private void updateProspectorDynamite() {
        if (type != ZombieType.PROSPECTOR || comingFromBehind || !dynamiteLit) return;
        if (spawnTime < 0 || CurrentGameData.getCurrentGameData() == null) return;
        if (CurrentGameData.getCurrentGameData().getElapsedTime() - spawnTime < PROSPECTOR_DYNAMITE_SECONDS) return;
        explodeProspector();
    }

    private void explodeProspector() {
        dynamiteLit = false;
        comingFromBehind = true;
        if (position != null) position.x = 50f;
        float base = (float) (Math.abs(type.getSpeedPerTick()) * GeneralApp.difficultyIncreaseFactor());
        if (speed != null) speed.x = base;
        CurrentGameData.postMessage(type + " dynamite exploded and landed at the house!");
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
        // idempotent شد: قبلاً با هر بار صدا زدن (حتی با false) یک افکتِ Hypnotizedِ اضافه
        // پشت‌سرهم اضافه می‌شد؛ برای سینکِ شبکه که هر اسنپ‌شات وضعیت را دوباره اعمال می‌کند
        // باید تکرارپذیر باشد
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
        if (newRow < 0 || newRow > 4 || newRow == this.row) return;
        if (isDeadOrDying()) return;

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

    // وضعیت زامبی را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public ZombieDTO toDTO() {
        ZombieDTO dto = new ZombieDTO();

        dto.zombieType = this.type;
        dto.hp = this.hp;
        dto.zombieState = this.zombieState;
        dto.row = this.row;

        if (this.position != null) {
            dto.x = this.position.x;
            dto.y = this.position.y;
        }

        dto.isUnderWater = this.isUnderWater;
        dto.hasEatenPlant = this.hasEatenPlant;
        dto.isHypnotized = this.isHypnotized;

        dto.armors = (this.armors != null) ? new ArrayList<>(this.armors) : new ArrayList<>();
        dto.armorsHp = (this.armorsHp != null) ? new ArrayList<>(this.armorsHp) : new ArrayList<>();

        return dto;
    }

    public void restoreFromDTO(ZombieDTO dto) {
        this.hp = dto.hp;
        this.zombieState = dto.zombieState;
        this.isUnderWater = dto.isUnderWater;
        this.hasEatenPlant = dto.hasEatenPlant;
        this.row = dto.row;

        if (dto.isHypnotized) {
            this.setHypnotized(true);
        }

        if (this.position != null) {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }

        this.armors = (dto.armors != null) ? new ArrayList<>(dto.armors) : new ArrayList<>();
        this.armorsHp = (dto.armorsHp != null) ? new ArrayList<>(dto.armorsHp) : new ArrayList<>();
    }
}
