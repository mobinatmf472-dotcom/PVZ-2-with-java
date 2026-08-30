package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.badlogic.gdx.math.Vector2;

/**
 * پرتاب ایمپ گارگانتوار: دو کلیپ پشت‌سرهم ({@code fire} سپس {@code cannon_fire})،
 * و خودِ ایمپ فقط وسط کلیپ دوم با قوس سهموی پرتاب می‌شود.
 */
public class ThrowImp implements ZombieAbility {

    private static final int THROW_COLUMNS_AHEAD = 3;
    private static final int LAST_COLUMN = 0;
    private static final float DEFAULT_FIRE_CLIP_SECONDS = 0.85f;
    private static final float DEFAULT_CANNON_FIRE_CLIP_SECONDS = 1.10f;

    /**
     * نقطهٔ خروج ایمپ نسبت به مرکز گارگانتوار — همان قرارداد Hunter/Octopus و mouth offset گیاهان.
     * X روی مختصات مدل است؛ Y ارتفاع بصری (محور z) چون پرتاب سهموی است.
     * این مقدار را همین‌جا عوض کنید تا ببینید ایمپ از کجای بدن جدا می‌شود.
     */
    public static final Vector2 DEFAULT_THROW_OFFSET = new Vector2(-180.0f, 311.0f);

    private final Zombie self;
    private final int maxHp;
    private final Vector2 throwOffset;

    private float fireClipSeconds = DEFAULT_FIRE_CLIP_SECONDS;
    private float cannonFireClipSeconds = DEFAULT_CANNON_FIRE_CLIP_SECONDS;
    // چند ثانیه بعد از شروع کلیپ دوم (cannon_fire) ایمپ واقعاً پرتاب شود.
    // مقدار منفی یعنی هنوز سفارشی نشده و از ZombieAbilityTiming / صفر استفاده می‌شود.
    private float secondClipLaunchDelaySeconds = -1f;

    private boolean throwSequenceStarted = false;
    private boolean isCasting = false;
    private boolean hasLaunchedThisCast = false;
    private float castElapsedSeconds = 0f;

    public ThrowImp(Zombie self) {
        this(self, null);
    }

    public ThrowImp(Zombie self, Vector2 throwOffset) {
        this.self = self;
        this.maxHp = self != null ? self.getFirstHp() : 0;
        this.throwOffset = throwOffset != null ? new Vector2(throwOffset) : new Vector2(DEFAULT_THROW_OFFSET);
        applyTypeTiming();
    }

    public ThrowImp withThrowOffset(Vector2 newOffset) {
        if (newOffset != null) {
            this.throwOffset.set(newOffset);
        }
        return this;
    }

    /**
     * چند ثانیه بعد از شروع انیمیشن دوم ({@code cannon_fire}) ایمپ پرتاب شود.
     * مثل {@code ThrowProjectile.withProjectileLaunchDelay} و {@code ShootAction.withProjectileLaunchDelay}.
     */
    public ThrowImp withSecondClipLaunchDelay(float launchDelaySeconds) {
        this.secondClipLaunchDelaySeconds = launchDelaySeconds;
        return this;
    }

    public ThrowImp withClipDurations(float fireClipSeconds, float cannonFireClipSeconds) {
        if (!Float.isNaN(fireClipSeconds) && fireClipSeconds > 0f) {
            this.fireClipSeconds = fireClipSeconds;
        }
        if (!Float.isNaN(cannonFireClipSeconds) && cannonFireClipSeconds > 0f) {
            this.cannonFireClipSeconds = cannonFireClipSeconds;
        }
        return this;
    }

    @Override
    public void configureTiming(float actionDurationSeconds, float cooldownSeconds) {
        if (!Float.isNaN(actionDurationSeconds) && actionDurationSeconds > 0f) {
            float first = ZombieAbilityTiming.firstClipSeconds(self != null ? self.getType() : null);
            if (!Float.isNaN(first) && first > 0f && first < actionDurationSeconds) {
                this.fireClipSeconds = first;
                this.cannonFireClipSeconds = actionDurationSeconds - first;
            } else {
                this.cannonFireClipSeconds = Math.max(0.1f, actionDurationSeconds - this.fireClipSeconds);
            }
        }
        float mappedLaunchDelay = ZombieAbilityTiming.projectileLaunchDelaySeconds(
                self != null ? self.getType() : null);
        if (this.secondClipLaunchDelaySeconds < 0f && !Float.isNaN(mappedLaunchDelay) && mappedLaunchDelay >= 0f) {
            this.secondClipLaunchDelaySeconds = mappedLaunchDelay;
        }
    }

