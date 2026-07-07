package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.entities.zombies.Zombie;
import models.gameModels.gameData.GameData; // اضافه کردن ایمپورت برای GameData

public class NormalMovement extends MovementStrategy {

    // استراتژی‌ها باید به عنوان فیلد تعریف شوند تا State (مانند تایمرها و وضعیت‌ها) در طول زمان حفظ شود
    private final ChangeSpeedTemporary changeSpeedTemporary = new ChangeSpeedTemporary();
    private final FlyingMovement flyingMovement = new FlyingMovement();
    private final LaneChangingMovement laneChangingMovement = new LaneChangingMovement();

    // برای آپدیت کردن وضعیت داخلی تمامی استراتژی‌ها قبل از اعمال حرکت
    public void updateStrategies(Zombie zombie, GameData gameData) {
        changeSpeedTemporary.update(zombie, gameData);
        flyingMovement.update(zombie, gameData);
        laneChangingMovement.update(zombie, gameData);
    }

    @Override
    public void applyMovement(Zombie zombie) {
        // اعمال ترتیب‌دار تغییرات سرعت و موقعیت
        changeSpeedTemporary.applyMovement(zombie);
        flyingMovement.applyMovement(zombie);
        laneChangingMovement.applyMovement(zombie);
    }

    // از آنجایی که استراتژی‌ها نیاز به GameData دارند، ورودی متد را تکمیل کردم
    public void update(int delta, Zombie zombie, GameData gameData) {
        // ۱. ابتدا وضعیت تمام استراتژی‌ها را با دیتاهای جدید بازی به‌روزرسانی می‌کنیم
        updateStrategies(zombie, gameData);

        // ۲. سپس تغییرات سرعت حاصل از استراتژی‌ها را روی زامبی اعمال می‌کنیم
        applyMovement(zombie);

        // ۳. در نهایت بر اساس سرعت نهایی، پوزیشن زامبی را تغییر می‌دهیم
        if (zombie.getSpeed() != null && zombie.getPosition() != null) {
            zombie.getPosition().setX(zombie.getPosition().getX() + 0.1 * zombie.getSpeed().getX());
            zombie.getPosition().setY(zombie.getPosition().getY() + 0.1 * zombie.getSpeed().getY());
        }
    }
}