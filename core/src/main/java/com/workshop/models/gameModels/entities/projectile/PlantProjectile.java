package com.workshop.models.gameModels.entities.projectile;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;

import java.util.HashSet;
import java.util.Set;
import com.badlogic.gdx.math.Vector2;

public class PlantProjectile extends Projectile {

    // مقدار پیش‌فرض آفست دهن: هر جا که به‌طور جداگانه یک Vector2 دیگر برای یک پرتاب خاص
    // مشخص نشود (مثلاً هنوز آن را سفارشی نکرده‌اید)، همین مقدار استفاده می‌شود
    public static final Vector2 DEFAULT_MOUTH_OFFSET = new Vector2(0f, 0f);

    private PlantProjectileType type;

    private int pierceRemaining = 0;
    private int splashDamage = 0;
    private float effectDurationSeconds = 0;
    private final Set<Object> hitTargets = new HashSet<>();
    // وقتی زامبیِ منعکس‌کننده (مثل Juggler) جهت تیر را برمی‌گرداند true می‌شود؛
    // تیرِ برگشتی باید به گیاه آسیب بزند، نه دوباره به زامبی
    private boolean reflected = false;

    // طبقِ درخواستِ کاربر: پرتابه‌های موربِ Threepeater فقط تا رسیدن به وسطِ ردیفِ بالایی/پایینی
    // مورب می‌روند؛ بعد از آن سرعتِ y صفر می‌شود و فقط مستقیم ادامه می‌دهد
    private boolean stopDiagonalAtRowCenter = false;
    private float diagonalTargetY = 0f;
    private int diagonalTargetRow = -1;
    private boolean bouncing = false;
    private float bounceLifetimeSeconds = -1f;
    private float bounceAgeSeconds = 0f;

    // فیکس باگ (Rotobaga/Starfruit): این پرتابه‌ها بین چند ردیف حرکت می‌کنند
    // با فرمول گسسته‌ی boardYForRow رسم شوند حرکتشان تکه‌تکه به‌نظر میرسد. این
    // پرچم باعث می‌شود GameView مثل Grapeshotی کمانه‌کننده، y را با مختصات مطلق رسم کند
    private boolean continuousRowMovement = false;
    // طبق درخواست کاربر: Rotobaga/Starfruit و Bowling Bulb (پس از انحراف) نباید با برخورد به لبه‌های
    // زمین نابود شوند/بازتاب پیدا کنند، بلکه مسیرشان را ادامه دهند
    private boolean passThroughBoardEdge = false;
    // طبق درخواست کاربر: پرتابه Bowling Bulb فقط یک‌بار منحرف می‌شود
    private boolean deflected = false;

