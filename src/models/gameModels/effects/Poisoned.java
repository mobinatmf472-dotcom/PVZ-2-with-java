package models.gameModels.effects;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

public class Poisoned extends Effect {

    private final int gotPoisonedTick;
    private final int durationTicks=60;      // کل زمانی که زامبی مسموم می‌ماند
    private final int damageAmount;       // مقدار دمیجی که هر بار وارد می‌شود
    private final int damageIntervalTicks=10; // فاصله زمانی بین هر بار دمیج خوردن (مثلا هر ۶۰ فریم)

    private int lastDamageTick;

    public Poisoned(int gotPoisonedTick, int damageAmount) {
        this.gotPoisonedTick = gotPoisonedTick;
        this.damageAmount = damageAmount;
        this.lastDamageTick = gotPoisonedTick;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - (currentTick - gotPoisonedTick)) / 10.0;
        return "poisoned: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;
            int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

            // ۱. بررسی زمان اعمال دمیج دوره‌ای
            if (currentTick - lastDamageTick >= damageIntervalTicks) {
                // اگر متد خاصی برای دمیج دور زدن زره دارید (مثلا true = ignoreArmor) می‌توانید اینجا پاس بدهید
                zombie.takeDamage(damageAmount);
                lastDamageTick = currentTick;
            }

            // ۲. بررسی اتمام کل زمان مسمومیت
            if (currentTick - gotPoisonedTick >= durationTicks) {
                effected.removeEffect(this);
            }
        }
    }
}
