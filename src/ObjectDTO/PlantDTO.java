package ObjectDTO;

import models.gameModels.enums.PlantState;
import models.gameModels.enums.PlantType;

/**
 * Data Transfer Object (DTO) برای ذخیره‌سازی وضعیت یک گیاه روی تایل‌های بازی.
 * این کلاس فاقد هرگونه منطق (Logic) یا وابستگی پیچیده به آبجکت‌های گرافیکی/تایل‌ها است.
 */
public class PlantDTO {
    // اطلاعات هویتی و موقعیت مکانی گیاه در زمین بازی
    public PlantType plantType;
    public int row;
    public int col;

    // وضعیت‌های حیاتی و لول گیاه در لحظه ذخیره‌سازی
    public int hp;
    public int level;
    public PlantState state;
    public int sunCost;

    // تایمرها و فیلدهای تغییریافته بر اثر زمان یا لول‌آپ
    public int ageTicks;
    public int lifespanTicks;
    public double rechargeModifier;
    public int plantFoodChanceBonus;
}
