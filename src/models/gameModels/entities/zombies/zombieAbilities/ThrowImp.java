package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;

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
        if (gameData == null) return;

        int targetCol = 2;
        int targetRow = self.getRow();

        Zombie imp = new Zombie();
        // set fields

        imp.setRow(targetRow);
        if (imp.getPosition() != null) {
            imp.getPosition().setX(targetCol);
            imp.getPosition().setY(targetRow);
        }

        if (gameData.getCurrentLivingThings() != null) {
            gameData.getCurrentLivingThings().add(imp);
        }// به لیست زامبی ها اضافش نمیکنیم؟؟؟ زامبی تایلش رو روی این ست نمیکینم؟
    }

    @Override
    public void update() {
        if (hasThrownImp) {
            return;
        }

        if (self.getHp() <= (maxHp / 2)) {
            throwImp();
            hasThrownImp = true;
        }
    }
}
