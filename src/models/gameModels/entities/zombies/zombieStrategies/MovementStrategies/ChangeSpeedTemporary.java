package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.DefenceSpin;
import models.gameModels.enums.EffectType;
import models.gameModels.enums.ZombieState;
import models.gameModels.enums.ZombieType;


public class ChangeSpeedTemporary extends MovementStrategy {

    // متغیرهای منطق داخلی زامبی‌ها (کد شما)
    private int coolDown = 0;

    // متغیرهای تأثیرات خارجی (مثل کند شدن توسط Snow Pea یا یخ زدن)
    private double speedMultiplier = 1.0;
    private int effectDurationTicks = 0;
    private int currentTick = 0;

    private static final double DEFAULT_SPEED_X = 50.0;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        // ۱. مدیریت تایمرهای خارجی (رفع اثر کندی بعد از گذشت زمان)
        if (effectDurationTicks > 0) {
            currentTick++;
            if (currentTick >= effectDurationTicks) {
                resetModifier();
            }
        }

        // ۲. مدیریت تایمرهای داخلی زامبی‌ها (آپدیت coolDown برای oldZombie)
        if (zombie.getType().equals("oldZombie")) {
            if (zombie.getArmors().getFirst() != null && !zombie.getArmors().isEmpty()) {
                coolDown = 10;
            } else if (coolDown > 0) {
                coolDown--;
            }
        }
    }

    @Override
    public void applyMovement(Zombie zombie) {
        double currentBaseSpeed = DEFAULT_SPEED_X;

        // ۱. تعیین سرعت پایه بر اساس ذات و وضعیت داخلی خود زامبی (منطق شما)
        switch (zombie.getType()) {
            case ZombieType.ALLSTAR -> {
                if (!zombie.isHasEatenPlant()) {
                    currentBaseSpeed = 200; // max speed magnitude
                } else {
                    currentBaseSpeed = 50;
                }
            }

            case ZombieType.NEWS_PAPER -> {
                if (zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                    currentBaseSpeed = 50;
                } else {
                    if (coolDown <= 0) {
                        currentBaseSpeed = 150;
                    } else {
                        currentBaseSpeed = 50; // در طول ۱۰ تیک تأخیر همچنان کند است
                    }
                }
            }

            case ZombieType.JUGGLER -> {
                if (!zombie.getAbilities().isEmpty() && !((DefenceSpin)zombie.getAbilities().getFirst()).isSpinning()){
                    currentBaseSpeed = 50;
                }
            }

            default -> {
                if (zombie.getSpeed() != null) {
                    currentBaseSpeed = Math.abs(zombie.getSpeed().x) > 0 ? zombie.getSpeed().x : DEFAULT_SPEED_X;
                }
            }
        }

        // ۲. محاسبه ضریب‌های خارجی (مثل فریز بودن)
        if (zombie.hasEffect(EffectType.FROZEN)) {
            speedMultiplier = 0.0; // توقف کامل
        } else if (speedMultiplier == 0.0 && effectDurationTicks == 0) {
            speedMultiplier = 1.0; // بازگشت به حالت عادی پس از اتمام فریز
        }

        // ۳. اعمال سرعت نهایی (سرعت پایه × ضریب خارجی)
        zombie.getSpeed().x =((float) (currentBaseSpeed * speedMultiplier));
    }

    // متدی برای اعمال تأثیرات خارجی (از سمت کلاس‌های PlantProjectile فراخوانی می‌شود)
    public void applyModifier(double multiplier, int durationTicks) {
        this.speedMultiplier = multiplier;
        this.effectDurationTicks = durationTicks;
        this.currentTick = 0;
    }

    private void resetModifier() {
        this.speedMultiplier = 1.0;
        this.effectDurationTicks = 0;
        this.currentTick = 0;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }
}
