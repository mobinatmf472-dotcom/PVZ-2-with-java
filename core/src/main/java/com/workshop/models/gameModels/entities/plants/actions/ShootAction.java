package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import com.badlogic.gdx.math.Vector2;

public class ShootAction implements PlantAction {
    //بعضیاش موندن

    // برای هر گیاهی که اکشن شلیکش از بلوک default در executeAction رد می‌شود (یعنی گیاهانی که فقط
    // یک پروجکتایل در هر شلیک می‌فرستند — هر گیاه شوتِ غیر SPLIT_PEA/THREE_PEA/STAR/DIAGONAL_PEA/
    // LIGHTNING/MAGIC، مثلاً Peashooter, Repeater, Snow Pea, Cactus, Melon-pult و...)، می‌توان اینجا
    // بر حسب PlantType همان گیاه یک آفست دهن مختص تعریف کرد؛ گیاهانی که چند پروجکتایل هم‌زمان
    // می‌فرستند همچنان مقدار هر پروجکتایل را جداگانه در executeAction ست می‌کنند (تغییر نکرده).
    // هر PlantType که اینجا مقدار خاصی نداشته باشد، همچنان از PlantProjectile.DEFAULT_MOUTH_OFFSET
    // استفاده می‌کند. فعلاً همه‌ی مقادیر (0,0) هستند؛ بعداً برحسب نیاز مقداردهی می‌شوند.
    private static final Map<PlantType, Vector2> DEFAULT_CASE_MOUTH_OFFSETS = new HashMap<>();
    static {
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEASHOOTER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.REPEATER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.THREEPEATER, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SNOW_PEA, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.ROTOBAGA, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEA_POD, new Vector2(22.0f, -26.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SPLIT_PEA, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CITRON, new Vector2(0f, 0f));// خودش 0 و 0 عه
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CAULIPOWER, new Vector2(-22.0f, 115.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.ELECTRIC_BLUEBERRY, new Vector2(20.0f, 35.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.BOWLING_BULB, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CACTUS, new Vector2(44.0f, 42.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.FIRE_PEASHOOTER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.STARFRUIT, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.GOO_PEASHOOTER, new Vector2(76.0f, 23.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MEGA_GATLING_PEA, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SEA_SHROOM, new Vector2(39.0f, 14.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PUFF_SHROOM, new Vector2(26.0f, -6.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.FUME_SHROOM, new Vector2(73.0f, 37.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CABBAGE_PULT, new Vector2(75.0f, 107.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.KERNEL_PULT, new Vector2(53.0f, 143.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MELON_PULT, new Vector2(54.0f, 93.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.WINTER_MELON, new Vector2(54.0f, 93.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEPPER_PULT, new Vector2(69.0f, 92.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MAGNET_SHROOM, new Vector2(0f, 0f));//چرا این شکلیه
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CAT_TAIL, new Vector2(0f, 0f));// انیمیشن گیاهش نیست
    }

    // فود افکت‌های گیاهی (GatlingShootFoodEffect, ArtilleryFoodEffect, MagnetFoodEffect) هم برای پیدا کردن
    // نقطهِ شلیک (محل خروج پروجکتایل) از همین جدول استفاده می‌کنند تا دقیقاً همان عددهایی باشد
    // که در حالت عادی (شات معمولی) استفاده می‌شود؛ مقدار مپ (Map) را داخل کلاس نگه می‌دارد
    public static Vector2 getMouthOffsetForPlant(PlantType plantType) {
        return DEFAULT_CASE_MOUTH_OFFSETS.getOrDefault(plantType, PlantProjectile.DEFAULT_MOUTH_OFFSET);
    }

    // طبقِ درخواستِ کاربر: نقطهِ پرتاب (آفستِ دهن) برای شلیکِ SplitPea به جلو و به عقب جداگانه
    // قابل‌تنظیم است (به‌جای استفادهِ مشترک از PlantProjectile.DEFAULT_MOUTH_OFFSET برای هر دو
    // جهت)؛ فعلاً هر دو صفرند — خودتان بعداً با آزمون‌وخطا مقداردهی کنید
    private static final Vector2 SPLIT_PEA_FRONT_MOUTH_OFFSET = new Vector2(65.0f, 13.0f);
    private static final Vector2 SPLIT_PEA_BACK_MOUTH_OFFSET = new Vector2(-60.0f, 23.0f);

    private float coolDownSeconds;
    private float animationDurationSeconds;
    private PlantProjectileType plantProjectileType;
    private int damage;

    private int burstCount;
    private float burstDelaySeconds;
    private float burstSecondsTimer = 0;
    private int shotsFired = 0;

    // طبقِ درخواستِ کاربر: زمانِ کلِ سپری‌شده در وضعیتِ ACTIONING (بر خلافِ burstSecondsTimer،
    // این مقدار بینِ شلیک‌های یک برست ریست نمی‌شود)؛ برای این نگه داشته می‌شود که وقتی
    // withProjectileLaunchDelay زودتر از animationDurationSeconds پرتابه را شلیک می‌کند،
    // گیاه بلافاصله بعدِ شلیک به IDLE برنگردد و انیمیشنِ شلیک تا انتهای مسیرِ خودش
    // (animationDurationSeconds) ادامه پیدا کند؛ فقط بعد از آن IDLE می‌شود
    private float actioningElapsedSeconds = 0;

    // طبقِ درخواستِ کاربر: مشخص می‌کند در همین چرخهِ شلیکِ SplitPea، آیا جلو و/یا عقبِ گیاه
    // هدف وجود دارد؛ این دو فقط یک‌بار در لحظهِ شروعِ ACTIONING م��اسبه و ثابت نگه داشته می‌شوند
    // (نه هر فریم) تا هم تصمیمِ تعدادِ شلیک‌ها و هم انتخابِ کلیپِ انیمیشنِ متناظر (در PlantAnimator)
    // در طولِ کلِ این اکشن یکسان و باثبات بماند
    private boolean splitPeaFrontActive = false;
    private boolean splitPeaBackActive = false;

    // طبقِ درخواستِ کاربر: Kernel-pult دو کلیپِ شلیک دارد (attack = ذرت، attack2 = کره).
    // انتخابِ نوع پرتابه باید دقیقاً در لحظهِ ورود به ACTIONING قفل شود — نه لحظهِ spawn —
    // چون انیمیشن از همان فریم اول اکشن پخش می‌شود و پرتابه با withProjectileLaunchDelay دیرتر می‌آید.
    private boolean pendingShootAlt = false;

    // طبقِ درخواستِ کاربر: چند ثانیه بعد از شروعِ اکشن، پرتابهِ شلیکِ اول واقعاً باید پرتاب شود؛
    // مقدارِ ‌۱- یعنی هنوز سفارشی نشده و طبقِ رفتارِ قبلی همان animationDurationSeconds
    // (یعنی دقیقاً انتهای انی میشن) استفاده می‌شود. برای تنظیمِ دستی هر گیاه، در PlantActionType
    // بعد از new ShootAction(...) متدِ withProjectileLaunchDelay(ticks) را صدا بزنید
    private float projectileLaunchDelaySeconds = -1f;

    private PlantProjectileType altProjectileType = null;
    private int altDamage = 0;
    private int altProbability = 0;

    // Tebgh md: Bowling Bulb (PlantProjectileType.BULB=Cyan) do laye-ye digar-e piaz dare --
    // Blue va Orange -- ke har kodam dore-ye zamani-e khodesh ro dare (masalan har 5 sanie /
    // har 10 sanie) va damage-e mostaghel; setup az PlantActionType ba
    // withBowlingBulbTiers(...) anjam mishavad. Agar bulbTier2Type null bemune, in giah
    // hamishe faghat noe-e asli (this.plantProjectileType) ro partab mikone (raftar-e ghabli)
    private PlantProjectileType bulbTier2Type = null;
    private int bulbTier2Damage = 0;
    private float bulbTier2IntervalSeconds = 0f;
    private float bulbTier2Timer = 0f;

    private PlantProjectileType bulbTier3Type = null;
    private int bulbTier3Damage = 0;
    private float bulbTier3IntervalSeconds = 0f;
    private float bulbTier3Timer = 0f;

    // Dar lahze-ye shoru-e har ACTIONING (mesle pendingShootAlt-e Kernel-pult) yek-bar
    // mohasebe mishavad ke in dor kodam noe partab beshe; null yani noe-e asli (Cyan)
    private PlantProjectileType pendingBulbOverrideType = null;
    private int pendingBulbOverrideDamage = 0;

    private float currentSeconds = 0;

    private int pierceCount = 0;
    private int splashDamage = 0;
    private int rangeInTiles = -1;
    private float chillDurationSeconds = 5.0f;
    private boolean prioritizeStrongestTarget = false;
    private int warmthRadius = 1;
    private float warmthSeconds = 0;
    private float lifespanBonusSeconds = 0;
    private boolean plantLinkedStateInitialized = false;

    private Zombie lockedFxTarget = null;

    // coolDownSeconds/animationDurationSeconds/burstDelaySeconds از PlantActionType همانند بقیهٔ
    // اکشن‌ها (MeleeAction, InstantExplodeAction, TrapExplodeAction, WallNutAction,
    // ProduceSunAction) در واقع بر واحد قدیمی تیک (legacy ticks, هر ۱۰ تیک = ۱ ثانیه) می‌رسند،
    // نه ثانیهٌ واقعی؛ قبلاً این تبدیل (تقسیم بر ۱۰) اینجا انجام نمی‌شد و مقادیر مستقیماً به‌عنوان
    // ثانیه ذخیره می‌شدند؛ به همین دلیل Peashooter به‌جای ۱.۵ ثانیه کول‌داون و ۰.۵ ثانیه
    // انیمیشن، واقعاً ۱۵ و ۵ ثانیه (۱۰ برابر بیشتر) می‌شد، یعنی هر چرخهٔ شلیک
    // (انیمیشن + کول‌داون) حدود ۲۰ ثانیه طول می‌کشد و بین دو شلیک، گیاه برای مدت زیادی
    // در دید کاربر با انیمیشن idle می‌ماند (همان باگی که کاربر گزارش داد).
    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage,
                       int burstCount, float burstDelaySeconds,
                       PlantProjectileType altProjectileType, int altDamage, int altProbability) {
        this.coolDownSeconds = coolDownSeconds / 10f;
        this.animationDurationSeconds = animationDurationSeconds / 10f;
        this.plantProjectileType = plantProjectileType;
        this.damage = damage;
        this.burstCount = burstCount;
        this.burstDelaySeconds = burstDelaySeconds / 10f;
        this.altProjectileType = altProjectileType;
        this.altDamage = altDamage;
        this.altProbability = altProbability;

        if (plantProjectileType == PlantProjectileType.SPIKE) {
            this.pierceCount = 2;
        }
        if (plantProjectileType == PlantProjectileType.SPORE) {
            this.rangeInTiles = 3;
        }
        if (plantProjectileType == PlantProjectileType.FUME) {
            this.rangeInTiles = 4;
        }
        if (plantProjectileType == PlantProjectileType.MAGIC) {
            this.rangeInTiles = 2;
        }
        if (plantProjectileType == PlantProjectileType.MELON
                || plantProjectileType == PlantProjectileType.WINTER_MELON) {
            this.splashDamage = 40;
        }
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage, int burstCount, float burstDelaySeconds) {
        this(coolDownSeconds, animationDurationSeconds, plantProjectileType, damage, burstCount, burstDelaySeconds, null, 0,
                0);
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType primaryType,
            int primaryDamage, PlantProjectileType altType, int altDamage, int altProbability) {
        this(coolDownSeconds, animationDurationSeconds, primaryType, primaryDamage, 1, 0, altType, altDamage,
                altProbability);
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage) {
        this(coolDownSeconds, animationDurationSeconds, plantProjectileType, damage, 1, 0, null, 0, 0);
    }

    @Override
    public void applyBuff(String buffType) {
        switch (buffType) {
            case "BLUE_FLAME":
                this.damage *= 3;
                if (this.altProjectileType != null) {
                    this.altDamage *= 3;
                }
                break;
            case "FAST_SHOOTING":
                this.coolDownSeconds = Math.max(0.1f, this.coolDownSeconds / 2);
                break;
            case "PIERCE_UP":
                this.pierceCount += 2;
                break;
            case "BUTTER_PROBABILITY_UP":
                this.altProbability += 5;
                break;
        }
    }

    // طبقِ درخواستِ کاربر: تعیین می‌کند چند تیکِ قدیمی (۱۰ تیک = ۱ ثانیه) بعد از شروعِ اکشن،
    // پرتابهِ شلیکِ اول باید واقعاً پرتاب شود؛ اگر صدا زده نشود، رفتار دقیقاً مثلِ قبل می‌ماند
    // (پرتابه در انتهای animationDurationSeconds/انیمیشن پرتاب می‌شود). فراخوانیِ این متد بعد از
    // ساختِ new ShootAction(...) در PlantActionType انجام می‌شود
    public ShootAction withProjectileLaunchDelay(float launchDelaySeconds) {
        this.projectileLaunchDelaySeconds = launchDelaySeconds;
        return this;
    }

    // Tebgh md: Bowling Bulb -- laye-ye 2 (Blue) va laye-ye 3 (Orange) ro tanzim mikone.
    // Faraghani: har chand sanie yek-bar (interval seconds) in laye ba'ad az laye-ye asli
    // (Cyan, hamun plantProjectileType/damage-e constructor) jaygozin mishe. Bayad ba'ad az
    // new ShootAction(coolDown, animDuration, PlantProjectileType.BULB, cyanDamage) sede
    // zade beshe (dar PlantActionType.BOWLING_BULB)
    public ShootAction withBowlingBulbTiers(PlantProjectileType tier2Type, int tier2Damage,
            float tier2IntervalSeconds, PlantProjectileType tier3Type, int tier3Damage,
            float tier3IntervalSeconds) {
        this.bulbTier2Type = tier2Type;
        this.bulbTier2Damage = tier2Damage;
        this.bulbTier2IntervalSeconds = tier2IntervalSeconds;
        this.bulbTier3Type = tier3Type;
        this.bulbTier3Damage = tier3Damage;
        this.bulbTier3IntervalSeconds = tier3IntervalSeconds;
        return this;
    }

    // PlantAnimator az in baraye entekhab-e clip-e sahih-e partab (Cyan/Blue/Orange) estefade
    // mikone -- daghighan hamun olgoo-ye isShootingAltProjectile()-e Kernel-pult
    public PlantProjectileType getPendingBulbOverrideType() {
        return pendingBulbOverrideType;
    }

    private float getFirstShotDelaySeconds() {
        return projectileLaunchDelaySeconds >= 0f ? projectileLaunchDelaySeconds : animationDurationSeconds;
    }

    // PlantAnimator از این دو برای تشخیصِ اینکه در حینِ شلیکِ SplitPea باید کدام کلیپ (جلو/عقب/هردو)
    // نمایش داده شود استفاده می‌کند
    public boolean isSplitPeaFrontActive() {
        return splitPeaFrontActive;
    }

    public boolean isSplitPeaBackActive() {
        return splitPeaBackActive;
    }

    // PlantAnimator از این برای انتخاب کلیپ شلیک Kernel-pult (ذرت / کره) استفاده می‌کند
    public boolean isShootingAltProjectile() {
        return pendingShootAlt;
    }

    @Override
    // هر فریم آماده‌بودن شلیک گیاه را بررسی می‌کند و در صورت وجود هدف شلیک می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return;

        initPlantLinkedState(plant);

        if (plantProjectileType == PlantProjectileType.PEPPER) {
            warmthSeconds += delta;
            if (warmthSeconds >= 2.0f) {
                warmthSeconds = 0;
                applyWarmth(plant);
            }
        }

        // Tebgh md: taymerhaye laye-ye Blue/Orange-e Bowling Bulb, mesle warmthSeconds-e
        // PEPPER, sarf-e nazar az state-e giah (idle ya actioning) har farame bala miran ta
        // dore-ye zamani-shun (masalan har 5/10 sanie) daghigh va vaghei bemune
        if (bulbTier2Type != null) {
            bulbTier2Timer += delta;
        }
        if (bulbTier3Type != null) {
            bulbTier3Timer += delta;
        }

        switch (plant.getState()) {
            case ACTIONING:
                burstSecondsTimer += delta;
                actioningElapsedSeconds += delta;

                // شلیک اول باید به اندازه‌ی animationDurationSeconds صبر کند تا انیمیشن
                // shoot/attack واقعاً روی صفحه پخش شود (قبلاً این مقدار اصلاً استفاده نمی‌شد
                // و burstSecondsTimer از همان ابتدا برابر burstDelaySeconds ست می‌شد، پس شلیک
                // در همان فریمِ ورود به ACTIONING انجام و بلافاصله به IDLE برمی‌گشت و عملاً
                // انیمیشن حمله دیده نمی‌شد)
                float requiredDelaySeconds = (shotsFired == 0) ? getFirstShotDelaySeconds() : burstDelaySeconds;
                if (shotsFired < burstCount && burstSecondsTimer >= requiredDelaySeconds) {
                    executeAction(plant);
                    shotsFired++;
                    burstSecondsTimer = 0;
                }

                // فیکسِ باگ: وقتی withProjectileLaunchDelay زودتر از animationDurationSeconds
                // مقداردهی شده باشد (مثلاً Cabbage Pult)، قبلاً همین که آخرین پرتابه شلیک می‌شد
                // (shotsFired >= burstCount) بلافاصله وضعیت IDLE می‌شد و بقیه‌ی مسیرِ انیمیشنِ
                // شلیک هرگز پخش نمی‌شد (قطع می‌شد). حالا صرفِ شلیکِ همه‌ی پرتابه‌های این چرخه کافی
                // نیست؛ باید حداقل به اندازه‌ی animationDurationSeconds هم در ACTIONING مانده باشیم
                // (یا اگر برستِ چندتایی از این هم بیشتر طول می‌کشد، به اندازه‌ی زمانِ شلیکِ آخرین
                // پرتابه‌ی همان برست) تا انیمیشن کامل مسیرش را طی کند و بعد IDLE شود
                float lastShotSeconds = getFirstShotDelaySeconds()
                        + Math.max(0, burstCount - 1) * burstDelaySeconds;
                float minimumActioningSeconds = Math.max(animationDurationSeconds, lastShotSeconds);
                if (shotsFired >= burstCount && actioningElapsedSeconds >= minimumActioningSeconds) {
                    shotsFired = 0;
                    actioningElapsedSeconds = 0;
                    clearLockedFxTarget();
                    plant.setState(PlantState.IDLE);
                }
                break;

            default:
                // باگ قبلی: وقتی هدفی دیده نمی‌شد، currentSeconds صفر می‌شد. پس با ورود
                // زامبی به ستون، شمارنده‌ی کول‌داون از صفر شروع می‌شد و گیاه باید کامل
                // coolDownSeconds (مثلاً ۱۵ ثانیه برای Peashooter) صبر می‌کرد تا اولین
                // شلیک انجام شود؛ در همین فاصله زامبی به گیاه نزدیک‌تر می‌شد و به نظر
                // می‌رسید شلیک فقط وقتی زامبی نزدیک شود شروع می‌شود.
                // مثل MeleeAction، حالا currentSeconds حتی وقتی هدفی دیده نمی‌شود هم تا
                // سقف coolDownSeconds بالا می‌رود ("شارژ" آماده‌به‌شلیک)؛ در نتیجه به محض
                // ورود زامبی به ستون، گیاه تقریباً فوری (نه بعد از یک کول‌داون کامل) شلیک می‌کند
                if (canSeeTarget(plant)) {
                    currentSeconds += delta;
                    if (currentSeconds >= coolDownSeconds) {
                        currentSeconds = 0;
                        burstSecondsTimer = 0;
                        actioningElapsedSeconds = 0;
                        plant.setState(PlantState.ACTIONING);
                        lockBoardHomingFxTarget(plant);
                        // طبقِ درخواستِ کاربر: جهتِ شلیکِ SplitPea (جلو/عقب/هردو) دقیقاً همین‌جا،
                        // در لحظهِ شروعِ اکشن، یک‌بار مشخص و تا پایانِ همین اکشن ثابت می‌ماند
                        if (plantProjectileType == PlantProjectileType.SPLIT_PEA) {
                            Tile centerTile = plant.getTile();
                            TiledService tiledService = TiledService.getInstance();
                            splitPeaFrontActive = hasShootTargetInTiles(tiledService.getTilesAheadInRow(centerTile), false);
                            splitPeaBackActive = hasShootTargetInTiles(tiledService.getTilesBehindInRow(centerTile), true);
                        }
                        // Kernel-pult (و هر گیاه دیگری با پرتابهِ جایگزین): نوع پرتابه همین‌جا یک‌بار
                        // رول می‌شود تا انیمیشن و پرتابهِ واقعی در کل این اکشن یکی باشند
                        pendingShootAlt = false;
                        if (this.altProjectileType != null && this.altProbability > 0) {
                            pendingShootAlt = new Random().nextInt(100) < this.altProbability;
                        }

                        // Tebgh md: Bowling Bulb -- entekhab-e in ke in dor Cyan/Blue/Orange partab
                        // beshe daghighan hamin-ja (shoru-e ACTIONING) yek-bar ghofl mishe. Orange
                        // (bishtarin dore, ghavitarin) avaliat dare; agar amade nabashe, Blue barresi
                        // mishe; agar hich kodum amade nabashan, hamun noe-e asli (Cyan) partab mishe
                        pendingBulbOverrideType = null;
                        if (bulbTier3Type != null && bulbTier3Timer >= bulbTier3IntervalSeconds) {
                            pendingBulbOverrideType = bulbTier3Type;
                            pendingBulbOverrideDamage = bulbTier3Damage;
                            bulbTier3Timer = 0f;
                            bulbTier2Timer = 0f;
                        } else if (bulbTier2Type != null && bulbTier2Timer >= bulbTier2IntervalSeconds) {
                            pendingBulbOverrideType = bulbTier2Type;
                            pendingBulbOverrideDamage = bulbTier2Damage;
                            bulbTier2Timer = 0f;
                        }
                    }
                } else if (currentSeconds < coolDownSeconds) {
                    currentSeconds += delta;
                }
                break;
        }
    }

    @Override
    // بر اساس نوع گیاه، نوع شلیک مناسب را اجرا می‌کند
    public void executeAction(Plant plant) {
        Tile startTile = plant.getTile();
        float baseSpeed = 50f;

        switch (plantProjectileType) {
            case SPLIT_PEA:
                executeSplitPea(startTile, baseSpeed);
                break;

            case THREE_PEA:
                // Threepeater se piaz-e KAAMELAN yeksan (har se PlantProjectileType.THREE_PEA)
                // ra hamzaman be samt-e se radif mikhabad; tanha tafavot-e in se shot, zaviye/
                // mahal-e spawn ast, na noe-e piaz (bar khalaf-e Bowling Bulb ke vaghean se noe-e
                // motafavet -- Cyan/Blue/Orange -- dare; nagah konid be ShootAction case BULB)
                // FIX: shakhe-ye BALAI (offset-e ba bishtarin y, (60,21)) bayad ROO BE BALA
                // shelik kone (speed.y manfi -> row kam mishe -> tasvir bala mire) ta pichak be
                // vasat-e tile-e balaei beresad; shakhe-ye PAEENI (mokhtasat-e (0,0)) bayad ROO
                // BE PAEEN shelik kone (speed.y mosbat -> row ziad mishe) ta be vasat-e tile-e
                // paeeni beresad; shakhe-ye vasat (59,16) hamchenan mostaghim mire (speed.y=0)
                spawnProj(startTile, new Vector2(baseSpeed, -10f), new Vector2(60f,21f), PlantProjectileType.THREE_PEA);
                spawnProj(startTile, new Vector2(baseSpeed, 10f), new Vector2(0f,0f), PlantProjectileType.THREE_PEA);
                spawnProj(startTile, new Vector2(baseSpeed, 0f), new Vector2(59.0f, 16.0f), PlantProjectileType.THREE_PEA);
                break;

            case BULB:
                // Tebgh md: Bowling Bulb se noe-e motafavet-e piaz dare (Cyan=BULB, Blue=BULB_BLUE,
                // Orange=BULB_ORANGE) ke har bar faghat YEKI az anha partab mishavad; entekhab-e
                // in ke kodam noe in dor partab shavad, dar lahze-ye shoru-e ACTIONING (paayin,
                // dar update()) yek-bar mohasebe va dar pendingBulbOverrideType negah dashte
                // mishavad -- daghighan hamun olgooy-e pendingShootAlt-e Kernel-pult
                Vector2 bulbOffset = DEFAULT_CASE_MOUTH_OFFSETS.getOrDefault(plant.getPlantType(),
                        PlantProjectile.DEFAULT_MOUTH_OFFSET);
                if (pendingBulbOverrideType != null) {
                    spawnProj(startTile, null, bulbOffset, pendingBulbOverrideType, pendingBulbOverrideDamage);
                } else {
                    spawnProj(startTile, null, bulbOffset);
                }
                break;

            case STAR:
                spawnProj(startTile, new Vector2(0f, baseSpeed), new Vector2(-10.0f,40.0f));
                spawnProj(startTile, new Vector2(-baseSpeed, 0f), new Vector2(-40.0f,0f));
                spawnProj(startTile, new Vector2(-baseSpeed/2, -baseSpeed/2), new Vector2(-8.0f,-40.0f));
                spawnProj(startTile, new Vector2(baseSpeed/2, -baseSpeed/2), new Vector2(15.0f,-25.0f));
                spawnProj(startTile, new Vector2(baseSpeed, 0f), new Vector2(37.0f,20.0f));
                break;

            case DIAGONAL_PEA:
                spawnProj(startTile, new Vector2(baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
                spawnProj(startTile, new Vector2(baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
                spawnProj(startTile, new Vector2(-baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
                spawnProj(startTile, new Vector2(-baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
                break;

            case LIGHTNING:
                executeLightning();
                break;

            case MAGIC:
                executeMagic(startTile);
                break;

            default:
                // گیاهی که اکشنش از همین بلوک رد می‌شود (یعنی هر شات تک‌پروجکتایلی، مثلاً Peashooter,
                // Cactus, Melon-pult) آفست دهن خودش را بر اساس PlantType همان گیاه از
                // DEFAULT_CASE_MOUTH_OFFSETS می‌گیرد؛ اگر برای آن PlantType چیزی تنظیم نشده باشد، از
                // PlantProjectile.DEFAULT_MOUTH_OFFSET (مقدار مشترک کلی) استفاده می‌شود
                Vector2 defaultCaseOffset = DEFAULT_CASE_MOUTH_OFFSETS.getOrDefault(plant.getPlantType(),
                        PlantProjectile.DEFAULT_MOUTH_OFFSET);
                spawnProj(startTile, null, defaultCaseOffset);
                break;
        }
    }

    // طبقِ درخواستِ کاربر: جهتِ شلیک (splitPeaFrontActive/splitPeaBackActive) در لحظهِ شروعِ
    // اکشن (بالا، در update) یک‌بار مشخص شده و اینجا فقط همان تصمیم اجرا می‌شود:
    // - فقط جلو هدف دارد: یک شلیک به جلو (فقط در شاتِ اول این چرخه)
    // - فقط عقب هدف دارد: دو شلیک به عقب (مثلِ Repeater، فقط به عقب) — یکی در شاتِ اول، یکی در شاتِ دوم
    // - هر دو طرف هدف دارند: هر دو جهت (۱ جلو + ۲ عقب) شلیک می‌شود
    // نقطهِ پرتاب (mouth offset) هر جهت هم جداگانه و مستقل از دیگری قابل‌تنظیم است
    // (SPLIT_PEA_FRONT_MOUTH_OFFSET / SPLIT_PEA_BACK_MOUTH_OFFSET بالای همین فایل)
    private void executeSplitPea(Tile startTile, float baseSpeed) {
        if (splitPeaFrontActive && shotsFired == 0) {
            spawnProj(startTile, new Vector2(baseSpeed, 0f), SPLIT_PEA_FRONT_MOUTH_OFFSET);
        }
        if (splitPeaBackActive) {
            spawnProj(startTile, new Vector2(-baseSpeed, 0f), SPLIT_PEA_BACK_MOUTH_OFFSET);
        }
    }

    private void executeLightning() {
        Zombie target = lockedFxTarget;
        if (!isEligibleBoardHomingTarget(target)) {
            target = pickLightningTarget();
        }
        if (target == null) return;
        target.takeDamage(damage);
    }

    private void executeMagic(Tile startTile) {
        if (damage > 0) {
            Zombie hypnoTarget = lockedFxTarget;
            if (!isEligibleBoardHomingTarget(hypnoTarget)) {
                hypnoTarget = pickHypnoTarget();
            }
            if (hypnoTarget != null) {
                hypnoTarget.setHypnotized(true);
            }
            return;
        }
        Zombie armoredTarget = lockedFxTarget;
        if (armoredTarget == null || armoredTarget.isDeadOrDying() || !armoredTarget.hasMetallicArmor()) {
            armoredTarget = findMetalArmoredZombieNearTile(startTile);
        }
        if (armoredTarget != null && armoredTarget.stealOneMetallicArmor()) {
            com.workshop.models.gameModels.CurrentGameData.postMessage(
                    "Magnet-shroom stole metal from " + armoredTarget.getType() + "!");
        }
    }

    private void lockBoardHomingFxTarget(Plant plant) {
        clearLockedFxTarget();
        if (plantProjectileType == PlantProjectileType.LIGHTNING) {
            lockedFxTarget = pickLightningTarget();
            if (lockedFxTarget != null) lockedFxTarget.setAttackFx(ZombieAttackFx.THUNDER_CLOUD);
        } else if (plantProjectileType == PlantProjectileType.MAGIC && damage > 0) {
            lockedFxTarget = pickHypnoTarget();
            if (lockedFxTarget != null) lockedFxTarget.setAttackFx(ZombieAttackFx.CAULIPOWER_FRONT);
        } else if (plantProjectileType == PlantProjectileType.MAGIC) {
            lockedFxTarget = plant != null ? findMetalArmoredZombieNearTile(plant.getTile()) : null;
            if (lockedFxTarget != null) lockedFxTarget.setAttackFx(ZombieAttackFx.MAGNET_FRONT);
        }
    }

    private void clearLockedFxTarget() {
        if (lockedFxTarget != null) lockedFxTarget.clearAttackFx();
        lockedFxTarget = null;
    }

    private Zombie pickLightningTarget() {
        List<Zombie> allEnemies = getEligibleBoardHomingEnemies();
        if (allEnemies.isEmpty()) return null;
        if (prioritizeStrongestTarget) {
            Zombie target = allEnemies.get(0);
            for (Zombie zombie : allEnemies) {
                if (zombie.getHp() > target.getHp()) target = zombie;
            }
            return target;
        }
        return allEnemies.get(new Random().nextInt(allEnemies.size()));
    }

    private Zombie pickHypnoTarget() {
        Zombie hypnoTarget = null;
        for (Zombie zombie : getEligibleBoardHomingEnemies()) {
            if (hypnoTarget == null || zombie.getHp() > hypnoTarget.getHp()) hypnoTarget = zombie;
        }
        return hypnoTarget;
    }

    // گلوله‌ی جدید می‌سازد و به سمت هدف پرتاب می‌کند
    // mouthOffset را فراخواننده مشخص می‌کند (معمولاً PlantProjectile.DEFAULT_MOUTH_OFFSET)؛ این مقدار
    // روی خود گیاه یا در این متد ذخیره نمی‌شود؛ فقط همین‌جا، دقیقاً لحظهٌ ساختن
    // پروچکتایل، به‌کار می‌رود؛ به همین دلیل هر فراخوانی می‌تواند مقدار مختصصی به خودش بدهد
    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset) {
        spawnProj(startTile, customSpeed, mouthOffset, null);
    }

    // In overload baraye halathaie ke faghat noe-e projectile avaz mishe (damage hamun
    // this.damage mimune) estefade mishavad -- masalan STAR/DIAGONAL_PEA nist chun anha az
    // overload-e 3-vorodi estefade mikonan; agar overrideType null bashad, daghighan mesle
    // ghabl raftar mikonad (this.plantProjectileType / altProjectileType)
    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset, PlantProjectileType overrideType) {
        spawnProj(startTile, customSpeed, mouthOffset, overrideType, this.damage);
    }

    // Tebgh md: Bowling Bulb -- in overload ejaze mide ham noe-e projectile ham damage-esh
    // hamzaman avaz beshe (Cyan/Blue/Orange se damage-e mostaghel daran: 40/120/180)
    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset, PlantProjectileType overrideType,
            int overrideDamage) {
        PlantProjectileType typeToShoot = overrideType != null ? overrideType : this.plantProjectileType;
        int damageToDeal = overrideType != null ? overrideDamage : this.damage;

        if (overrideType == null && this.altProjectileType != null && pendingShootAlt) {
            typeToShoot = this.altProjectileType;
            damageToDeal = this.altDamage;
        }

        Vector2 offsetToUse = mouthOffset != null ? mouthOffset : PlantProjectile.DEFAULT_MOUTH_OFFSET;

        PlantProjectile newProjectile = new PlantProjectile(startTile, typeToShoot, damageToDeal, customSpeed, offsetToUse);

        if (pierceCount > 0) newProjectile.setPierceRemaining(pierceCount);
        if (splashDamage > 0) newProjectile.setSplashDamage(splashDamage);
        if (rangeInTiles > 0) newProjectile.setMaxTravelTiles(rangeInTiles);
        if (typeToShoot == PlantProjectileType.SNOW_PEA || typeToShoot == PlantProjectileType.WINTER_MELON) {
            newProjectile.setEffectDurationSeconds(chillDurationSeconds);
        }

        // فیکسِ باگ: پرتابه‌های منجنیقی (کلم‌پرت و بقیه‌ی pult ها) قبلاً هیچ هدفی قفل نمی‌شدند و
        // فقط با سرعتِ ثابت مستقیم می‌رفتند جلو — گاهی از کنارِ هدف رد می‌شدند بدونِ اینکه ه��چ‌وقت
        // درست «فرود» بیایند و ضربه بزنند. حالا دقیقاً مثلِ ZombieProjectile، نزدیک‌ترین
        // زامبی/قبرِ روبه‌رو در همان ردیف پیدا می‌شود و پرتابه دقیقاً روی مرکزِ همان تایل قفل و
        // فرود می‌آید.
        if (typeToShoot.isLobbed()) {
            Float lockedTargetX = findLobbedTargetX(startTile);
            if (lockedTargetX != null) {
                newProjectile.setTargetX(lockedTargetX);
            }
        }
    }

    // نزدیک‌ترین هدفِ قابل‌فرودآمدنِ یک شلیکِ منجنیقی را در همان ردیف، جلوی گیاه پیدا می‌کند.
    // فیکسِ باگ (اصلاحِ درخواستِ قبلی طبقِ گفته‌ی کاربر): زامبی همیشه در اولویتِ کامل است — حتی
    // اگر یک قبر جلوتر (نزدیک‌تر) از آن زامبی باشد، باز هم باید سمتِ زامبی پرتاب کند (این دقیقاً
    // مزیتِ lobber هاست). فقط وقتی هیچ زامبیِ زنده‌ای در کلِ ردیف نباشد، قبر (اگر باشد) هدف
    // می‌شود.
    private Float findLobbedTargetX(Tile startTile) {
        List<Tile> aheadTiles = TiledService.getInstance().getTilesAheadInRow(startTile);

        for (Tile tile : aheadTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()
                        && !zombie.isIgnoredByForwardProjectiles()) {
                    if (zombie.getPosition() != null) return zombie.getPosition().x;
                    return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
                }
            }
            for (Plant plantOnTile : tile.getPlants()) {
                if (plantOnTile != null && plantOnTile.isOctopused()) {
                    if (plantOnTile.getPosition() != null) return plantOnTile.getPosition().x;
                    return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
                }
            }
        }
        for (Tile tile : aheadTiles) {
            if (tile.hasGrave() || tile.hasBarrel()) {
                return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
            }
        }
        return null;
    }

    // بررسی می‌کند گیاه، هدف را در ��سیر شلیکش می‌بیند یا نه
    private boolean canSeeTarget(Plant plant) {
        Tile centerTile = plant.getTile();
        TiledService service = TiledService.getInstance();
        List<Tile> combinedSight = new ArrayList<>();

        switch (plantProjectileType) {
            case LIGHTNING:
                return hasEligibleBoardHomingTarget();

            case HOMING_SPIKE:
                return hasShootTargetInTiles(service.getAllTiles(), false);

            case MAGIC:
                if (damage > 0) return hasEligibleBoardHomingTarget();
                return findMetalArmoredZombieNearTile(centerTile) != null;

            case SPLIT_PEA:
                return hasShootTargetInTiles(service.getTilesAheadInRow(centerTile), false) ||
                        hasShootTargetInTiles(service.getTilesBehindInRow(centerTile), true);

            case THREE_PEA:
                combinedSight.addAll(service.getThreeRowsTiles(centerTile));
                return hasShootTargetInTiles(combinedSight, false);

            case STAR:
                combinedSight.addAll(service.getStarPatternTiles(centerTile));
                return hasShootTargetInTiles(combinedSight, false);

            case DIAGONAL_PEA:
                combinedSight.addAll(service.getDiagonalTiles(centerTile));
                return hasShootTargetInTiles(combinedSight, false);

            default:
                List<Tile> aheadTiles = service.getTilesAheadInRow(centerTile);
                if (rangeInTiles > 0 && aheadTiles.size() > rangeInTiles) {
                    aheadTiles = aheadTiles.subList(0, rangeInTiles);
                }
                return hasShootTargetInTiles(aheadTiles, false);
        }
    }

    private boolean hasEnemyInTiles(List<Tile> tiles, boolean includeComingFromBehind) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
                if (!includeComingFromBehind && zombie.isIgnoredByForwardProjectiles()) continue;
                return true;
            }
        }
        return false;
    }

    private boolean hasGraveInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile != null && tile.hasGrave()) return true;
        }
        return false;
    }

    private boolean hasBarrelInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile != null && tile.hasBarrel()) return true;
        }
        return false;
    }

    private boolean hasOctopusedPlantInTiles(List<Tile> tiles) {
        if (tiles == null) return false;
        for (Tile tile : tiles) {
            if (tile == null) continue;
            for (Plant plantOnTile : tile.getPlants()) {
                if (plantOnTile != null && plantOnTile.isOctopused()) return true;
            }
        }
        return false;
    }

    // زامبی، گیاه اختاپوسی، قبر یا بشکه در همان محدوده‌ی دید، همه هدفِ شلیک‌اند
    private boolean hasShootTargetInTiles(List<Tile> tiles) {
        return hasShootTargetInTiles(tiles, false);
    }

    private boolean hasShootTargetInTiles(List<Tile> tiles, boolean includeComingFromBehind) {
        return hasEnemyInTiles(tiles, includeComingFromBehind) || hasOctopusedPlantInTiles(tiles)
                || hasGraveInTiles(tiles) || hasBarrelInTiles(tiles);
    }

    private static final float BOARD_HOMING_MIN_ADVANCE_COLUMNS = 1.5f;

    private List<Zombie> getAllEnemiesOnBoard() {
        List<Zombie> enemies = new ArrayList<>();
        List<Tile> allTiles = TiledService.getInstance().getAllTiles();
        for (Tile tile : allTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }

    // Caulipower / Electric Blueberry: تا زامبی حداقل ۱.۵ ستون جلو نیاید هدف نمی‌شود
    private boolean isEligibleBoardHomingTarget(Zombie zombie) {
        if (zombie == null || zombie.isHypnotized() || zombie.isDeadOrDying()) return false;
        return zombie.hasAdvancedAtLeast(BOARD_HOMING_MIN_ADVANCE_COLUMNS);
    }

    private List<Zombie> getEligibleBoardHomingEnemies() {
        List<Zombie> enemies = new ArrayList<>();
        for (Zombie zombie : getAllEnemiesOnBoard()) {
            if (isEligibleBoardHomingTarget(zombie)) enemies.add(zombie);
        }
        return enemies;
    }

    private boolean hasEligibleBoardHomingTarget() {
        return !getEligibleBoardHomingEnemies().isEmpty();
    }
    private Zombie findMetalArmoredZombieNearTile(Tile centerTile) {
        if (centerTile == null) return null;
        Zombie closest = null;
        int closestDist = Integer.MAX_VALUE;
        int radius = Math.max(1, rangeInTiles);
        for (Tile tile : TiledService.getInstance().getTilesInRadius(centerTile, radius)) {
            if (tile == null) continue;
            int dist = Math.max(Math.abs(tile.getRow() - centerTile.getRow()),
                    Math.abs(tile.getColumn() - centerTile.getColumn()));
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isHypnotized() || zombie.isDeadOrDying() || zombie.isSubmerged()) continue;
                if (!zombie.hasMetallicArmor()) continue;
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = zombie;
                }
            }
        }
        return closest;
    }

