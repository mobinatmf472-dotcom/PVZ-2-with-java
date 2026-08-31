package com.workshop.net.payload;

/**
 * اکشن داخل مسابقه‌ی دونفره‌ی I, Zombie.
 * سمت زامبی: PLACE_ZOMBIE با zombieType + row + col (ستون ۵ به بعد، پشت خط قرمز).
 * سمت گیاه: PLACE_PLANT با plantType + row + col (فعلاً کاشت گیاه محلیِ میزبان است
 * و این پیام برای توسعه‌های بعدی رزرو می‌شود).
 */
public class VersusAction {
    public String zombieType; // نام ZombieType برای PLACE_ZOMBIE
    public String plantType;  // نام PlantType برای PLACE_PLANT
    public int row;
    public int col;

    public VersusAction() {
    }

    public static VersusAction zombie(String type, int row, int col) {
        VersusAction action = new VersusAction();
        action.zombieType = type;
        action.row = row;
        action.col = col;
        return action;
    }

    public static VersusAction plant(String type, int row, int col) {
        VersusAction action = new VersusAction();
        action.plantType = type;
        action.row = row;
        action.col = col;
        return action;
    }
}
