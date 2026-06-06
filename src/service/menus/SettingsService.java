package service.menus;

public class SettingsService {
    private int currentDifficulty = 3; // پیش‌فرض داک

    public void updateDifficulty(int level) { this.currentDifficulty = level; }
    public double getZombieHealthMultiplier() { return currentDifficulty / 3.0; }
    public double getSunDropRateMultiplier() { return 3.0 / currentDifficulty; }
}
