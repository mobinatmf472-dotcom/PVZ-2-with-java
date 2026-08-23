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
        if (gameData == null || self == null || self.getPosition() == null) return;

        int targetRow = self.getRow();
        int targetCol = 2;

        // the imp is launched from the gargantuar's position and flies in an arc
        // (fake z-axis physics, like lobbed projectiles) towards column 2
        // قرارداد مرکز تایل (+50) هم‌راستا با بقیه‌ی اسپاون‌ها حفظ می‌شود — هم مبدأ هم مقصد پرتاب
        Zombie imp = new Zombie(ZombieType.IMP, self.getPosition().x, targetRow * 100f + 50f);
        imp.launchTowards(targetCol * 100f + 50f);

        gameData.spawnZombie(imp);
        // فیکسِ باگ: لحظه‌ی پرتاب، انیمیشنِ کارِ خاصِ Gargantuar (کلیپِ "fire") را برای مدتی که
        // یک‌بار کاملِ آن کلیپ پخش شود رزرو می‌کند — قبلاً هیچ‌جا zombieState به USING_ABILITY
        // تغییر نمی‌کرد
        self.triggerAbilityAnimation(1.0f);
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
