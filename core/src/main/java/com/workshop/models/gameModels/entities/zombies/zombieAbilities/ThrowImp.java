package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class ThrowImp implements ZombieAbility {

    private final Zombie self;
    private final int maxHp;
    private boolean hasThrownImp = false;

    public ThrowImp(Zombie self) {
        this.self = self;
        this.maxHp = self.getFirstHp();
    }

    private void throwImp() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || self == null) return;

        int targetRow = self.getRow();
        int targetCol = 2;

        Zombie imp = new Zombie(ZombieType.IMP, targetCol * 100f, targetRow * 100f);

        gameData.spawnZombie(imp);
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("zombie threw imp"));
    }

    @Override
    public void update(float delta) {
        if (hasThrownImp) {
            return;
        }

        if (self.getHp() <= (maxHp / 2)) {
            throwImp();
            hasThrownImp = true;
        }
    }
}
