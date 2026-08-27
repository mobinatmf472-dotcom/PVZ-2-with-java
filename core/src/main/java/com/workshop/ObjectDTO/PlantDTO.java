package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;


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
    public float ageSeconds;
    public float lifespanSeconds;
    public double rechargeModifier;
    public int plantFoodChanceBonus;
    public int armorPoints;
}
