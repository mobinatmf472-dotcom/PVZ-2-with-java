package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;

public class PeashooterZombieAbility implements ZombieAbility {
    private float coolDownSeconds = 1.5f;
    private float currentSeconds = 0;
    private Zombie zombie;

    public PeashooterZombieAbility(Zombie zombie) {
        this.zombie = zombie;
    }

    @Override
    public void update(float delta) {
        if (zombie == null || zombie.getHp() <= 0) return;

        if (hasPlantsAhead()) {
            currentSeconds += delta;
            if (currentSeconds >= coolDownSeconds) {
                currentSeconds = 0;
                shoot();
            }
        } else {
            currentSeconds = 0;
        }
    }

    private boolean hasPlantsAhead() {
        int row = zombie.getRow();
        int col = zombie.getColumn();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;

        Tile[][] gamePlay = gameData.getGamePlay();
        for (int colIndex = 0; colIndex < col; colIndex++) {
            Tile tile = gamePlay[row][colIndex];
            if (tile != null && !tile.getPlants().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void shoot() {
        Tile tile = zombie.getTile();
        if (tile == null) return;

        com.workshop.models.gameModels.CurrentGameData.postMessage(
                String.format(zombie.getType() + " shot a pea forward!"));

        // برای سفارشی‌کردن نقطه‌ی پرتاب این زامبی خاص، به‌جای DEFAULT_THROW_OFFSET یک Vector2 دلخواه بدهید
        ZombieProjectile pea = new ZombieProjectile(zombie, 40, false, null, ZombieProjectile.DEFAULT_THROW_OFFSET);
        CurrentGameData.getCurrentGameData().getProjectiles().add(pea);
    }
}
