
package com.workshop.models.gameModels.entities.zombies.zombieAbilities;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.CollisionService;

import java.util.ArrayList;

public class DefenceSpin implements ZombieAbility {

    private static final float DETECTION_RANGE = 400f;
    private static final int SPIN_DURATION_TICKS = 15;
    private static final int COOLDOWN_TICKS = 0;

    private final Zombie self;

    private boolean isSpinning = false;
    private int spinStartTick = -1;
    private int lastSpinTick = -9999;

    private Vec2 originalSpeed;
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

    private void startSpin(int currentTick) {
        isSpinning = true;
        spinStartTick = currentTick;

        originalSpeed = new Vec2(self.getSpeed().x, self.getSpeed().y);

        self.setSpeed(new Vec2(self.getSpeed().x * 2, self.getSpeed().y));
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("juggler is spinning."));
    }

    private void deflectProjectiles() {
        for (Projectile projectile : comingProjectiles) {
            if (CollisionService.checkZombieCollisionWithProjectile(projectile, self)) {

                if (projectile.getSpeed().x > 0) {
                    projectile.setSpeed(new Vec2(projectile.getSpeed().x * -1, projectile.getSpeed().y));
                }
            }
        }
    }

    private void stopSpin(int currentTick) {
        isSpinning = false;
        lastSpinTick = currentTick;

        if (originalSpeed != null) {
            self.setSpeed(originalSpeed);
        }
    }

    @Override
    // هر تیک چرخش دفاعی زامبی برای دفع گلوله‌ها را مدیریت می‌کند
    public void update() {
        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

        scanIncomingProjectiles();

        if (!isSpinning) {
            boolean cooldownFinished = currentTick - lastSpinTick >= COOLDOWN_TICKS;
            boolean hasThreat = !comingProjectiles.isEmpty();

            if (cooldownFinished && hasThreat) {
                startSpin(currentTick);
            }
            return;
        }

        deflectProjectiles();

        if (!comingProjectiles.isEmpty()) {
            spinStartTick = currentTick;
        }

        if (currentTick - spinStartTick >= SPIN_DURATION_TICKS) {
            stopSpin(currentTick);
        }
    }
    public boolean isSpinning() {
        return isSpinning;
    }
}
