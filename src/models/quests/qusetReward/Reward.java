package models.quests.qusetReward;

import models.Player;

/**
 * ساختار فنی پاداش‌ها (Reward Logic) طبق داک:
 * Currency / Unlockable / Inventory
 */
public interface Reward {
    /** اعمال پاداش روی پروفایل بازیکن؛ پیام نتیجه را برمی‌گرداند */
    String applyReward(Player player);

    /** توضیح کوتاه پاداش برای نمایش در travel log */
    String describe();
}