    private void applyTypeTiming() {
        if (self == null) return;
        float first = ZombieAbilityTiming.firstClipSeconds(self.getType());
        if (!Float.isNaN(first) && first > 0f) this.fireClipSeconds = first;
        float second = ZombieAbilityTiming.secondClipSeconds(self.getType());
        if (!Float.isNaN(second) && second > 0f) this.cannonFireClipSeconds = second;
        float mappedLaunchDelay = ZombieAbilityTiming.projectileLaunchDelaySeconds(self.getType());
        if (!Float.isNaN(mappedLaunchDelay) && mappedLaunchDelay >= 0f) {
            this.secondClipLaunchDelaySeconds = mappedLaunchDelay;
        }
    }

    private float getFireClipSeconds() {
        return fireClipSeconds > 0f ? fireClipSeconds : DEFAULT_FIRE_CLIP_SECONDS;
    }

    private float getCannonFireClipSeconds() {
        return cannonFireClipSeconds > 0f ? cannonFireClipSeconds : DEFAULT_CANNON_FIRE_CLIP_SECONDS;
    }

    private float getTotalCastSeconds() {
        return getFireClipSeconds() + getCannonFireClipSeconds();
    }

    private float getSecondClipLaunchDelaySeconds() {
        if (secondClipLaunchDelaySeconds >= 0f) return secondClipLaunchDelaySeconds;
        return 0f;
    }

    @Override
    public String getCurrentAnimClipName() {
        if (!isCasting) return null;
        return isInSecondClip() ? "cannon_fire" : "fire";
    }

    private boolean isInSecondClip() {
        return castElapsedSeconds >= getFireClipSeconds();
    }

    private void startCast() {
        isCasting = true;
        hasLaunchedThisCast = false;
        throwSequenceStarted = true;
        castElapsedSeconds = 0f;
        self.triggerAbilityAnimation(getTotalCastSeconds());
    }

    private int resolveTargetColumn() {
        int gargCol = self.getColumn();
        int remainingToLast = gargCol - LAST_COLUMN;
        if (remainingToLast < THROW_COLUMNS_AHEAD) return LAST_COLUMN;
        return gargCol - THROW_COLUMNS_AHEAD;
    }

    private void throwImp() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || self == null || self.getPosition() == null) return;
        if (self.isDeadOrDying()) return;

        int targetRow = self.getRow();
        int targetCol = resolveTargetColumn();
        float targetX = targetCol * 100f + 50f;
        float spawnY = targetRow * 100f + 50f;

        Vector2 offset = throwOffset != null ? throwOffset : DEFAULT_THROW_OFFSET;
        float spawnX = self.getPosition().x + offset.x;

        Zombie imp = new Zombie(ZombieType.IMP, spawnX, spawnY);
        imp.launchTowards(targetX, offset);
        gameData.spawnZombie(imp);
        self.markImpThrown();
        CurrentGameData.postMessage("zombie threw imp");
    }

    @Override
    public void update(float delta) {
        if (self == null || self.isDeadOrDying()) {
            isCasting = false;
            return;
        }

        if (isCasting) {
            castElapsedSeconds += delta;
            float fireSeconds = getFireClipSeconds();
            float totalSeconds = getTotalCastSeconds();

            // ایمپ فقط وسط کلیپ دوم پرتاب می‌شود، نه از شروع fire و نه قبل از انیمیشن
            if (!hasLaunchedThisCast && castElapsedSeconds >= fireSeconds + getSecondClipLaunchDelaySeconds()) {
                throwImp();
                hasLaunchedThisCast = true;
            }

            if (castElapsedSeconds >= totalSeconds) {
                isCasting = false;
                castElapsedSeconds = 0f;
            } else {
                self.triggerAbilityAnimation(Math.max(0.01f, totalSeconds - castElapsedSeconds));
            }
            return;
        }

        if (throwSequenceStarted) return;
        if (self.getHp() <= (maxHp / 2)) {
            startCast();
        }
    }
}
