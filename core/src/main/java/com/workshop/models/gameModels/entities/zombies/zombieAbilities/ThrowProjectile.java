package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;

public class ThrowProjectile implements ZombieAbility {

    private static final float DEFAULT_COOLDOWN_SECONDS = 5.0f;
    private static final float DEFAULT_ACTION_DURATION_SECONDS = 1.0f;
    private static final int DAMAGE = 20;
    private static final int RANGE_TILES = 6;

    private static final Map<ZombieType, Vector2> DEFAULT_THROW_OFFSETS = new HashMap<>();
    static {
        DEFAULT_THROW_OFFSETS.put(ZombieType.HUNTER, new Vector2(-143.0f, 52.0f));
        DEFAULT_THROW_OFFSETS.put(ZombieType.OCTOPUS, new Vector2(-85.0f, 235.0f));
    }

    public static Vector2 getThrowOffsetForZombie(ZombieType zombieType) {
        return DEFAULT_THROW_OFFSETS.getOrDefault(zombieType, ZombieProjectile.DEFAULT_THROW_OFFSET);
    }

    private final Zombie self;
    private float cooldownSeconds = DEFAULT_COOLDOWN_SECONDS;
    private float actionDurationSeconds = DEFAULT_ACTION_DURATION_SECONDS;
    // مثل ShootAction.projectileLaunchDelaySeconds: چند ثانیه بعد از شروع انیمیشن پرتابه واقعاً پرتاب شود.
    // مقدار منفی یعنی هنوز سفارشی نشده و پرتابه از همان شروع انیمیشن پرتاب می‌شود.
    private float projectileLaunchDelaySeconds = -1f;
    private float lastThrowSeconds;

    private boolean isCasting = false;
    private boolean hasThrownThisCast = false;
    private float castElapsedSeconds = 0f;
    private final ArrayList<Plant> lockedTargets = new ArrayList<>();

    private final Vector2 throwOffset;

    public ThrowProjectile(Zombie self) {
        this(self, null);
    }

    public ThrowProjectile(Zombie self, Vector2 throwOffset) {
        this.self = self;
        this.throwOffset = throwOffset;
        applyTypeTiming();
        this.lastThrowSeconds = -this.cooldownSeconds;
    }

    public ThrowProjectile withProjectileLaunchDelay(float launchDelaySeconds) {
        this.projectileLaunchDelaySeconds = launchDelaySeconds;
        return this;
    }

    private void applyTypeTiming() {
        if (self == null) return;
        float mappedCooldown = ZombieAbilityTiming.cooldownSeconds(self.getType());
        if (!Float.isNaN(mappedCooldown) && mappedCooldown > 0f) {
            this.cooldownSeconds = mappedCooldown;
        }
        float mappedDuration = ZombieAbilityTiming.actionDurationSeconds(self.getType());
        if (!Float.isNaN(mappedDuration) && mappedDuration > 0f) {
            this.actionDurationSeconds = mappedDuration;
        }
        float mappedLaunchDelay = ZombieAbilityTiming.projectileLaunchDelaySeconds(self.getType());
        if (!Float.isNaN(mappedLaunchDelay) && mappedLaunchDelay >= 0f) {
            this.projectileLaunchDelaySeconds = mappedLaunchDelay;
        }
    }

    @Override
    public void configureTiming(float actionDurationSeconds, float cooldownSeconds) {
        if (!Float.isNaN(actionDurationSeconds) && actionDurationSeconds > 0f) {
            this.actionDurationSeconds = actionDurationSeconds;
        }
        if (!Float.isNaN(cooldownSeconds) && cooldownSeconds > 0f) {
            this.cooldownSeconds = cooldownSeconds;
            if (!isCasting) this.lastThrowSeconds = -this.cooldownSeconds;
        }
    }

    private float getProjectileLaunchDelaySeconds() {
        return projectileLaunchDelaySeconds >= 0f ? projectileLaunchDelaySeconds : 0f;
    }

    private boolean isHunter() {
        return self != null && self.getType() == ZombieType.HUNTER;
    }

