package com.workshop.models.gameStrategies.miniGames;

import com.badlogic.gdx.math.Vector2;
import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * استراتژی مسابقه‌ی دونفره‌ی I, Zombie (فاز ۳).
 *
 * تفاوت با نسخه‌ی تک‌نفره (IZombie):
 *  - زامبی‌ها را «بازیکنِ زامبی» از طریق شبکه می‌کارد و گیاه‌ها را «بازیکنِ گیاه‌ها»؛
 *    هر دو اقتصاد خورشیدِ جدا دارند.
 *  - ژنراتورهای خورشیدیِ تک‌نفره حذف شدند؛ به‌جایش خورشیدِ هر دو سمت به‌صورت پسیو
 *    با نرخ ثابت شارژ می‌شود تا کسی قفل نشود.
 *  - منطق برد/باخت طبق سند: زامبی‌ها با خوردن هر ۵ مغز می‌برند؛ گیاه‌ها با زنده‌ماندن
 *    تا پایان تایمر دو دقیقه‌ای می‌برند (یا اگر زامبی‌ها بدون نیرو و خورشید بمانند).
 *
 * شبیه‌سازی فقط روی کلاینتِ میزبان (بازیکنِ گیاه‌ها) اجرا می‌شود و حریفِ زامبی
 * زمین را از اسنپ‌شات‌های شبکه می‌بیند؛ پس برنده‌ای که اینجا اعلام می‌شود معتبر است.
 */
public class IZombieVersus implements GameStrategy {

    /** طبق داک: مسابقه دو دقیقه است. */
    public static final float MATCH_DURATION_SECONDS = 120f;

    public static final int ZOMBIE_START_SUN = 150;
    public static final int PLANT_START_SUN = 100;
    public static final int SUN_PER_REGEN = 25;
    public static final float ZOMBIE_SUN_INTERVAL = 7f; // معادل نرخ ژنراتورهای نسخه‌ی تک‌نفره
    public static final float PLANT_SUN_INTERVAL = 5f;

    /** خط قرمز مثل نسخه‌ی تک‌نفره: زامبی فقط در ستون‌های ۵ به بعد. */
    public static final int ZOMBIE_SPAWN_MIN_COL = 5;

    public static final String WINNER_ZOMBIES = "ZOMBIES";
    public static final String WINNER_PLANTS = "PLANTS";

    /** دستِ گیاه‌هایی که بازیکنِ گیاه‌ها وسط دوئل می‌تواند بکارد. */
    public static final List<PlantType> PLANT_HAND = new ArrayList<>(List.of(
            PlantType.PEASHOOTER, PlantType.SNOW_PEA, PlantType.WALL_NUT, PlantType.REPEATER));

    /** دستِ زامبی‌هایی که بازیکنِ زامبی می‌تواند بفرستد (همان پنج‌تای تک‌نفره). */
    public static final List<ZombieType> ZOMBIE_HAND = new ArrayList<>(List.of(
            ZombieType.DEFAULT, ZombieType.BUCKET_HEAD, ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO));

    private final Game game;
    private final boolean[] brainsEaten = new boolean[5];

    private int plantSun = PLANT_START_SUN;
    private float zombieSunTimer = 0f;
    private float plantSunTimer = 0f;
    private float elapsedSeconds = 0f;

    private String winner = null; // WINNER_ZOMBIES یا WINNER_PLANTS
    private String reason = "";

    public IZombieVersus(Game game) {
        this.game = game;
    }

    @Override
    public void setUpSurrounding() {
        // فقط روی میزبان صدا زده می‌شود؛ سمت زامبی زمین را از اسنپ‌شات می‌گیرد
        if (game == null) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        gameData.clearLawnMovers(); // در حالت دوئل چمن‌زن نداریم
        for (int i = 0; i < 5; i++) brainsEaten[i] = false;

        gameData.setSunAmount(ZOMBIE_START_SUN); // خورشیدِ gameData = خورشیدِ سمت زامبی

        // همان چیدمان تصادفی ۵×۵ نسخه‌ی تک‌نفره؛ میزبان می‌سازد و حریف با اسنپ‌شات می‌بیند
        List<PlantType> plantTypes = IZombie.giveIZombiePlants();
        for (int rowIndex = 0; rowIndex < 5; rowIndex++) {
            for (int colIndex = 0; colIndex < 1; colIndex++) {
                Tile tile = gameData.findTile(rowIndex, colIndex);
                if (tile == null || !tile.getPlants().isEmpty()) continue;
                if (plantTypes.isEmpty()) return;
                PlantType chosenType = plantTypes.get((int) (Math.random() * 1000) % plantTypes.size());
                Plant plant = new PlantFactory().createNewPlant(chosenType);
                plant.setTile(tile);
                if (plant.getPosition() == null) {
                    plant.setPosition(new Vector2(colIndex * 100 + 50, rowIndex * 100 + 50));
                }
                gameData.spawnPlant(plant);
            }
        }
    }

    @Override
    public void spawnZombies() {
        // موج‌سازی نداریم؛ زامبی‌ها فقط با اکشنِ حریف ساخته می‌شوند
    }

    @Override
    public void sunMaking() {
        // خورشیدآسمانی نداریم؛ اقتصاد هر دو سمت در onTick شارژ می‌شود
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }

