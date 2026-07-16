package services;
import java.util.Random;
import models.Game;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;

public class SpawnService {
    private final Game game;
    private final Random random;
    private double timeSinceLastSun;
    private double timeSinceLastZombieWave; // برای مدیریت موج زامبی‌ها در آینده

    public SpawnService(Game game) {
        this.game = game;
        this.random = new Random();
        this.timeSinceLastSun = 0;
        this.timeSinceLastZombieWave = 0;
    }

    // این همان متد کلی است که در لوپ اصلی صدا می‌زنید
    public void update(double deltaTime) {
        updateSunSpawn(deltaTime);
        updateZombieSpawn(deltaTime); // مدیریت زامبی‌ها در همین کلاس کلی
    }

    private void updateSunSpawn(double deltaTime) {
        //if (game.isDarkAges()) {
           // return;
       // }

        timeSinceLastSun += deltaTime;
        double elapsedTime = game.getElapsedTime();
        double spawnInterval = Math.max(6 + 0.05 * elapsedTime, 12);

        if (timeSinceLastSun >= spawnInterval) {
            spawnSun();
            timeSinceLastSun = 0;
        }
    }

    private void spawnSun() {
        Tile[][] tiles = game.getGameplay();
        // انتخاب رندوم فقط همین یکبار موقع تولد خورشید اتفاق می‌افتد
        int randX = random.nextInt(tiles.length);
        // 🌟 ستون آخر (ایندکس 9) فرضی است؛ خورشید فقط روی ستون‌های واقعی (0 تا 8) می‌افتد
        int randY = random.nextInt(Game.PLAYABLE_COLS);
        Tile targetTile = tiles[randX][randY];

        int chance = random.nextInt(100);
        int value = 25;
        boolean isRadioactive = false;
        String logType = "normal";

        if (chance < 80) {
            value = 25;
            logType = "normal";
        } else if (chance < 95) {
            value = 100;
            logType = "special";
        } else {
            isRadioactive = true;
            logType = "radioactive";
        }

        // فقط تایل هدف را پاس می‌دهیم
        Sun newSun = new Sun(value, isRadioactive, targetTile);
        game.getSuns().add(newSun);

        models.gameModels.CurrentGameData.postMessage(String.format("New %s sun is dropping at position (%d, %d)", logType, randX, randY));
    }

    private void updateZombieSpawn(double deltaTime) {
        // منطق مدیریت فریم‌ها و زمان‌بندی آمدن زامبی‌ها
    }
}
