package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.ZombieAbilityTiming;
import com.workshop.models.gameModels.enums.ZombieType;

public class Kill implements AttackStrategy {
    public static final String CLIP_EAT = "eat";
    public static final String CLIP_SMASH = "smash_left";

    private static final float DEFAULT_EAT_SECONDS = 0.80f;
    private static final float DEFAULT_SMASH_SECONDS = 0.90f;

    private float eatSeconds;
    private float smashSeconds;
    private float elapsedSeconds = 0f;

    // animationTicks arrives in legacy ticks at the call sites; stored as seconds
    public Kill(int animationTicks) {
        float totalSeconds = animationTicks / 10f;
        this.eatSeconds = DEFAULT_EAT_SECONDS;
        this.smashSeconds = Math.max(0.1f, totalSeconds - this.eatSeconds);
        applyGargantuarTiming();
    }

    private void applyGargantuarTiming() {
        float eat = ZombieAbilityTiming.attackFirstClipSeconds(ZombieType.GARGANTUAR);
        if (!Float.isNaN(eat) && eat > 0f) this.eatSeconds = eat;
        float smash = ZombieAbilityTiming.attackSecondClipSeconds(ZombieType.GARGANTUAR);
        if (!Float.isNaN(smash) && smash > 0f) this.smashSeconds = smash;
    }

    public Kill withClipDurations(float eatSeconds, float smashSeconds) {
        if (!Float.isNaN(eatSeconds) && eatSeconds > 0f) this.eatSeconds = eatSeconds;
        if (!Float.isNaN(smashSeconds) && smashSeconds > 0f) this.smashSeconds = smashSeconds;
        return this;
    }

    @Override
    public String getCurrentAnimClipName() {
        return elapsedSeconds < eatSeconds ? CLIP_EAT : CLIP_SMASH;
    }

    @Override
    // حمله‌ای که گیاه را فوری نابود می‌کند اجرا می‌کند (کولداون بر اساس ثانیه و delta)
    public void attack(CombatLivings target, float deltaSeconds) {
        if (target == null || target.getHp() <= 0) {
            elapsedSeconds = 0f;
            return;
        }

        elapsedSeconds += deltaSeconds;

        // گیاه بعد از پخش کامل eat و بعد smash_left از بین می‌رود تا هر دو کلیپ دیده شوند
        if (elapsedSeconds >= eatSeconds + smashSeconds) {
            if (target instanceof Zombie) {
                ((Zombie) target).takeDamage(target.getHp());
            }
            else if (target instanceof Plant) {
                Plant plant = (Plant) target;
                com.workshop.models.gameModels.CurrentGameData.postMessage("A zombie killed "
                        + plant.getPlantType().getPlantName()
                        + " at (" + plant.getColumn() + ", " + plant.getRow() + ")!");
                plant.die();
            }

            elapsedSeconds = 0f;
        }
    }

    public float getAnimationSeconds() { return eatSeconds + smashSeconds; }
    public void setAnimationSeconds(float animationSeconds) {
        if (animationSeconds <= eatSeconds) {
            this.smashSeconds = Math.max(0.1f, animationSeconds);
        } else {
            this.smashSeconds = animationSeconds - eatSeconds;
        }
    }
}
