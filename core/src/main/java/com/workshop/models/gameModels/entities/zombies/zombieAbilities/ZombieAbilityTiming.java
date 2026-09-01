package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.enums.ZombieType;

import java.util.EnumMap;
import java.util.Map;

public final class ZombieAbilityTiming {

    private static final Map<ZombieType, Float> COOLDOWN_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ACTION_DURATION_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> PROJECTILE_LAUNCH_DELAY_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> FIRST_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> SECOND_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ATTACK_FIRST_CLIP_SECONDS = new EnumMap<>(ZombieType.class);
    private static final Map<ZombieType, Float> ATTACK_SECOND_CLIP_SECONDS = new EnumMap<>(ZombieType.class);

    static {

        COOLDOWN_SECONDS.put(ZombieType.HUNTER, 10.0f);
        COOLDOWN_SECONDS.put(ZombieType.OCTOPUS, 15.0f);

        ACTION_DURATION_SECONDS.put(ZombieType.HUNTER, 2.10f);
        ACTION_DURATION_SECONDS.put(ZombieType.OCTOPUS, 3.0f);

        PROJECTILE_LAUNCH_DELAY_SECONDS.put(ZombieType.HUNTER, 0.83f);
        PROJECTILE_LAUNCH_DELAY_SECONDS.put(ZombieType.OCTOPUS, 1.2f);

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

}