    @Override
    public void onTick(float delta) {
        if (winner != null || game == null) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        elapsedSeconds += delta;

        // شارژ پسیو خورشیدِ دو سمت تا هیچ‌کس وسط مسابقه قفل نشود
        zombieSunTimer += delta;
        while (zombieSunTimer >= ZOMBIE_SUN_INTERVAL) {
            zombieSunTimer -= ZOMBIE_SUN_INTERVAL;
            gameData.increaseSun(SUN_PER_REGEN);
        }
        plantSunTimer += delta;
        while (plantSunTimer >= PLANT_SUN_INTERVAL) {
            plantSunTimer -= PLANT_SUN_INTERVAL;
            plantSun += SUN_PER_REGEN;
        }

        // خورده‌شدن مغزها (زامبی به ستون صفر برسد)
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive() && zombie.getColumn() <= 0) {
                int rowIndex = zombie.getRow();
                if (rowIndex >= 0 && rowIndex < 5 && !brainsEaten[rowIndex]) {
                    brainsEaten[rowIndex] = true;
                    gameData.unregisterEntity(zombie);
                }
            }
        }

        // شرط‌های پایان طبق داک
        if (allBrainsEaten()) {
            winner = WINNER_ZOMBIES;
            reason = "All brains were eaten!";
        } else if (getRemainingSeconds() <= 0f) {
            winner = WINNER_PLANTS;
            reason = "Time is up - the plants survived!";
        } else if (gameData.getZombies().isEmpty() && gameData.getSunAmount() < cheapestZombiePrice()) {
            // پایان زودهنگام: سمت زامبی نه نیرویی روی زمین دارد نه خورشیدی برای نیروی جدید
            winner = WINNER_PLANTS;
            reason = "Zombies ran out of sun and forces!";
        }
    }

    @Override
    public boolean checkWining() {
        return winner != null;
    }

    // ---------------- اکشن‌های بازیکنان ----------------

    /** کاشت زامبی توسط بازیکنِ زامبی (روی میزبان اعتبارسنجی و اعمال می‌شود). رشته‌ی خالی = موفقیت. */
    public String tryPlaceZombie(ZombieType type, int row, int col) {
        if (winner != null) return "Match is over!";
        CurrentGameData gameData = game != null ? game.getCurrentGameData() : null;
        if (gameData == null || type == null) return "No active match.";
        if (col < ZOMBIE_SPAWN_MIN_COL) {
            return "Zombies must be placed on or behind column " + ZOMBIE_SPAWN_MIN_COL + "!";
        }
        Tile tile = gameData.findTile(row, col);
        if (tile == null) return "Invalid location!";

        int cost = IZombie.getZombiePrice(type);
        if (gameData.getSunAmount() < cost) return "Not enough sun! Requires " + cost;

        gameData.decreaseSun(cost);
        Zombie zombie = ZombieFactory.createNewZombie(type, tile);
        // در حالت دوئل مکانیکِ غذای گیاه وجود ندارد؛ زامبیِ درخشان (۵٪ شانس تصادفی) فقط سمتِ
        // میزبان دراپ می‌گذاشت و سمتِ حریف چیز متفاوتی رول می‌شد، پس برای سینک‌بودن خاموش است
        zombie.setGlowing(false);
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = col * 100 + 50;
            zombie.getPosition().y = row * 100 + 50;
        }
        zombie.setRow(row);
        gameData.spawnZombie(zombie);
        return "";
    }

    /** کاشت گیاه توسط بازیکنِ گیاه‌ها (محلیِ میزبان). رشته‌ی خالی = موفقیت. */
    public String tryPlacePlant(PlantType type, int row, int col) {
        if (winner != null) return "Match is over!";
        CurrentGameData gameData = game != null ? game.getCurrentGameData() : null;
        if (gameData == null || type == null) return "No active match.";
        if (!PLANT_HAND.contains(type)) return "This plant is not in your versus hand.";
        if (col < 0 || col >= Game.PLAYABLE_COLS) return "Invalid location!";
        Tile tile = gameData.findTile(row, col);
        if (tile == null) return "Invalid location!";
        if (!tile.getPlants().isEmpty()) return "Tile is full!";

        int cost = type.getSunCost();
        if (plantSun < cost) return "Not enough sun! Requires " + cost;

        plantSun -= cost;
        Plant plant = new PlantFactory().createNewPlant(type);
        plant.setTile(tile);
        if (plant.getPosition() == null) {
            plant.setPosition(new Vector2(col * 100 + 50, row * 100 + 50));
        }
        gameData.spawnPlant(plant);
        return "";
    }

    // ---------------- وضعیت برای UI و اسنپ‌شات ----------------

    public boolean allBrainsEaten() {
        for (boolean eaten : brainsEaten) if (!eaten) return false;
        return true;
    }

    public boolean[] getBrainsEaten() {
        return brainsEaten;
    }

    public float getRemainingSeconds() {
        return Math.max(0f, MATCH_DURATION_SECONDS - elapsedSeconds);
    }

    /** خورشیدِ سمت گیاه (خورشیدِ سمت زامبی همان gameData.getSunAmount است). */
    public int getPlantSun() {
        return plantSun;
    }

    public String getWinner() {
        return winner;
    }

    public String getReason() {
        return reason;
    }

    /** ارزان‌ترین زامبیِ دست — برای شرط پایان زودهنگام. */
    public static int cheapestZombiePrice() {
        int cheapest = Integer.MAX_VALUE;
        for (ZombieType type : ZOMBIE_HAND) {
            cheapest = Math.min(cheapest, IZombie.getZombiePrice(type));
        }
        return cheapest == Integer.MAX_VALUE ? 50 : cheapest;
    }
}
