package models.gameModels.effects;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

public class Butter extends Effect {

    private final int gotButteredTick;
    private static final int durationTicks=20;

    private float originalSpeedX;
    private boolean isApplied = false;

    public Butter(int gotButteredTick) {
        this.gotButteredTick = gotButteredTick;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - (currentTick - gotButteredTick)) / 10.0;
        return "butter: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            // فقط در فریم اولی که افکت اضافه شده اجرا می‌شود
            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    // ذخیره سرعت فعلی زامبی
                    this.originalSpeedX = zombie.getSpeed().x;
                    // توقف کامل زامبی
                    zombie.getSpeed().x = 0;
                }
                isApplied = true;
            }

            // چک کردن اینکه آیا زمان افکت تمام شده است یا خیر
            if (CurrentGameData.getCurrentGameData().getElapsedTick() - gotButteredTick >= durationTicks) {
                // برگرداندن سرعت به حالت اولیه
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                // حذف افکت از روی زامبی
                effected.removeEffect(this);
            }
        }
    }
}
