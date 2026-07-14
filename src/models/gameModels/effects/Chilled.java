package models.gameModels.effects;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

// افکت سرمازدگی زمان‌دار: سرعت زامبی برای مدت مشخصی نصف می‌شود
public class Chilled extends Effect {

    public static final int DEFAULT_DURATION_TICKS = 50; // ۵ ثانیه

    private final int gotChilled;
    private final int durationTicks;

    private float originalSpeedX;
    private boolean isApplied = false;
    private boolean forceExpire = false;

    public Chilled(int gotChilled) {
        this(gotChilled, DEFAULT_DURATION_TICKS);
    }

    // ارتقاهایی مثل Chill Time +2s از این سازنده استفاده می‌کنند
    public Chilled(int gotChilled, int durationTicks) {
        this.gotChilled = gotChilled;
        this.durationTicks = durationTicks;
    }

    // پایان فوری افکت (وقتی زامبی با آتش گرم می‌شود)
    public void expireNow() {
        this.forceExpire = true;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - (currentTick - gotChilled)) / 10.0;
        return "chilled: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            // فقط در اولین تیک: نصف کردن سرعت
            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    originalSpeedX = zombie.getSpeed().x;
                    zombie.getSpeed().x = originalSpeedX / 2f;
                }
                isApplied = true;
            }

            if (forceExpire || CurrentGameData.getCurrentGameData().getElapsedTick() - gotChilled >= durationTicks) {
                // پایان سرمازدگی: برگشت سرعت و حذف افکت
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                effected.removeEffect(this);
            }
        }
    }
}
