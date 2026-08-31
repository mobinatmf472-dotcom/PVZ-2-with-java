package com.workshop.models.gameStrategies.miniGames;

import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;

public class IZombie implements GameStrategy {

    // زامبی بازیکن فقط وقتی مغز یک ردیف را می‌خورد که واقعا از همه گیاهان رد شده و به
    // لبه چپ زمین (جای مغز) رسیده باشد؛ قبلا شرط getColumn() <= 0 بود که ستون صفر
    // (اولین ستون کاشت گیاه) را هم مغزخورده حساب می‌کرد.
    private static final float BRAIN_EAT_X = 40f;

    private final Game game;
    // برای هر ردیف یک مغز؛ برد فقط با خورده‌شدن هر پنج مغز اتفاق می‌افتد
    private boolean[] brainsEaten = new boolean[Game.ROWS];

    private final List<Zombie> sunGenerators = new ArrayList<>();
    private final Map<Zombie, Float> generatorSeconds = new HashMap<>();

    private static final Map<ZombieType, Integer> ZOMBIE_PRICES = new HashMap<>();
    static {
        ZOMBIE_PRICES.put(ZombieType.ALLSTAR , ZombieType.ALLSTAR.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.DEFAULT, ZombieType.DEFAULT.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.KING, ZombieType.KING.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.BUCKET_HEAD, ZombieType.BUCKET_HEAD.getWaveCost());
        ZOMBIE_PRICES.put(ZombieType.DODO, ZombieType.DODO.getWaveCost());
    }

    public IZombie(Game game) {
        this.game = game;
    }

    @Override
    // زمین مینی‌گیم I, Zombie را با گیاه‌ها و مغزها آماده می‌کند
    public void setUpSurrounding() {
        if (game == null) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        gameData.clearLawnMovers();
        // شروع تازه: هم مغزها و هم لیست تولیدکننده‌های خورشید مرحله قبل ریست می‌شوند
        brainsEaten = new boolean[Game.ROWS];
        sunGenerators.clear();
        generatorSeconds.clear();

        gameData.setSunAmount(150);
        gameData.setInitialSunAmount(150);

        List<PlantType> plantTypes = this.giveIZombiePlants();
        if (plantTypes.isEmpty()) return;

        for (int rowIndex = 0; rowIndex < 5; rowIndex++) {
            for (int colIndex = 0; colIndex < 5; colIndex++) {
                Tile tile = gameData.findTile(rowIndex, colIndex);
                if (tile != null && tile.getPlants().isEmpty()) {

                    int index = (int) (Math.random() * 1000) % plantTypes.size();
                    PlantType chosenType = plantTypes.get(index);
                    PlantFactory plantFactory = new PlantFactory();
                    Plant plant = plantFactory.createNewPlant(chosenType);

                    plant.setTile(tile);
                    if (plant.getPosition() == null) {
                        plant.setPosition(new Vector2(colIndex * 100 + 50, rowIndex * 100 + 50));
                    }

                    gameData.spawnPlant(plant);
                }
            }
        }

        for (int rowIndex = 0; rowIndex < Game.ROWS; rowIndex++) {
            Zombie sunGenZombie = ZombieFactory.createNewZombie(ZombieType.BUCKET_HEAD, gameData.findTile(rowIndex, 9));
            // باگ اصلی برد: این زامبی‌ها مثل زامبی معمولی به سمت چپ راه می‌رفتند و خودشان
            // مغز هر پنج ردیف را می‌خوردند، پس بازی بدون هیچ کاری از طرف بازیکن برده می‌شد.
            // حالا کاملا ثابت‌اند (سرعت صفر) و فقط خورشید تولید می‌کنند.
            sunGenZombie.setSpeed(new Vector2(0f, 0f));
            gameData.spawnZombie(sunGenZombie);
            sunGenerators.add(sunGenZombie);
            generatorSeconds.put(sunGenZombie, 0f);
        }
    }

    @Override
    public void spawnZombies() {
    }

    @Override
    // برد فقط وقتی است که مغز هر پنج ردیف خورده شده باشد
    public boolean checkWining() {
        // قبل از آماده‌سازی زمین هیچ بردی معنا ندارد
        if (game == null || !game.isSurroundingSetUp()) return false;

        ensureBrainArray();
        for (boolean eaten : brainsEaten) {
            if (!eaten) return false;
        }

        // اگر بازیکن بازی را برده باشد، مقادیر لازم ثبت می‌شود
        // در صورت نیاز به ذخیره موفقیت‌ها، این مورد از سوی موتور بازی (GameEngine) کنترل می‌شود.
        return true;
    }

    @Override
    // باخت: نه خورشید کافی برای خرید ارزان‌ترین زامبی داری، نه زامبی زنده‌ای روی زمین
    // مانده و نه تولیدکننده خورشیدی زنده است که بعدا خورشید بدهد
    public String checkLosing() {
        if (game == null || !game.isSurroundingSetUp()) return null;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return null;
        return isOutOfResources(gameData) ? "You ran out of sun and zombies" : null;
    }

