
package com.workshop.models.gameModels.entities.zombies.zombieAbilities;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.CollisionService;

import java.util.ArrayList;
import com.badlogic.gdx.math.Vector2;

public class DefenceSpin implements ZombieAbility {

    private static final float DETECTION_RANGE = 400f;
    private static final float SPIN_DURATION_SECONDS = 1.5f;
    private static final float COOLDOWN_SECONDS = 0f;

    private final Zombie self;

    private boolean isSpinning = false;
    private float spinStartSeconds = -1;
    private float lastSpinSeconds = -9999;

    private Vector2 originalSpeed;
    private final ArrayList<Projectile> comingProjectiles;

    public DefenceSpin(Zombie self) {
        this.self = self;
        this.comingProjectiles = new ArrayList<>();
    }

    private void scanIncomingProjectiles() {
        comingProjectiles.clear();

        for (Entity entity : GeneralApp.getCurrentGameData().getCurrentLivingThings()) {
            if (!(entity instanceof PlantProjectile)) continue;

            Projectile projectile = (Projectile) entity;

            float dx = self.getPosition().x - projectile.getPosition().x;
            float dy = Math.abs(self.getPosition().y - projectile.getPosition().y);

            if (!projectile.isLobbed() && projectile.getRow() == self.getRow()
                    && dx >= 0 && dx <= DETECTION_RANGE && projectile.getSpeed().x > 0) {
                comingProjectiles.add(projectile);
            }
        }
    }

    private void startSpin(float currentSeconds) {
        isSpinning = true;
        spinStartSeconds = currentSeconds;

        originalSpeed = new Vector2(self.getSpeed().x, self.getSpeed().y);

        self.setSpeed(new Vector2(self.getSpeed().x * 2, self.getSpeed().y));
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("juggler is spinning."));
    }

    private void deflectProjectiles() {
        for (Projectile projectile : comingProjectiles) {
            if (CollisionService.checkZombieCollisionWithProjectile(projectile, self)) {

                if (projectile.getSpeed().x > 0) {
                    projectile.setSpeed(new Vector2(projectile.getSpeed().x * -1, projectile.getSpeed().y));
                    if (projectile instanceof PlantProjectile) {
                        ((PlantProjectile) projectile).setReflected(true);
                    }
                }
            }
        }
    }

    private void stopSpin(float currentSeconds) {
        isSpinning = false;
        lastSpinSeconds = currentSeconds;

        if (originalSpeed != null) {
            self.setSpeed(originalSpeed);
        }
    }

    @Override
    // هر فریم چرخش دفاعی زامبی برای دفع گلوله‌ها را مدیریت می‌کند
    public void update(float delta) {
        float currentSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

        scanIncomingProjectiles();

        if (!isSpinning) {
            boolean cooldownFinished = currentSeconds - lastSpinSeconds >= COOLDOWN_SECONDS;
            boolean hasThreat = !comingProjectiles.isEmpty();

            if (cooldownFinished && hasThreat) {
                startSpin(currentSeconds);
            }
            return;
        }

        deflectProjectiles();

        if (!comingProjectiles.isEmpty()) {
            spinStartSeconds = currentSeconds;
        }

        if (currentSeconds - spinStartSeconds >= SPIN_DURATION_SECONDS) {
            stopSpin(currentSeconds);
        }
    }
    public boolean isSpinning() {
        return isSpinning;
    }
}
