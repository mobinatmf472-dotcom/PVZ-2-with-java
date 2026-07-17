package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

// افکت یخ‌زدگی زمان‌دار: زامبی برای مدت مشخصی کاملا متوقف می‌شود
public class ZombieFrozen extends Effect {

    public static final int DEFAULT_DURATION_TICKS = 40; // ۴ ثانیه

    private final int durationTicks;
    private int elapsedTicks = 0;

    private float originalSpeedX;
    private boolean isApplied = false;

    public ZombieFrozen() {
        this(DEFAULT_DURATION_TICKS);
    }

    // ارتقاهایی مثل Freeze Time +2s از این سازنده استفاده می‌کنند
    public ZombieFrozen(int durationTicks) {
        this.durationTicks = durationTicks;
    }

    // پایان فوری افکت (سرعت در آپدیت بعدی برمی‌گردد)
    public void expireNow() {
        this.elapsedTicks = durationTicks;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - elapsedTicks) / 10.0;
        return "frozen: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (!(effected instanceof Zombie)) return;
        Zombie zombie = (Zombie) effected;

        // فقط در اولین تیک: توقف کامل زامبی
        if (!isApplied) {
            if (zombie.getSpeed() != null) {
                originalSpeedX = zombie.getSpeed().x;
                zombie.getSpeed().x = 0;
            }
            isApplied = true;
        }

        elapsedTicks++;
        if (elapsedTicks >= durationTicks) {
            // پایان یخ‌زدگی: برگشت سرعت و حذف افکت
            if (zombie.getSpeed() != null) {
                zombie.getSpeed().x = originalSpeedX;
            }
            models.gameModels.CurrentGameData.postMessage("The ice around the "
                    + zombie.getType().getZombieName() + " zombie at ("
                    + zombie.getColumn() + ", " + zombie.getRow() + ") melted; it can move again!");
            effected.removeEffect(this);
        }
    }
}
