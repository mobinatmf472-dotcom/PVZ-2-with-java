package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.enums.ZombieType;

import java.util.EnumMap;
import java.util.Map;

/**
 * زمان انجام کار خاص (مدت پخش انیمیشن)، cooldown بین دو بار انجام آن،
 * و لحظه‌ی واقعی پرتاب پرتابه داخل انیمیشن — به‌ازای هر نوع زامبی،
 * حتی وقتی چند زامبی از یک کلاس Ability مشترک استفاده می‌کنند.
 *
 * مقدار {@code NaN} یعنی برای آن نوع زامبی مقداری ثبت نشده و Ability باید از پیش‌فرض خودش استفاده کند.
 *
 * برای گارگانتوار:
 * <ul>
 *   <li>{@code firstClipSeconds} = مدت کلیپ اول کار خاص ({@code fire})</li>
 *   <li>{@code secondClipSeconds} = مدت کلیپ دوم کار خاص ({@code cannon_fire})</li>
 *   <li>{@code projectileLaunchDelaySeconds} = چند ثانیه بعد از <b>شروع کلیپ دوم</b> ایمپ پرتاب شود</li>
 *   <li>{@code attackFirstClipSeconds} = مدت {@code eat}</li>
 *   <li>{@code attackSecondClipSeconds} = مدت {@code smash_left}</li>
 * </ul>
 */
public final class ZombieAbilityTiming {

    private static final Map<ZombieType, Float> COOLDOWN_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ACTION_DURATION_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> PROJECTILE_LAUNCH_DELAY_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> FIRST_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> SECOND_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ATTACK_FIRST_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ATTACK_SECOND_CLIP_SECONDS = new EnumMap<>(ZombieType.class);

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

        // Gargantuar: fire سپس cannon_fire. پرتاب ایمپ از شروع کلیپ دوم شمرده می‌شود.
        FIRST_CLIP_SECONDS.put(ZombieType.GARGANTUAR, 0.85f);
        SECOND_CLIP_SECONDS.put(ZombieType.GARGANTUAR, 1.10f);
        ACTION_DURATION_SECONDS.put(ZombieType.GARGANTUAR, 0.85f + 1.10f);
        PROJECTILE_LAUNCH_DELAY_SECONDS.put(ZombieType.GARGANTUAR, 0.10f);

        ATTACK_FIRST_CLIP_SECONDS.put(ZombieType.GARGANTUAR, 0.80f);
        ATTACK_SECOND_CLIP_SECONDS.put(ZombieType.GARGANTUAR, 0.90f);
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

    public static float firstClipSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = FIRST_CLIP_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static float secondClipSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = SECOND_CLIP_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static float attackFirstClipSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = ATTACK_FIRST_CLIP_SECONDS.get(type);
        return value != null ? value : Float.NaN;
    }

    public static float attackSecondClipSeconds(ZombieType type) {
        if (type == null) return Float.NaN;
        Float value = ATTACK_SECOND_CLIP_SECONDS.get(type);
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

    public static void setFirstClipSeconds(ZombieType type, float seconds) {
        if (type != null) FIRST_CLIP_SECONDS.put(type, seconds);
    }

    public static void setSecondClipSeconds(ZombieType type, float seconds) {
        if (type != null) SECOND_CLIP_SECONDS.put(type, seconds);
    }

    public static void setAttackFirstClipSeconds(ZombieType type, float seconds) {
        if (type != null) ATTACK_FIRST_CLIP_SECONDS.put(type, seconds);
    }

    public static void setAttackSecondClipSeconds(ZombieType type, float seconds) {
        if (type != null) ATTACK_SECOND_CLIP_SECONDS.put(type, seconds);
    }
}
