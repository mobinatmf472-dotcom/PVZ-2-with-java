package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

public class Hypnotized extends Effect {

    // پرچمی برای اینکه فقط یک بار سرعت زامبی را برعکس کنیم
    private boolean isApplied = false;

    public Hypnotized() {
        // سازنده خالی - نیازی به زمان یا تیک ورودی ندارد
    }

    @Override
    public void update(CombatLivings effected) {
        // مطمئن می‌شویم که هدف حتماً یک زامبی است
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            // فقط در فریم اولی که افکت اضافه شده این بلوک اجرا می‌شود
            if (!isApplied) {
                // سرعت را به مقدار مثبت تبدیل می‌کنیم تا به سمت راست (سمت زامبی‌ها) برگردد
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = Math.abs(zombie.getSpeed().x);
                }

                // اگر زامبی در حال حمله به گیاهی بوده، هدفش را پاک می‌کنیم تا به حرکتش ادامه دهد
                // فرض می‌کنیم متدی برای نال کردن هدف یا تغییر استیت به حرکت دارید (مثلا resetTarget یا تغییر استیت)
                // zombie.prepareForAttacking(null);

                isApplied = true;
            }
        }
    }
}
