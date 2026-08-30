package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.ZombieType;

public class BarrelRoll implements ZombieAbility {

    private final Zombie self;
    private boolean impsReleased = false;

    public BarrelRoll(Zombie self) {
        this.self = self;
    }

    @Override
    public void update(float delta) {
        if (impsReleased || self == null) return;
        if (self.didDropBarrelAsObstacle()) return;
        if (!self.getArmors().contains(ArmorType.BARREL)) {
            impsReleased = true;
            releaseImps(self.getRow(), self.getColumn());
        }
    }

    public static void releaseImps(int row, int col) {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        int firstRow;
        int secondRow;
        if (row <= 0) {
            firstRow = 0;
            secondRow = Math.min(1, Game.ROWS - 1);
        } else if (row >= Game.ROWS - 1) {
            firstRow = Game.ROWS - 1;
            secondRow = Game.ROWS - 2;
        } else {
            firstRow = row - 1;
            secondRow = row + 1;
        }

        spawnImp(gameData, firstRow, col);
        if (secondRow != firstRow) {
            spawnImp(gameData, secondRow, col);
        }
        CurrentGameData.postMessage(String.format(
                "The barrel broke! Two imps appeared at columns %d in rows %d and %d",
                col, firstRow, secondRow));
    }

    private static void spawnImp(CurrentGameData gameData, int row, int col) {
        float x = col * 100f + 50f;
        float y = row * 100f + 50f;
        Zombie imp = new Zombie(ZombieType.IMP, x, y);
        gameData.spawnZombie(imp);
    }
}
