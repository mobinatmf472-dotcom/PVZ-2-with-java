package com.workshop.models.gameModels.enums;

public enum PlantProjectileType {
    PEA(false),
    SNOW_PEA(false),
    FIRE_PEA(false),
    POISON_PEA(false),
    SPIKE(false),
    SPORE(false),
    FUME(false),
    PLASMA(false),
    BULB(false),
    // برای فودافکت Gatling این گیاه استفاده می‌شود; دقیقا مثل BULB رفتار می‌کند, فقط طبق درخواست کاربر کمی بزرگ‌تر رسم می‌شود (نگاه کنید به ProjectileAnimator.manualScaleFor)
    BULB_FOOD_EFFECT(false),
    // طبق md: Bowling Bulb (نه Threepeater) سه نوع پیاز متفاوت دارد که هر بار فقط یکی از
    // آن‌ها پرتاب می‌شود -- BULB (Cyan) هر ۲ ثانیه، BULB_BLUE هر ۵ ثانیه، BULB_ORANGE هر ۱۰
    // ثانیه (دقیقاً مثل امتیازهای رنگی wall nut bowling؛ نگاه کنید به ShootAction تایمرهای
    // bulbTier2/bulbTier3). انیمیشن پرتاب/برخورد هرکدام جداگانه در
    // ProjectileAnimator.getVisualConfig و PlantAnimator (کلیپ‌های bowling bulb) تنظیم
    // می‌شود؛ همان‌جاها //to do گذاشته شده تا آدرس PAM/نام کلیپ واقعی را وارد کنید
    BULB_BLUE(false), //to do: آدرس PAM و نام کلیپ واقعی طبق md
    BULB_ORANGE(false), //to do: آدرس PAM و نام کلیپ واقعی طبق md
    SPLIT_PEA(false),
    THREE_PEA(false),
    STAR(false),
    DIAGONAL_PEA(false),
    GRAPE(false),

    CABBAGE(true),
    KERNEL(true),
    BUTTER(true),
    MELON(true),
    WINTER_MELON(true),
    PEPPER(true),
    MAGIC(true),
    LIGHTNING(true),
    HOMING_SPIKE(true),
    // فقط برای فودافکتِ Chomper: هیچ پرتابه‌ی واقعی ساخته نمی‌شود، فقط در ArtilleryFoodEffect
    // به‌عنوان یک اثرِ آنیِ «بلعیدن/کشتنِ آنی» شناسایی می‌شود (شبیه MAGIC/LIGHTNING)
    CHOMPER_BITE(true);

    private final boolean isLobbed;

    PlantProjectileType(boolean isLobbed) {
        this.isLobbed = isLobbed;
    }

    public boolean isLobbed() {
        return isLobbed;
    }

    /**
     * تیر مستقیم گیاهان shooter (Peashooter و خانواده).
     * Strike-through / lobber / homing / انفجاری جزء این مجموعه نیستند.
     */
    public boolean isStraightShooter() {
        switch (this) {
            case PEA:
            case SNOW_PEA:
            case FIRE_PEA:
            case POISON_PEA:
            case SPLIT_PEA:
            case THREE_PEA:
            case STAR:
            case DIAGONAL_PEA:
            case PLASMA:
            case BULB:
            case BULB_FOOD_EFFECT:
            case BULB_BLUE:
            case BULB_ORANGE:
            case SPORE:
                return true;
            default:
                return false;
        }
    }
}
