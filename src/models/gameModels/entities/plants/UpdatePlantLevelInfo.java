package models.gameModels.entities.plants;

import java.util.ArrayList;

public class UpdatePlantLevelInfo {
    // این لیست‌ها دلتا (میزان تغییر) را نسبت به لول قبل نگه می‌دارند
    private ArrayList<Integer> hpChanges = new ArrayList<>();
    private ArrayList<Integer> damageChanges = new ArrayList<>();
    private ArrayList<Float> intervalChanges = new ArrayList<>();
    private ArrayList<Integer> costChanges = new ArrayList<>();

    // متدهای اضافه کردن دیتا توسط لودر (موقع خواندن فایل)
    public void addHpChange(int change) { hpChanges.add(change); }
    public void addDamageChange(int change) { damageChanges.add(change); }
    public void addIntervalChange(float change) { intervalChanges.add(change); }
    public void addCostChange(int change) { costChanges.add(change); }

    // Getters برای استفاده در متد آپدیت
    public ArrayList<Integer> getHpChanges() { return hpChanges; }
    public ArrayList<Integer> getDamageChanges() { return damageChanges; }
    public ArrayList<Float> getIntervalChanges() { return intervalChanges; }
    public ArrayList<Integer> getCostChanges() { return costChanges; }
}