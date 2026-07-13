package services;

import models.GeneralApp;
import models.Player;
import models.RamApp;

/**
 * سرویس منوی تنظیمات.
 * مفهوم «سختی» (hardness) در RamApp نگهداری می‌شود؛ این سرویس فقط همان مقدار را می‌خواند/تغییر می‌دهد
 * تا کوئست‌ها (مثل «برد پشت برد») و مکانیزم‌های بازی همه از یک منبع واحد استفاده کنند.
 */
public class SettingsService {

    /** پیش‌فرض داک = ۳ (وقتی هنوز بازیکنی لاگین نکرده است) */
    public static final int DEFAULT_DIFFICULTY = 3;

    private RamApp ramApp() {
        Player player = GeneralApp.getCurrentPlayer();
        return player != null ? player.getRamApp() : null;
    }

    public int getCurrentDifficulty() {
        RamApp ram = ramApp();
        return ram != null ? ram.getHardness() : DEFAULT_DIFFICULTY;
    }

    /** تغییر سختی از منوی تنظیمات — مستقیم روی RamApp بازیکن ذخیره می‌شود */
    public void updateDifficulty(int level) {
        RamApp ram = ramApp();
        if (ram != null) ram.setHardness(level);
    }

    public double getZombieHealthMultiplier() { return getCurrentDifficulty() / 3.0; }
    public double getSunDropRateMultiplier() { return 3.0 / getCurrentDifficulty(); }
}
