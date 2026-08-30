
package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class DefenceSpin implements ZombieAbility {

    private static final float DETECTION_RANGE = 400f;
    private static final float SPIN_DURATION_SECONDS = 1.5f;
    private static final float SPIN_ANIMATION_SECONDS = 0.4f;

    private final Zombie self;
    private boolean isSpinning = false;
    private float spinStartSeconds = -1;
    private Vector2 originalSpeed;
    private final ArrayList<Projectile> comingProjectiles = new ArrayList<>();

    public DefenceSpin(Zombie self) {
        this.self = self;
    }

    public static boolean canReflect(PlantProjectile projectile) {
        if (projectile == null || projectile.isDestroyed() || projectile.isImpacting()) return false;
        if (projectile.isLobbed() || projectile.isReflected()) return false;
        PlantProjectileType type = projectile.getType();
        return type != PlantProjectileType.FUME && type != PlantProjectileType.GRAPE;
    }

    public static void reflectProjectile(PlantProjectile projectile) {
        if (projectile == null || projectile.getSpeed() == null) return;
        if (projectile.getSpeed().x > 0) {
            projectile.setSpeed(new Vector2(-Math.abs(projectile.getSpeed().x), projectile.getSpeed().y));
        }
        projectile.setReflected(true);
    }

    private void scanIncomingProjectiles() {
        comingProjectiles.clear();
        if (self.getPosition() == null) return;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || gameData.getProjectiles() == null) return;

        List<Projectile> projectiles = gameData.getProjectiles();
        for (Projectile projectile : projectiles) {
            if (!(projectile instanceof PlantProjectile plantProj)) continue;
            if (!canReflect(plantProj) || plantProj.getPosition() == null || plantProj.getSpeed() == null) continue;
            if (plantProj.getRow() != self.getRow()) continue;
            if (plantProj.getSpeed().x <= 0) continue;
            float dx = self.getPosition().x - plantProj.getPosition().x;
            if (dx >= 0 && dx <= DETECTION_RANGE) comingProjectiles.add(plantProj);
        }
    }

    public void beginSpin() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        float now = gameData != null ? gameData.getElapsedTime() : 0f;
        startSpin(now);
    }

    private void startSpin(float currentSeconds) {
        if (!isSpinning) {
            isSpinning = true;
            if (self.getSpeed() != null) {
                originalSpeed = new Vector2(self.getSpeed().x, self.getSpeed().y);
                self.setSpeed(new Vector2(self.getSpeed().x * 2f, self.getSpeed().y));
            }
            CurrentGameData.postMessage("juggler is spinning.");
        }
        spinStartSeconds = currentSeconds;
        self.triggerAbilityAnimation(SPIN_ANIMATION_SECONDS);
    }

    private void stopSpin() {
        isSpinning = false;
        if (originalSpeed != null && self.getSpeed() != null) {
            self.setSpeed(new Vector2(originalSpeed.x, originalSpeed.y));
        }
        originalSpeed = null;
    }

    @Override
    public void update(float delta) {
        if (self.isDeadOrDying() || self.getPosition() == null) {
            if (isSpinning) stopSpin();
            return;
        }
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;
        float currentSeconds = gameData.getElapsedTime();

        scanIncomingProjectiles();
        if (!comingProjectiles.isEmpty()) startSpin(currentSeconds);

        if (!isSpinning) return;
        self.triggerAbilityAnimation(SPIN_ANIMATION_SECONDS);
        if (currentSeconds - spinStartSeconds >= SPIN_DURATION_SECONDS) stopSpin();
    }

    public boolean isSpinning() {
        return isSpinning;
    }
}
