package models;

public class Pot {
    private boolean isActive = false; // نشان‌دهنده قفل بودن یا نبودن
    private String plantName = null;  // نام گیاهی که کاشته شده
    private long lastTakeIn;          // زمان کاشته شدن به صورت ثانیه مطلق (Epoch)

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public long getLastTakeIn() {
        return lastTakeIn;
    }

    public void setLastTakeIn(long lastTakeIn) {
        this.lastTakeIn = lastTakeIn;
    }
}