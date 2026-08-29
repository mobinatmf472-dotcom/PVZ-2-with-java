package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.enums.ZombieType;

import java.util.EnumMap;
import java.util.Map;

/**
 * زمان انجام کار خاص (مدت پخش انیمیشن)، cooldown بین دو بار انجام آن کار،
 * و لحظه‌ی واقعی پرتاب پرتابه داخل انیمیشن — به‌ازای هر نوع زامبی،
 * حتی وقتی چند زامبی از یک کلاس Ability مشترک استفاده می‌کنند.
 *
 * مقدار {@code NaN} یعنی برای آن نوع زامبی مقداری ثبت نشده و Ability باید از پیش‌فرض خودش استفاده کند.
 */
public final class ZombieAbilityTiming {

    private static final Map<ZombieType, Float> COOLDOWN_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ACTION_DURATION_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> PROJECTILE_LAUNCH_DELAY_SECONDS = new EnumMap<>(ZombieType.class);

    static {
        // Hunter و Octopus هر دو ThrowProjectile دارند؛ این مقدارها را جدا و مستقل بگذارید
        COOLDOWN_SECONDS.put(ZombieType.HUNTER, 10.0f);
        COOLDOWN_SECONDS.put(ZombieType.OCTOPUS, 15.0f);

        ACTION_DURATION_SECONDS.put(ZombieType.HUNTER, 2.10f);
        ACTION_DURATION_SECONDS.put(ZombieType.OCTOPUS, 3.0f);

        // چند ثانیه بعد از شروع انیمیشن کار خاص، پرتابه واقعاً پرتاب شود
        // (مثل ShootAction.withProjectileLaunchDelay برای گیاهان)
        PROJECTILE_LAUNCH_DELAY_SECONDS.put(ZombieType.HUNTER, 0.83f);
        PROJECTILE_LAUNCH_DELAY_SECONDS.put(ZombieType.OCTOPUS, 1.2f);
    }

    private ZombieAbilityTiming() {
    }

    public static float cooldownSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = COOLDOWN_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static float actionDurationSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = ACTION_DURATION_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static float projectileLaunchDelaySeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = PROJECTILE_LAUNCH_DELAY_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static void setCooldownSeconds(ZombieType type, float seconds) {
        if (type != null) COOLDOWN_SECONDS.put(type, seconds);
    }

    public static void setActionDurationSeconds(ZombieType type, float seconds) {
        if (type != null) ACTION_DURATION_SECONDS.put(type, seconds);
    }

    public static void setProjectileLaunchDelaySeconds(ZombieType type, float seconds) {
        if (type != null) PROJECTILE_LAUNCH_DELAY_SECONDS.put(type, seconds);
    }
}
