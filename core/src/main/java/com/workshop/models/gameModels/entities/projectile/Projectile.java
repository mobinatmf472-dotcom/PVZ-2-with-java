package com.workshop.models.gameModels.entities.projectile;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.badlogic.gdx.math.Vector2;

public abstract class Projectile extends Entity implements Moveable {

    /**
     * ناظرهای صوتیِ پروجکتایل (الگویِ Observer): مدل فقط با پرتاب‌شدن/برخوردکردنِ هر پروجکتایل‬
     * ‫به این ناظرها خبر می‌دهد و هیچ ارجاعی به سیستمِ صدا یا هر چیزِ دیگری از لایه‌ی View ندارد.‬
     * ‫پخشِ افکتِ صوتیِ واقعی توسط یک ناظر در لایه‌ی View (views/audio/ProjectileAudioBridge)‬
     * ‫انجام می‌شود؛ این‌جا فقط اعلامِ رویداد است، نه پخشِ صدا.‬
     */
    public interface ProjectileSoundListener {
        void onProjectileLaunched(Projectile projectile);
        void onProjectileHit(Projectile projectile);
    }

    private static final java.util.List<ProjectileSoundListener> soundListeners = new java.util.ArrayList<>();

    public static void addSoundListener(ProjectileSoundListener listener) {
        if (listener != null && !soundListeners.contains(listener)) {
            soundListeners.add(listener);
        }
    }

    public static void removeSoundListener(ProjectileSoundListener listener) {
        soundListeners.remove(listener);
    }

    private static void notifyLaunched(Projectile projectile) {
        for (ProjectileSoundListener listener : soundListeners) {
            listener.onProjectileLaunched(projectile);
        }
    }

    private static void notifyHit(Projectile projectile) {
        for (ProjectileSoundListener listener : soundListeners) {
            listener.onProjectileHit(projectile);
        }
    }

    public static final int TILE_SIZE = 100;
    public static final float Z_GROUND = 100f;
    // فیکسِ باگ: مقدارِ قبلی (0.6f) باعث می‌شد یک شلیکِ منجنیقی (کلم‌پرت و بقیه‌ی pult ها) حدودِ
    // ۴ ثانیه در هوا بماند و کاملاً اسلوموشن به‌نظر برسد. نسبتِ سرعتِ افقی/عمودی طبقِ همین ثابت و
    // speedZِ اولیه در initHeight() خودکار محاسبه می‌شود (aimHorizontalSpeedAtTarget)، پس تغییرِ
    // هم‌زمانِ این دو مقدار، همان قوسِ نسبی را حفظ می‌کند و فقط کلِ حرکت را سریع‌تر می‌کند.
    protected static final float GRAVITY = 6.0f;

    protected int damage;
    protected Vector2 speed = new Vector2(0, 0);
    protected int row;
    protected boolean isDestroyed = false;
    protected boolean lobbed = false;

    protected float z = Z_GROUND;
    protected float speedZ = 0f;

    // visual state: FLYING plays the travel animation; on impact a short hit
    // animation plays (IMPACT) and then the projectile is destroyed.
    protected ProjectileState projectileState = ProjectileState.FLYING;
    private float impactSecondsLeft = 0f;
    // وقتی پرتابه برخورد می‌کند، حدود یک ثانیه در حالتِ IMPACT می‌ماند و انیمیشنِ برخورد پخش می‌شود
    private static final float IMPACT_ANIM_SECONDS = 0.5f;

    protected float getImpactAnimSeconds() {
        return IMPACT_ANIM_SECONDS;
    }

    protected int maxTravelTiles = -1;
    protected float startX;

    // شناسه‌ی یکتای شبکه: برای جفت‌کردنِ پایدارِ پرتابه‌ها بین اسنپ‌شات‌های مسابقه‌ی دونفره.
    // سمتِ آینه (کلاینتی که زمین را از اسنپ‌شات می‌بیند) با setNetId شناسه‌ی میزبان را کپی می‌کند.
    private static final java.util.concurrent.atomic.AtomicInteger NET_ID_COUNTER =
            new java.util.concurrent.atomic.AtomicInteger(1);
    private int netId = NET_ID_COUNTER.getAndIncrement();

    public int getNetId() {
        return netId;
    }

    public void setNetId(int netId) {
        this.netId = netId;
    }

