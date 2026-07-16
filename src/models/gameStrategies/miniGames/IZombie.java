package models.gameStrategies.miniGames;

import factories.PlantFactory;
import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.GameStrategy;
import services.PlayerSessionService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IZombie implements GameStrategy {
    private final Game game;
    private final boolean[] brainsEaten = new boolean[5];

    // لیست زامبی‌های خورشیدساز اولیه برای مدیریت شتاب تولید خورشید
    private final List<Zombie> sunGenerators = new ArrayList<>();
    // ردیابی مدت زمان زنده بودن هر زامبی خورشیدساز (بر حسب تیک)
    private final Map<Zombie, Integer> generatorTicks = new HashMap<>();

    // تعریف قیمت زامبی‌های مینی‌گیم (طبق استاندارد بازی)
    private static final Map<ZombieType, Integer> ZOMBIE_PRICES = new HashMap<>();
    static {
        ZOMBIE_PRICES.put(ZombieType.ALLSTAR , ZombieType.ALLSTAR.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.DEFAULT, ZombieType.DEFAULT.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.KING, ZombieType.KING.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.BUCKET_HEAD, ZombieType.BUCKET_HEAD.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.DODO, ZombieType.DODO.getWaveCost());
        // زامبی‌های دیگر را نیز می‌توانید با قیمت دلخواه اضافه کنید تا مجموعاً ۱۰ نوع در کل مراحل شود
    }

    public IZombie(Game game) {
        this.game = game;
    }

    @Override
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        // ۱. پاکسازی چمن‌زن‌های پیش‌فرض پروژه و ریست کردن مغزها
        gameData.clearLawnMovers(); //
        for (int i = 0; i < 5; i++) {
            brainsEaten[i] = false;
        }

        // ۲. تنظیم مقدار خورشید اولیه به ۱۵۰ واحد
        gameData.setSunAmount(150);

        for (int r = 0; r < 5; r++) {
            // در هر ردیف ۲ الی ۴ گیاه تصادفی می‌کاریم
            int numPlants = 2 + (int) (Math.random() * 3);
            for (int i = 0; i < numPlants; i++) {
                int c = 0;
                Tile tile = gameData.findTile(r, c);
                if (tile != null && tile.getPlants().isEmpty()) {
                    int index = (int) (Math.random() * 1000) % GeneralApp.getInstance().getAllPlants().size();
                    PlantType chosenType = GeneralApp.getInstance().getAllPlants().get(index);
                    PlantFactory plantFactory = new PlantFactory();
                    Plant plant = plantFactory.createNewPlant(chosenType);

                    plant.setTile(tile);
                    if (plant.getPosition() == null) {
                             plant.setPosition(new models.gameModels.Vec2(c * 100 + 50, r * 100 + 50));
                    }

                    gameData.spawnPlant(plant);

                }
            }
        }

        // ۴. قرار دادن یک زامبی خورشیدساز خاص در ابتدای ردیف‌ها (ستون آخر - ایندکس ۹)
        for (int r = 0; r < 5; r++) {
            // ساخت زامبی با جان معادل زامبی سطل‌دار
            Zombie sunGenZombie = new Zombie(ZombieType.BUCKET_HEAD , r, 9);
            gameData.spawnZombie(sunGenZombie);
            sunGenerators.add(sunGenZombie);
            generatorTicks.put(sunGenZombie, 0);
        }
    }

    @Override
    public String spawnZombies() {
        // در مینی‌گیم من زامبی، اسپاون خودکار بر اساس موج (Wave) نداریم؛ بازیکن خودش زامبی می‌کارد
        return "";
    }

    @Override
    public boolean checkWining() {
        // اگر هر ۵ مغز خورده شده باشند، بازیکن پیروز است
        for (boolean eaten : brainsEaten) {
            if (!eaten) return false;
        }
        GeneralApp.getCurrentPlayer().increasePassedMinigames();
        new PlayerSessionService().persistCurrentPlayer();
        return true;
    }

    @Override
    public String sunMaking() {
        // تولید خورشید آسمانی در این مینی‌گیم متوقف است
        return "";
    }

    @Override
    public void onTick() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        // ۱. افزایش نرخ تولید خورشید توسط زامبی‌های خورشیدساز به مرور زمان
        List<Zombie> deadGenerators = new ArrayList<>();
        for (Zombie gen : sunGenerators) {
            if (!gen.isAlive()) {
                deadGenerators.add(gen);
                continue;
            }

            int ticksAlive = generatorTicks.getOrDefault(gen, 0) + 1;
            generatorTicks.put(gen, ticksAlive);

            // فرمول شتاب‌دهنده: با افزایش زمان زنده بودن، وقفه تولید خورشید (Interval) کاهش می‌یابد
            // در ابتدا هر ۳۰۰ تیک خورشید تولید می‌کند و با گذشت زمان این وقفه تا ۱۰۰ تیک کاهش می‌یابد
            int interval = Math.max(100, 300 - (ticksAlive / 15));
            if (ticksAlive % interval == 0) {
                gameData.increaseSun(25); // تزریق ۲۵ واحد خورشید به بازیکن
            }
        }
        sunGenerators.removeAll(deadGenerators);

        // ۲. بررسی رسیدن زامبی‌ها به انتهای سمت چپ زمین (ستون ۰ یا کمتر) برای خوردن مغزها
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive() && zombie.getColumn() <= 0) {
                int r = zombie.getRow();
                if (r >= 0 && r < 5 && !brainsEaten[r]) {
                    brainsEaten[r] = true;
                    // زامبی پس از خوردن مغز، از زمین بازی حذف می‌شود
                    gameData.unregisterEntity(zombie);
                }
            }
        }

        // ۳. بررسی شرط باخت:
        // اگر زامبی زنده‌ای در زمین نباشد و خورشید بازیکن کمتر از ۵۰ (قیمت ارزان‌ترین زامبی) باشد
        if (gameData.getZombies().isEmpty() && gameData.getSunAmount() < 50) {
            game.setGameOver(true);
        }
    }

    @Override
    public void handleSurroundingEffect() {
        // فاقد افکت‌های محیطی خاص مانند طوفان یا شب
    }

    // متد کمکی برای ولیدیشن‌های منو و کنترلر
    public static int getZombiePrice(ZombieType type) {
        return ZOMBIE_PRICES.getOrDefault(type, 50);
    }

    public boolean[] getBrainsEaten() {
        return brainsEaten;
    }
}
