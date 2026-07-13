package ObjectDTO;

import models.gameModels.enums.ArmorType;
import models.gameModels.enums.ZombieState;
import models.gameModels.enums.ZombieType;
import java.util.ArrayList;

/**
 * Data Transfer Object (DTO) برای پکیج ذخیره‌سازی وضعیت زامبی‌ها.
 * این کلاس فاقد منطق اجرایی بوده و صرفاً ساختار داده‌ای دارد.
 */
public class ZombieDTO {
    public ZombieType zombieType;
    public int hp;
    public ZombieState zombieState;
    public int row;

    // موقعیت دقیق پیکسلی زامبی در صفحه (بسیار مهم برای حفظ حرکت پیوسته زامبی)
    public float x;
    public float y;

    // وضعیت‌ها و متغیرهای منطقی (Boolean) زامبی در لحظه سیو
    public boolean isUnderWater;
    public boolean hasEatenPlant;
    public boolean isHypnotized;

    // زره‌ها و ساختار موازی جان هر زره
    public ArrayList<ArmorType> armors;
    public ArrayList<Integer> armorsHp;
}