    protected Projectile(int row, Vector2 startPosition, int damage, boolean lobbed) {
        super();
        this.row = row;
        this.damage = damage;
        this.lobbed = lobbed;
        this.position = new Vector2(startPosition != null ? startPosition.x : 0,
                startPosition != null ? startPosition.y : 0);
        this.startX = this.position.x;
        initHeight();

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.addProjectile(this);
        }
        notifyLaunched(this);
    }

    protected void initHeight() {
        if (lobbed) {
            this.z = Z_GROUND - 20f;
            // فیکسِ باگ: هم‌زمان با افزایشِ GRAVITY، سرعتِ عمودیِ اولیه هم بیشتر شده تا زمانِ کلِ
            // پروازِ منجنیقی از حدودِ ۴ ثانیه به حدودِ ۱.۳-۱.۴ ثانیه برسد (تندتر، نه فقط بلندتر)
            this.speedZ = -40f;
        } else {
            this.z = Z_GROUND - 15f;
            this.speedZ = 0f;
        }
    }

    // ==========================================================================================
    //  مرزهای «آبجکت مستطیلیٔ زمین بازی» بر حسب واحدِ مدل
    //  قراردادِ نقشه در HandleMapServices: روی نقشهٔ Tiled دقیقاً یک آبجکتِ
    //  مستطیلی با پراپرتیِ type="game play" وجود دارد و همان مستطیل، زمینِ بازی
    //  به اندازهٔ Game.PLAYABLE_COLS × Game.ROWS تایل است؛ مبدأِ مختصاتِ مدل (x=0,y=0)
    //  روی گوشهٔ همان مستطیل می‌افتد و هر تایل در واحدِ مدل TILE_SIZE است؛ پس انتهای
    //  آن آبجکت دقیقاً به‌صورتِ زیر حساب می‌شود و هیچ عددِ پیکسلی هاردکد نمی‌شود؛
    //  اگر مستطیلِ نقشه بزرگ/کوچک شود، HandleMapServices اندازهٔ تایل را متناسب حساب
    //  می‌کند و این مرز همچنان درست می‌ماند.
    //  توجه: ستونِ دهم (ستونِ اسپاونِ زامبی) بیرون از این مستطیل است، پس تیر
    //  درست روی لبهٔ پایانیِ زمین منفجر می‌شود — دقیقاً مانندِ خودِ PvZ.
    // ==========================================================================================
    public static final float BOARD_MODEL_START_X = 0f;
    public static final float BOARD_MODEL_START_Y = 0f;

    public static float boardModelEndX() {
        return (float) com.workshop.models.Game.PLAYABLE_COLS * TILE_SIZE;
    }

    public static float boardModelEndY() {
        return (float) com.workshop.models.Game.ROWS * TILE_SIZE;
    }

    // آیا تیر به انتهایِ آبجکتِ مستطیلیِ زمین رسیده است؟ تیرِ گیاهان به راست می‌رود
    // (لبهٔ راستِ مستطیل) و تیرِ زامبی‌ها به چپ (لبهٔ چپِ مستطیل)
    protected boolean hasReachedBoardEnd() {
        if (position == null) return false;
        boolean movingLeft = speed != null && speed.x < 0;
        if (movingLeft) return position.x <= BOARD_MODEL_START_X;
        return position.x >= boardModelEndX();
    }

    // تیر ممکن است در یک فریم کمی از لبه رد شود؛ برای اینکه انیمیشنِ برخورد
    // دقیقاً روی لبهٔ آبجکت پخش شود، موقعیت را به لبه می‌چسبانیم
    protected void clampInsideBoardEdge() {
        if (position == null) return;
        if (position.x > boardModelEndX()) position.x = boardModelEndX();
        if (position.x < BOARD_MODEL_START_X) position.x = BOARD_MODEL_START_X;
        float maxY = boardModelEndY() - 1f;
        if (position.y > maxY) position.y = maxY;
        if (position.y < BOARD_MODEL_START_Y) position.y = BOARD_MODEL_START_Y;
    }

    // هر فریم حرکت فیزیکی گلوله و برخوردش را بر اساس delta محاسبه می‌کند.
    // `speed`/`GRAVITY`/`speedZ` نگه‌دارنده‌ی معنای "به‌ازای هر تیک" قدیمی هستند؛
    // با ضرب در delta * TICKS_PER_SECOND به حرکتی پیوسته و هماهنگ با فریم‌ریت تبدیل می‌شوند.
    protected void updatePhysics(float delta) {
        if (isDestroyed) return;
        if (projectileState == ProjectileState.IMPACT) {
            impactSecondsLeft -= delta;
            if (impactSecondsLeft <= 0f) destroy();
            return;
        }

        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;

        changePosition(new Vector2(speed.x * ticksElapsed, speed.y * ticksElapsed));

        if (speed.y != 0) {
            // 🌟 باگ‌فیکس: لبهٔ بالا/پایینِ همان آبجکتِ مستطیلی هم «انتهای زمین»
            // است؛ پس اینجا هم به‌جای نابودیِ خشکِ قبلی، از مسیرِ برخورد (onHit) رد می‌شود
            boolean outOfVerticalBounds = position.y < BOARD_MODEL_START_Y || position.y >= boardModelEndY();
            // Rotobaga/Starfruit (va Bowling Bulb-e monharef shode) bayad az marz-e zamin
            // rad shode va kamelan kharej shavand, na inke nabud ya baztab shavand
            if (outOfVerticalBounds && !shouldPassThroughBoardEdge()) {
                clampInsideBoardEdge();
                if (shouldBounceOnBoardEdge()) bounceOnBoardEdge();
                else onHit();
                return;
            }
            if (!outOfVerticalBounds) {
                this.row = (int) (position.y / TILE_SIZE);
            }
        }

        if (maxTravelTiles > 0 && Math.abs(position.x - startX) > (float) maxTravelTiles * TILE_SIZE) {
            destroy();
            return;
        }

        if (lobbed) {
            speedZ += GRAVITY * ticksElapsed;
            z += speedZ * ticksElapsed;
            if (z >= Z_GROUND) {
                z = Z_GROUND;
                speedZ = 0f;
            }
        }

        // 🌟 باگ‌فیکس: تیر وقتی به «انتهای آبجکتِ مستطیلیِ زمین بازی» می‌رسد باید نابود
        // شود و نابودی‌اش دقیقاً مثلِ برخورد به زامبی/قبر باشد؛ یعنی همان onHit() که
        // CollisionService صدا می‌زند: اول یک ثانیه انیمیشنِ IMPACT پخش می‌شود و بعد
        // destroy() و حذف از CurrentGameData. قبلاً تیر از زمین بیرون می‌زد، تا x=2000
        // ادامه می‌داد و بی‌هیچ انیمیشنی ناپدید می‌شد.
        if (hasReachedBoardEnd()) {
            if (shouldPassThroughBoardEdge()) {
                // be jaye nabudi/baztab, be masirash edame mideh va az zamin kharej mishavad;
                // tor-e imani-ye payin (kheili dur az zamin) ba'dan nabudesh mikonad
            } else {
                clampInsideBoardEdge();
                if (shouldBounceOnBoardEdge()) bounceOnBoardEdge();
                else onHit();
                return;
            }
        }

        // تورِ ایمنی: اگر پرتابه‌ای (مانندِ پرتابهٔ بازیابی‌شده از سیو با مختصاتِ
        // نامعتبر) خیلی بیرون از زمین بود، بدون انیمیشن حذف می‌شود
        if (position.x > 2000 || position.x < -100 || position.y > 1500 || position.y < -100) {
            destroy();
        }
    }

    public boolean hasLanded() {
        return z >= Z_GROUND;
    }

    // فیکسِ باگ: قبلاً z (ارتفاعِ فرضیِ پرتابه‌های منحنی) هیچ‌جا برای رسم استفاده نمی‌شد؛
    // این متد فاصله‌ی فعلی از زمین را برمی‌گرداند تا لایهِ View بتواند قوسِ منجنیقی را واقعاً روی
    // صف��ه نشان دهد (صفر یعنی روی زمین، مقاد����ِ بزرگ‌تر یعنی بالاترِ هوا)
    public float getHeightAboveGround() {
        return lobbed ? Math.max(0f, Z_GROUND - z) : 0f;
    }

    // زمان باقی‌مانده تا فرود طبیعی ارتفاع (z) بر حسب تیک — همان معادله‌ای که lobberهای گیاه استفاده می‌کنند
    protected float remainingFlightTicks() {
        float a = 0.5f * GRAVITY;
        float b = speedZ;
        float c = z - Z_GROUND;
        float discriminant = b * b - 4f * a * c;
        if (discriminant < 0f || a <= 0f) return -1f;
        return (-b + (float) Math.sqrt(discriminant)) / (2f * a);
    }

    protected void aimHorizontalSpeedAtTarget(float targetX) {
        if (getPosition() == null || speed == null) return;
        float remainingTicks = remainingFlightTicks();
        // تا وقتی هنوز در هواست X را روی هدف تله‌پورت نکن؛ وگرنه پرتابه از نظر افقی به گیاه
        // می‌رسد و بعد قوس z آن را دوباره بالا می‌برد.
        if (remainingTicks <= 0.01f) {
            if (Z_GROUND - z <= 8f) {
                getPosition().x = targetX;
                speed.x = 0f;
            }
            return;
        }
        speed.x = (targetX - getPosition().x) / remainingTicks;
    }

    protected void aimVerticalSpeedAtTarget(float targetY) {
        if (getPosition() == null || speed == null) return;
        if (targetY < 0f) {
            speed.y = 0f;
            return;
        }
        float remainingTicks = remainingFlightTicks();
        if (remainingTicks <= 0.01f) {
            getPosition().y = targetY;
            speed.y = 0f;
            return;
        }
        speed.y = (targetY - getPosition().y) / remainingTicks;
    }

    public void destroy() {
        if (isDestroyed) return;
        isDestroyed = true;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.removeProjectile(this);
        }
    }

    // پس از برخورد با یک موجودیت صدا می‌شود: انیمیشن کوتاه برخورد پخش و سپس نابود می‌شود
    public void onHit() {
        if (isDestroyed || projectileState == ProjectileState.IMPACT) return;
        projectileState = ProjectileState.IMPACT;
        impactSecondsLeft = getImpactAnimSeconds();
        speed = new Vector2(0, 0);
        speedZ = 0f;
        if (lobbed) z = Z_GROUND;
        notifyHit(this);
    }

    public boolean isImpacting() {
        return projectileState == ProjectileState.IMPACT;
    }

    public ProjectileState getProjectileState() {
        return projectileState;
    }

    @Override
    public void changePosition(Vector2 velocity) {
        if (position != null && velocity != null) {
            position.x += velocity.x;
            position.y += velocity.y;
        }
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public boolean isLobbed() {
        return lobbed;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public Vector2 getSpeed() {
        return speed;
    }

    public void setSpeed(Vector2 speed) {
        this.speed = speed;
    }

    @Override
    public int getRow() {
        return row;
    }

    // برای سینکِ شبکه سمتِ آینه: ردیفِ پرتابه‌های ردیف‌عوض‌کن (مثل نخودِ قطری) از روی اسنپ‌شات
    // به‌روز می‌شود؛ در شبیه‌سازیِ عادی updatePhysics خودش row را ست می‌کند و این متد استفاده نمی‌شود.
    public void setRow(int row) {
        this.row = row;
    }

    public void setMaxTravelTiles(int maxTravelTiles) {
        this.maxTravelTiles = maxTravelTiles;
    }

    protected boolean shouldBounceOnBoardEdge() {
        return false;
    }

    // Faghat Rotobaga/Starfruit (va Bowling Bulb-e monharef shode) in ra true mikonand;
    // baghiye-ye projectile-ha (giah ya zombie) hamchenan nabud/baztab-e ghabli ra darand
    protected boolean shouldPassThroughBoardEdge() {
        return false;
    }

    protected void bounceOnBoardEdge() {
        if (position == null || speed == null) return;
        if (position.x <= BOARD_MODEL_START_X) {
            position.x = BOARD_MODEL_START_X;
            speed.x = Math.abs(speed.x);
        }
        if (position.x >= boardModelEndX()) {
            position.x = boardModelEndX();
            speed.x = -Math.abs(speed.x);
        }
        float maxY = boardModelEndY() - 1f;
        if (position.y <= BOARD_MODEL_START_Y) {
            position.y = BOARD_MODEL_START_Y;
            speed.y = Math.abs(speed.y);
        }
        if (position.y >= maxY) {
            position.y = maxY;
            speed.y = -Math.abs(speed.y);
        }
        this.row = (int) (position.y / TILE_SIZE);
    }
}