    private void initPlantLinkedState(Plant plant) {
        if (plantLinkedStateInitialized) return;
        plantLinkedStateInitialized = true;
        if (plantProjectileType == PlantProjectileType.SPORE) {
            plant.setLifespanSeconds(60.0f + lifespanBonusSeconds);
        }
    }

    private void applyWarmth(Plant plant) {
        if (plant.getTile() == null) return;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), warmthRadius)) {
            for (Plant plant2 : tile.getPlants()) {
                com.workshop.models.gameModels.effects.PlantFrozen frozenEffect = plant2.getFrozenEffect();
                if (frozenEffect != null) {
                    frozenEffect.melt(plant2);
                }
            }
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;

        if (upgrade.intervalChg != 0) {
            this.coolDownSeconds = (float) Math.max(0.1f, this.coolDownSeconds + upgrade.intervalChg);
        }

        if (upgrade.specialModifier == null) return;
        applySpecialModifier(plant, upgrade.specialModifier);
    }

    private boolean applyAttackSpeedModifier(String specialModifier) {
        switch (specialModifier) {
            case "Atk Speed +10%":
                this.coolDownSeconds = Math.max(1, (int) Math.round(this.coolDownSeconds* 0.9));
                return true;
            case "Atk Speed +15%":
                this.coolDownSeconds = Math.max(1, (int) Math.round(this.coolDownSeconds * 0.85));
                return true;
            case "Charge Time -1s":
            case "Regen -1s":
                this.coolDownSeconds = Math.max(1, this.coolDownSeconds - 10);
                return true;
            default:
                return false;
        }
    }

    // افکت‌های ویژه‌ی گلوله مثل یخ و آتش را روی شلیک اعمال می‌کند
    private void applySpecialModifier(Plant plant, String specialModifier) {
        if (applyAttackSpeedModifier(specialModifier)) return;
        switch (specialModifier) {
            case "Butter +5%":
                this.altProbability += 5;
                break;
            case "Dmg/Tick +5":
                this.damage += 5;
                break;
            case "Pierce +1":
                this.pierceCount++;
                break;
            case "Range +1 Tile":
                if (this.rangeInTiles > 0) {
                    this.rangeInTiles++;
                }
                break;
            case "Chill Time +2s":
                this.chillDurationSeconds += 20;
                break;
            case "AoE Dmg +15":
                this.splashDamage += 15;
                break;
            case "Lifespan +10s":
                if (plant.getLifespanSeconds() > 0) {
                    plant.addLifespanSeconds(100);
                } else {
                    this.lifespanBonusSeconds += 100;
                }
                break;
            case "Target Priority Up":
                this.prioritizeStrongestTarget = true;
                break;
            case "Warmth Radius +1":
                this.warmthRadius++;
                break;
            case "Plant Food Chance +5%":
                plant.addPlantFoodChanceBonus(5);
                break;
        }
    }
}
