package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
public class NormalMovement extends MovementStrategy {

    // استراتژی‌ها باید به عنوان فیلد تعریف شوند تا State (مانند تایمرها و وضعیت‌ها) در طول زمان حفظ شود
    private final ChangeSpeedTemporary changeSpeedTemporary = new ChangeSpeedTemporary();
    private final FlyingMovement flyingMovement = new FlyingMovement();
   // private final LaneChangingMovement laneChangingMovement = new LaneChangingMovement();

    // برای آپدیت کردن وضعیت داخلی تمامی استراتژی‌ها قبل از اعمال حرکت
    /** Access to the flying sub-strategy (used to know if a Dodo/Prospector is airborne). */
    public FlyingMovement getFlyingMovement() {
        return flyingMovement;
    }

    public void updateStrategies(Zombie zombie, CurrentGameData gameData) {
        changeSpeedTemporary.update(zombie, gameData);
        flyingMovement.update(zombie, gameData);
       // laneChangingMovement.update(zombie, gameData);
    }

    @Override
    public void applyMovement(Zombie zombie) {
        // اعمال ترتیب‌دار تغییرات سرعت و موقعیت
        changeSpeedTemporary.applyMovement(zombie);
        flyingMovement.applyMovement(zombie);
       // laneChangingMovement.applyMovement(zombie);
    }

    // از آنجایی که استراتژی‌ها نیاز به GameData دارند، ورودی متد را تکمیل کردم
    public void update(int delta, Zombie zombie, CurrentGameData gameData) {
        // ۱. ابتدا وضعیت تمام استراتژی‌ها را با دیتاهای جدید بازی به‌روزرسانی می‌کنیم
        updateStrategies(zombie, gameData);

        // ۲. سپس تغییرات سرعت حاصل از استراتژی‌ها را روی زامبی اعمال می‌کنیم
        applyMovement(zombie);

        // ۳. در نهایت بر اساس سرعت نهایی، پوزیشن زامبی را تغییر می‌دهیم
        if (zombie.getSpeed() != null && zombie.getPosition() != null) {
            zombie.getPosition().x = (float) (zombie.getPosition().x + 0.1 * zombie.getSpeed().x);
            zombie.getPosition().y = (float) (zombie.getPosition().y + 0.1 * zombie.getSpeed().y);
        }
    }
}
