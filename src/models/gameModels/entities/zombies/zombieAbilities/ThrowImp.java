package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;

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
        int targetCol = 2; // doc: the imp is thrown to the 3rd column from the LEFT of its row

        // کانستراکتور Zombie خودش position را بر اساس row/col ست می‌کند
        // موقعیت پیکسلی به کانستراکتور داده می‌شود (x = col*100, y = row*100)
        Zombie imp = new Zombie(ZombieType.IMP, targetCol * 100f, targetRow * 100f);

        // 🌟 ورود ایمپ به بازی فقط با یک متد؛ ثبت در همه لیست‌ها + تایل خودکار است
        gameData.spawnZombie(imp);
    }

    @Override
    public void update() {
        if (hasThrownImp) {
            return;
        }

        // وقتی جان گارگانتوا به نصف رسید، ایمپ پرت می‌شود
        if (self.getHp() <= (maxHp / 2)) {
            throwImp();
            hasThrownImp = true;
        }
    }
}
