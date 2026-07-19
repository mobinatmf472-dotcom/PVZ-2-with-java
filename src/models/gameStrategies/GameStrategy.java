package models.gameStrategies;

public interface GameStrategy {
    public void setUpSurrounding();
    public String spawnZombies();
    public boolean checkWining();
    public String sunMaking();
    public void onTick();//do something special at a special time
    public void handleSurroundingEffect();

    /**
     * شرط باخت خاص مرحله‌های ویژه (پایان تایمر نبرد زمان‌دار، از دست رفتن گیاهان و...)
     * null یعنی باختی رخ نداده؛ در غیر این صورت دلیل باخت برگردانده می‌شود.
     */
    default String checkLosing() {
        return null;
    }

    /**
     * هوک مرگ گیاه — از Plant.dying صدا زده می‌شود.
     * پیش‌فرض هیچ کاری نمی‌کند؛ استراتژی‌های خاص (مثل Beghouled برای ساختن چاله)
     * می‌توانند آن را override کنند.
     */
    default void onPlantDying(models.gameModels.entities.plants.Plant plant) {
    }
}