    // mouthOffset: فاصلهٔ دهن گیاه از وسط گیاه (بر حسب x و y)؛ این بردار روی خود گیاه ذخیره نمی‌شود
    // و صرفاً همین‌جا، دقیقاً لحظهٔ ساختن پروچکتایل، ساخته می‌شود؛ به همین دلیل هر پرتاب (حتی چند پرتاب هم‌زمان از یک گیاه) می‌تواند مقدار متفاوتی داشته باشد.
    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vector2 customSpeed,
            Vector2 mouthOffset) {
        super(startTile.getRow(),
            // قرارداد مرکز تایل (+50) هم‌راستا با گیاه و زامبی: تیر از مرکز تایلی گیاه
            // خارج می‌شود، نه از گوشهٔ پایین-چپ آن؛ اگر mouthOffset داده شده باشد، روی همین مرکز اعمال می‌شود
            new Vector2(startTile.getCol() * TILE_SIZE + TILE_SIZE / 2f + (mouthOffset != null ? mouthOffset.x : 0f),
                startTile.getRow() * TILE_SIZE + TILE_SIZE / 2f + (mouthOffset != null ? mouthOffset.y : 0f)),
            damage,
            type.isLobbed());
        this.type = type;
        if (customSpeed != null) {
            setSpeed(customSpeed);
        } else {
            setSpeed(type.isLobbed() ? new Vector2(40f, 0f) : new Vector2(50f, 0f));
        }

        // طبقِ درخواستِ کاربر: پرتابه‌های موربِ Threepeater (آنهایی که هم‌زمان سرعتِ x و y دارند) فقط تا
        // رسیدن به وسطِ ردیفِ بالایی/پایینی (همان ردیفی که روبروش است) مورب می‌روند؛ بعد از آن
        // طبقِ درخواستِ کاربر مستقیم (فقط افقی) ادامه می‌دهد (بررسی واقعی در update)
        if (type == PlantProjectileType.THREE_PEA && this.speed != null && this.speed.y != 0f) {
            int rowDelta = this.speed.y > 0f ? 1 : -1;
            this.diagonalTargetRow = startTile.getRow() + rowDelta;
            this.diagonalTargetY = this.diagonalTargetRow * TILE_SIZE + TILE_SIZE / 2f;
            this.stopDiagonalAtRowCenter = true;
        }

        // فیکس باگ (Rotobaga/Starfruit): این دو نوع همیشه بین چند ردیف حرکت می‌کنند; پس هم رسمشان
        // باید پیوسته باشد و هم نباید با برخورد به لبه‌های زمین نابود/بازتاب شوند، بلکه
        // باید کاملا از زمین خارج شوند
        if (type == PlantProjectileType.STAR || type == PlantProjectileType.DIAGONAL_PEA) {
            this.continuousRowMovement = true;
            this.passThroughBoardEdge = true;
        }
    }

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vector2 customSpeed) {
        this(startTile, type, damage, customSpeed, null);
    }

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage) {
        this(startTile, type, damage, null, null);
    }

    // فیکسِ باگ: قبلاً پرتابه‌ی گیاه (برخلافِ ZombieProjectile) هیچ راهی برای قفل‌شدن روی xِ
    // هدف نداشت؛ فقط با سرعتِ ثابت مستقیم می‌رفت جلو، پس یا خیلی زود از کنارِ هدف (وقتی هنوز در هوا و
    // hasLanded()==false بود) رد می‌شد، یا هیچ‌وقت دقیقاً روی تایلِ هدف «فرود» نمی‌آمد. targetX
    // دقیقاً همان الگویِ ZombieProjectile.setTargetX را برای پرتابه‌های منجنیقیِ گیاه (کلم‌پرت و
    // بقیه‌ی pult ها) پیاده‌سازی می‌کند: وقتی پرتابه به targetX می‌رسد، همان‌جا «فرود» می‌آید
    // (z=Z_GROUND) و می‌ایستد تا برخورد واقعی پردازش شود.
    private float targetX = -1;
    private float targetY = -1;
    private int lockedTargetRow = -1;
    // فودافکت lobberها زامبی تصادفی در هر ردیفی را هدف می‌گیرند؛ نباید وسط پرواز
    // به زامبیِ دیگری در ردیفِ گیاه سوییچ کنند یا به‌خاطر خالی بودنِ همان ردیف منفجر شوند
    private boolean freezeTarget = false;

    public void setTargetX(float targetX) {
        this.targetX = targetX;
    }

    public void setTargetPoint(float targetX, float targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
        this.lockedTargetRow = targetY >= 0f ? (int) (targetY / TILE_SIZE) : -1;
        this.freezeTarget = true;
    }

    // قوس بین‌ردیفی باید با مختصات مطلق مدل رسم شود، نه با boardYForRow گسسته
    public boolean isCrossRowLob() {
        return freezeTarget && targetY >= 0f;
    }

    public boolean isTargetLocked() {
        return freezeTarget && lockedTargetRow >= 0 && targetX >= 0f;
    }

    public int getLockedTargetRow() {
        return lockedTargetRow;
    }

    public int getLockedTargetCol() {
        return targetX >= 0f ? (int) (targetX / TILE_SIZE) : -1;
    }

    // فودافکت lobber فقط روی تایلِ قفل‌شده برخورد می‌کند.
    // شوت معمولی قفل ردیف/ستون ندارد و بعد از فرود مثل قبل با زامبی/قبر همان ردیف برخورد می‌کند.
    public boolean isReadyToHitGroundTarget() {
        if (!isLobbed()) return true;
        if (!hasLanded()) return false;
        if (!isTargetLocked()) return true;
        if (getPosition() == null) return false;
        int col = (int) (getPosition().x / TILE_SIZE);
        int row = (int) (getPosition().y / TILE_SIZE);
        return row == lockedTargetRow && col == getLockedTargetCol();
    }

    public float getTargetX() {
        return targetX;
    }

    // فیکسِ باگ: قفلِ سختِ قبلی («همین‌که x به targetX رسید یک‌دفعه z=Z_GROUND شود») باعث می‌شد
    // اگر در آن لحظه هنوز خیلی بالا (z خیلی کمتر از Z_GROUND) بود، پرتابه به‌طرزِ ناگهانی و
    // غیرطبیعی سقوط کند — چون سرعتِ افقیِ ثابت هیچ ربطی به سرعتِ طیِ ارتفاع نداشت. حالا هر فریم،
    // سرعتِ افقی طوری محاسبه می‌شود که دقیقاً هم‌زمان با فرودِ طبیعیِ ارتفاع (طبقِ همان فیزیکِ
    // GRAVITY/speedZ که در Projectile.updatePhysics استفاده می‌شود) به targetX برسد؛ در نتیجه
    // فرود همیشه یک قوسِ کاملاً پیوسته و نرم است، نه یک پرشِ ناگهانی. اگر هم زامبیِ دیگری در طولِ
    // پرواز جلوتر از هدفِ فعلی وارد همان ردیف شود، هدف به سرِ همان زامبی تغییر می‌کند (دقیقاً
    // «روی سرش سقوط کند»، طبقِ درخواستِ کاربر).
    public void enableBoardBounce(float lifetimeSeconds) {
        this.bouncing = true;
        this.bounceLifetimeSeconds = lifetimeSeconds;
        this.bounceAgeSeconds = 0f;
    }

    public boolean isBouncing() {
        return bouncing;
    }

    @Override
    protected boolean shouldBounceOnBoardEdge() {
        return bouncing;
    }

    public boolean isContinuousRowMovement() {
        return continuousRowMovement;
    }

    @Override
    protected boolean shouldPassThroughBoardEdge() {
        return passThroughBoardEdge;
    }

    public boolean isDeflected() {
        return deflected;
    }

    // طبق درخواست کاربر: Bowling Bulb بهجای نابود شدن در اولین برخورد با زامبی/قبر/بشکه، فقط
    // یک‌بار با زاویه 45 درجه (تصادفی رو به بالا یا پایین) نسبت به محور افقی منحرف می‌شود و به
    // حرکتش ادامه می‌دهد
    public void deflectDiagonallyOnce() {
        if (deflected || speed == null) return;
        deflected = true;
        float horizontalSpeed = Math.abs(speed.x);
        boolean deflectUpward = new java.util.Random().nextBoolean();
        speed.x = Math.signum(speed.x) * horizontalSpeed;
        speed.y = deflectUpward ? horizontalSpeed : -horizontalSpeed;
        this.continuousRowMovement = true;
        this.passThroughBoardEdge = true;
    }

    @Override
    public void update(float delta) {
        if (bouncing && bounceLifetimeSeconds > 0f) {
            bounceAgeSeconds += delta;
            if (bounceAgeSeconds >= bounceLifetimeSeconds) {
                destroy();
                return;
            }
        }
        // طبقِ درخواستِ کاربر: پرتابه‌های Threepeater تا ابد مورب نمی‌روند؛ فقط تا رسیدن به
        // وسطِ ردیفِ بالا/پایینی مورب می‌روند، بعد از آن سرعتِ y صفر می‌شود و فقط
        // مستقیم (افقی) ادامه می‌دهد
        if (stopDiagonalAtRowCenter && speed != null && speed.y != 0f && getPosition() != null) {
            boolean reachedRowCenter = speed.y > 0f
                    ? getPosition().y >= diagonalTargetY
                    : getPosition().y <= diagonalTargetY;
            if (reachedRowCenter) {
                getPosition().y = diagonalTargetY;
                speed.y = 0f;
                this.row = diagonalTargetRow;
                stopDiagonalAtRowCenter = false;
            }
        }

        if (isLobbed() && !isDestroyed() && targetX >= 0 && getPosition() != null) {
            if (!hasLanded()) {
                // فیکسِ باگ: اگر زامبیِ هدف قبل از فرودِ پرتابه بمیرد و دیگر نه زامبیِ زنده‌ای و
                // نه قبری در همان تایلِ هدف نمانده باشد، پرتابه نباید تا ابد در همان نقطه (که قرار
                // بود سرِ زامبی باشد) معلق بماند؛ فوراً مثلِ برخورد با زمین رفتار می‌کند (onHit)
                // و طبقِ چرخه‌ی معمولِ IMPACT نابود می‌شود
                if (!targetStillValid()) {
                    onHit();
                } else {
                    if (!freezeTarget) retargetIfCloserZombieAppeared();
                    aimHorizontalSpeedAtTarget();
                    aimVerticalSpeedAtTarget();
                }
            } else {
                // بعد از فرودِ طبیعی، دقیقاً سرِ جایش بی‌حرکت می‌ماند تا برخوردِ واقعی پردازش شود
                speed.x = 0f;
                speed.y = 0f;
                getPosition().x = targetX;
                if (targetY >= 0f) {
                    getPosition().y = targetY;
                    if (lockedTargetRow >= 0) this.row = lockedTargetRow;
                }
            }
        }

        updatePhysics(delta);

        if (freezeTarget && hasLanded() && getPosition() != null && targetX >= 0f) {
            getPosition().x = targetX;
            if (targetY >= 0f) getPosition().y = targetY;
            if (lockedTargetRow >= 0) this.row = lockedTargetRow;
            speed.x = 0f;
            speed.y = 0f;
        }
    }

    // بررسی می‌کند آیا هنوز در تایلِ هدف (targetX) یک زامبیِ زنده‌ی غیرِهیپنوتیزم‌شده یا یک قبر
    // وجود دارد؛ اگر هردو از بین رفته باشند (مثلاً زامبیِ هدف مرده و قبری هم آنجا نبوده)، هدف
    // دیگر معتبر نیست
    private boolean targetStillValid() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || gameData.getGamePlay() == null) return true;
        Tile[][] tiles = gameData.getGamePlay();
        int col = (int) (targetX / TILE_SIZE);
        int currentRow = lockedTargetRow >= 0 ? lockedTargetRow : getRow();
        if (currentRow < 0 || currentRow >= tiles.length || col < 0 || col >= tiles[currentRow].length) return true;
        Tile tile = tiles[currentRow][col];
        if (tile == null) return true;
        if (tile.hasGrave() || tile.hasBarrel()) return true;
        for (Zombie zombie : tile.getZombies()) {
            if (!zombie.isDeadOrDying() && !zombie.isHypnotized()) return true;
        }
        return false;
    }

    // اگر زامبیِ زنده و غیرِهیپنوتیزم‌شده‌ای، جلوتر از خودِ پرتابه در همان ردیف، نزدیک‌تر از
    // هدفِ فعلی باشد (یعنی طیِ پرواز به این فاصله رسیده)، هدف به سرِ همان زامبی تغییر می‌کند؛
    // وگرنه هدفِ اولیه (زامبیِ اولیه یا قبر) دست‌نخورده می‌ماند
    private void retargetIfCloserZombieAppeared() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || gameData.getZombies() == null) return;

        float nearestX = -1;
        for (Zombie zombie : gameData.getZombies()) {
            if (zombie == null || zombie.getRow() != getRow()) continue;
            if (zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
            Vector2 zPos = zombie.getPosition();
            if (zPos == null || zPos.x < getPosition().x) continue;
            if (nearestX < 0 || zPos.x < nearestX) {
                nearestX = zPos.x;
            }
        }

        if (nearestX >= 0 && nearestX < targetX) {
            targetX = nearestX;
        }
    }

    // هر فریم سرعتِ افقی را طوری تنظیم می‌کند که دقیقاً هم‌زمان با فرودِ طبیعیِ ارتفاع (z) به
    // targetX برسد — با حلِ همان معادله‌ی فیزیکیِ سقوطِ Projectile.updatePhysics برای زمانِ
    // باقی‌مانده: 0.5*GRAVITY*t^2 + speedZ*t + (z - Z_GROUND) = 0
    public float remainingFlightTicks() {
        float a = 0.5f * GRAVITY;
        float b = speedZ;
        float c = z - Z_GROUND;
        float discriminant = b * b - 4f * a * c;
        if (discriminant < 0f || a <= 0f) return -1f;
        return (-b + (float) Math.sqrt(discriminant)) / (2f * a);
    }

    private void aimHorizontalSpeedAtTarget() {
        float remainingTicks = remainingFlightTicks();
        if (remainingTicks <= 0.01f) {
            getPosition().x = targetX;
            speed.x = 0f;
            return;
        }
        speed.x = (targetX - getPosition().x) / remainingTicks;
    }

    // فودافکت lobber باید از دهن گیاه به ردیفِ زامبیِ هدف برود، نه اینکه روی ردیفِ خودش منفجر شود
    private void aimVerticalSpeedAtTarget() {
        if (targetY < 0f) {
            speed.y = 0f;
            return;
        }
        float remainingTicks = remainingFlightTicks();
        if (remainingTicks <= 0.01f) {
            getPosition().y = targetY;
            speed.y = 0f;
            if (lockedTargetRow >= 0) this.row = lockedTargetRow;
            return;
        }
        speed.y = (targetY - getPosition().y) / remainingTicks;
    }

    public PlantProjectileType getType() {
        return type;
    }

    public boolean isReflected() {
        return reflected;
    }

    public void setReflected(boolean reflected) {
        this.reflected = reflected;
    }

    public void setType(PlantProjectileType type) {
        this.type = type;
    }

    public void setPierceRemaining(int pierceRemaining) {
        this.pierceRemaining = pierceRemaining;
    }

    public boolean consumePierce() {
        if (pierceRemaining > 0) {
            pierceRemaining--;
            return true;
        }
        return false;
    }

    public void setSplashDamage(int splashDamage) {
        this.splashDamage = splashDamage;
    }

    public int getSplashDamage() {
        return splashDamage;
    }

    public void setEffectDurationSeconds(float effectDurationSeconds) {
        this.effectDurationSeconds = effectDurationSeconds;
    }

    public float getEffectDurationSeconds() {
        return effectDurationSeconds;
    }

    public boolean hasAlreadyHit(Object target) {
        return hitTargets.contains(target);
    }

    public void markHit(Object target) {
        hitTargets.add(target);
    }

    // وضعیت گلوله‌ی گیاه را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = true;

        dto.row = this.row;
        dto.x = this.position.x;
        dto.y = this.position.y;
        dto.z = this.z;
        dto.speedZ = this.speedZ;
        dto.speedX = this.speed.x;
        dto.speedY = this.speed.y;
        dto.damage = this.damage;
        dto.lobbed = this.lobbed;
        dto.startX = this.startX;
        dto.maxTravelTiles = this.maxTravelTiles;

        dto.plantProjectileType = this.type;
        dto.pierceRemaining = this.pierceRemaining;
        dto.splashDamage = this.splashDamage;
        dto.effectDurationSeconds = this.effectDurationSeconds;

        return dto;
    }

    public void restoreFromDTO(ProjectileDTO dto) {
        this.row = dto.row;
        this.position.x = dto.x;
        this.position.y = dto.y;
        this.z = dto.z;
        this.speedZ = dto.speedZ;
        this.speed.x = dto.speedX;
        this.speed.y = dto.speedY;
        this.damage = dto.damage;
        this.lobbed = dto.lobbed;
        this.startX = dto.startX;
        this.maxTravelTiles = dto.maxTravelTiles;

        this.type = dto.plantProjectileType;
        this.pierceRemaining = dto.pierceRemaining;
        this.splashDamage = dto.splashDamage;
        this.effectDurationSeconds = dto.effectDurationSeconds;
    }
}
