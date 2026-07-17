package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;

/**
 * یخ‌زدگی گیاه (فصل غارهای یخی) — طبق داک:
 * - یخ‌زدگی ۳ سطح دارد؛ در سطح ۳ گیاه کاملا یخ می‌زند و غیرفعال می‌شود
 * - یخ کامل ۶۰۰ جان دارد و تیر گیاهان به خود یخ می‌خورد
 * - با از بین رفتن یخ (تیر/گیاه آتشین)، یخ‌زدگی کاملا پاک می‌شود و گیاه برمی‌گردد
 */
public class PlantFrozen extends Effect {

    /** طبق داک: در سطح ۳ یخ‌زدگی، گیاه کاملا یخ می‌زند */
    public static final int FULL_FREEZE_LEVEL = 3;

    /** طبق داک: یخ کامل ۶۰۰ جان دارد */
    public static final int ICE_HP = 600;

    /** سطح فعلی یخ‌زدگی (۱ تا ۳) */
    private int level = 0;

    /** جان باقی‌مانده یخ وقتی گیاه کاملا یخ‌زده است */
    private int iceHp = 0;

    public int getLevel() {
        return level;
    }

    public int getIceHp() {
        return iceHp;
    }

    /** آیا گیاه کاملا یخ زده و غیرفعال است؟ */
    public boolean isFullyFrozen() {
        return level >= FULL_FREEZE_LEVEL;
    }

    /** باد یخی یک سطح اضافه می‌کند؛ با رسیدن به سطح ۳، یخ کامل با ۶۰۰ جان ساخته می‌شود */
    public void increaseLevel() {
        if (isFullyFrozen()) return;
        level++;
        if (level >= FULL_FREEZE_LEVEL) {
            iceHp = ICE_HP;
        }
    }

    /** آسیب به یخ (تیر گیاهان یا گرمای گیاه آتشین مجاور)؛ با صفر شدن جان یخ، یخ آب می‌شود */
    public void damageIce(Plant effected, int damage) {
        if (!isFullyFrozen()) return;
        iceHp -= damage;
        if (iceHp <= 0) {
            melt(effected);
        }
    }

    /**
     * آب شدن کامل یخ: یخ‌زدگی از اول شروع می‌شود و گیاه دوباره فعال می‌شود.
     * (داک نگفته بعد از شکستن یخ گیاه بمیرد یا آزاد شود؛ اینجا آزاد می‌شود) // to complete
     */
    public void melt(Plant effected) {
        level = 0;
        iceHp = 0;
        effected.getEffects().remove(this);
        models.gameModels.CurrentGameData.postMessage("The ice on "
                + effected.getPlantType().getPlantName() + " at ("
                + effected.getColumn() + ", " + effected.getRow() + ") melted; the plant is active again!");
    }

    @Override
    public void update(CombatLivings effected) {
        // یخ‌زدگی گیاه با زمان از بین نمی‌رود؛ فقط با تیر خوردن به یخ یا گیاه/تیر آتشین
    }
}
