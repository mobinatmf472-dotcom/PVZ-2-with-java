package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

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
        if (!self.getArmors().contains(ArmorType.BARREL)) {
            impsReleased = true;
            releaseImps(self.getRow(), self.getColumn());
        }
    }

    public static void releaseImps(int row, int col) {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;
        for (int index = 0; index < 2; index++) {
            Zombie imp = new Zombie(ZombieType.IMP, col * 100f, row * 100f);
            gameData.spawnZombie(imp);
        }
        com.workshop.models.gameModels.CurrentGameData
                .postMessage(String.format("The barrel broke! Two imps appeared at (%d, %d)", col, row));
    }
}