    @Override
    public void sunMaking() {
    }

    @Override
    // هر فریم منطق مینی‌گیم I, Zombie مثل خورده‌شدن مغزها و برد و باخت را بررسی می‌کند
    public void onTick(float delta) {
        if (game == null) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        List<Zombie> deadGenerators = new ArrayList<>();
        for (Zombie gen : sunGenerators) {
            if (!gen.isAlive()) {
                deadGenerators.add(gen);
                continue;
            }

            float secondsAlive = generatorSeconds.getOrDefault(gen, 0f) + delta;
            generatorSeconds.put(gen, secondsAlive);

            float intervalSeconds = Math.max(7.0f, 10.0f - (secondsAlive / 150.0f));
            float previousSeconds = secondsAlive - delta;
            if (Math.floor(secondsAlive / intervalSeconds) > Math.floor(previousSeconds / intervalSeconds)) {
                gameData.increaseSun(25);
            }
        }
        sunGenerators.removeAll(deadGenerators);

        ensureBrainArray();
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie == null || !zombie.isAlive()) continue;

            // تولیدکننده‌های خورشید ثابت می‌مانند و هرگز مغزی نمی‌خورند
            if (isSunGenerator(zombie)) {
                zombie.setSpeed(new Vector2(0f, 0f));
                continue;
            }

            Vector2 position = zombie.getPosition();
            if (position == null || position.x > BRAIN_EAT_X) continue;

            int rowIndex = Math.max(0, Math.min(Game.ROWS - 1, (int) (position.y / 100)));
            if (!brainsEaten[rowIndex]) {
                brainsEaten[rowIndex] = true;
            }
            // زامبی از لبه چپ بیرون رفته، پس در هر حالت از زمین حذف می‌شود
            gameData.unregisterEntity(zombie);
        }

        // باخت از مسیر checkLosing کنترل می‌شود (نه setGameOver مستقیم) تا برد و باخت
        // این مینی‌گیم فقط یک منبع حقیقت داشته باشد
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }

    public static int getZombiePrice(ZombieType type) {
        return ZOMBIE_PRICES.getOrDefault(type, 50);
    }
    public boolean[] getBrainsEaten() {
        ensureBrainArray();
        return brainsEaten;
    }
    public void setBrainsEaten(boolean[] brainsEaten) {
        this.brainsEaten = brainsEaten;
        ensureBrainArray();
    }

    /** تعداد مغزهای باقی‌مانده (برای نمایش در HUD یا پیام‌ها). */
    public int getRemainingBrains() {
        ensureBrainArray();
        int remaining = 0;
        for (boolean eaten : brainsEaten) {
            if (!eaten) remaining++;
        }
        return remaining;
    }

    public boolean isSunGenerator(Zombie zombie) {
        return zombie != null && sunGenerators.contains(zombie);
    }

    /**
     * دفاعی: اگر آرایه مغزها از سیو قدیمی یا از چیت با طول اشتباه (مثلا صفر) ست شود،
     * حلقه checkWining بلافاصله true برمی‌گرداند و بازی الکی برده می‌شود. اینجا طول
     * آرایه همیشه به تعداد ردیف‌ها نرمال می‌شود.
     */
    private void ensureBrainArray() {
        if (brainsEaten != null && brainsEaten.length == Game.ROWS) return;

        boolean[] normalized = new boolean[Game.ROWS];
        if (brainsEaten != null) {
            int shared = Math.min(brainsEaten.length, Game.ROWS);
            for (int index = 0; index < shared; index++) {
                normalized[index] = brainsEaten[index];
            }
        }
        brainsEaten = normalized;
    }

    private int cheapestZombiePrice() {
        int cheapest = Integer.MAX_VALUE;
        for (int price : ZOMBIE_PRICES.values()) {
            cheapest = Math.min(cheapest, price);
        }
        return cheapest == Integer.MAX_VALUE ? 50 : cheapest;
    }

    private boolean isOutOfResources(CurrentGameData gameData) {
        if (gameData.getSunAmount() >= cheapestZombiePrice()) return false;

        for (Zombie generator : sunGenerators) {
            if (generator != null && generator.isAlive()) return false;
        }
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie != null && zombie.isAlive() && !isSunGenerator(zombie)) return false;
        }
        return true;
    }

    // متد دیگر static نیست و لیست گیاهان را مستقیماً از آبجکت game می‌گیرد
    public static List<PlantType> giveIZombiePlants () {
        List<PlantType> plantTypes = new ArrayList<>(GeneralApp.getInstance().getAllPlants());

        plantTypes.removeIf(plant ->
            plant.getFamily() == PlantCategory.SUN_PRODUCER || plant.getFirstHp() == 0
        );

        return plantTypes;
    }
}