    private boolean isOctopus() {
        return self != null && self.getType() == ZombieType.OCTOPUS;
    }

    private ArrayList<Plant> findHunterTargets() {
        ArrayList<Plant> targets = new ArrayList<>();
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || self == null) return targets;

        Plant nearest = null;
        for (Plant plant : gameData.getPlants()) {
            if (!isPlantInThrowRange(plant)) continue;
            if (plant.isFullyFrozen()) continue;
            if (nearest == null || plant.getPosition().x > nearest.getPosition().x) {
                nearest = plant;
            }
        }
        if (nearest != null) targets.add(nearest);
        return targets;
    }

    private Plant findOctopusTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || self == null) return null;

        ArrayList<Plant> candidates = new ArrayList<>();
        for (Plant plant : gameData.getPlants()) {
            if (!isPlantInThrowRange(plant)) continue;
            if (plant.isOctopused()) continue;
            candidates.add(plant);
        }
        if (candidates.isEmpty()) return null;
        return candidates.get((int) (Math.random() * candidates.size()));
    }

    private boolean isPlantInThrowRange(Plant plant) {
        if (plant == null || plant.getHp() <= 0) return false;
        if (plant.getRow() != self.getRow()) return false;
        if (plant.getPosition() == null || self.getPosition() == null) return false;
        float dx = self.getPosition().x - plant.getPosition().x;
        return dx >= 0 && dx <= RANGE_TILES * 100;
    }

    private boolean isStillValidThrowTarget(Plant plant) {
        if (!isPlantInThrowRange(plant)) return false;
        if (isHunter() && plant.isFullyFrozen()) return false;
        if (isOctopus() && plant.isOctopused()) return false;
        return true;
    }

    private void throwAt(Plant target) {
        if (target == null) return;
        boolean lobbed = isOctopus();
        ZombieProjectileType type = isHunter() ? ZombieProjectileType.ICE : ZombieProjectileType.OCTOPUS;

        Vector2 offsetToUse = throwOffset != null ? throwOffset
                : getThrowOffsetForZombie(self != null ? self.getType() : null);
        ZombieProjectile projectile = new ZombieProjectile(self, DAMAGE, lobbed, type, offsetToUse);

        if (lobbed && target.getPosition() != null) {
            projectile.setTargetX(target.getPosition().x);
            projectile.setTargetY(target.getPosition().y);
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(
                String.format("zombie"+ self.getClass()+ "shot projectile"));
    }

    private boolean startCastIfReady(float currentSeconds) {
        lockedTargets.clear();
        if (isOctopus()) {
            Plant target = findOctopusTarget();
            if (target == null) return false;
            lockedTargets.add(target);
        } else {
            lockedTargets.addAll(findHunterTargets());
            if (lockedTargets.isEmpty()) return false;
        }

        isCasting = true;
        hasThrownThisCast = false;
        castElapsedSeconds = 0f;
        lastThrowSeconds = currentSeconds;
        self.triggerAbilityAnimation(actionDurationSeconds);
        return true;
    }

    @Override
    public void update(float delta) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || self == null) return;

        float currentSeconds = gameData.getElapsedTime();

        if (isCasting) {
            castElapsedSeconds += delta;
            if (!hasThrownThisCast && castElapsedSeconds >= getProjectileLaunchDelaySeconds()) {
                if (isHunter()) {
                    lockedTargets.clear();
                    lockedTargets.addAll(findHunterTargets());
                }
                for (Plant target : lockedTargets) {
                    if (isStillValidThrowTarget(target)) throwAt(target);
                }
                hasThrownThisCast = true;
            }
            if (castElapsedSeconds >= actionDurationSeconds) {
                isCasting = false;
                hasThrownThisCast = false;
                castElapsedSeconds = 0f;
                lockedTargets.clear();
            }
            return;
        }

        if (currentSeconds - lastThrowSeconds < cooldownSeconds) return;
        startCastIfReady(currentSeconds);
    }
}
