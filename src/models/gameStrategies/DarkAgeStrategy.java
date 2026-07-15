package models.gameStrategies;

import factories.ZombieFactory;
import models.gameChapters.DarkAgesChapter;
import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Grave;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * استراتژی فصل قرون وسطی / عصر تاریکی — طبق داک:
 * - شب است و از آسمان خورشید نمی‌افتد
 * - اول هر موج، روی بعضی خانه‌های بدون گیاه قبر سبز می‌شود؛ بعضی قبرها
 *   ۵۰ خورشید یا غذای گیاه دارند (بازیکن با پیام و نمایش روی مپ مطلع می‌شود)
 * - نکرومنسی: خانه‌های NECROMANCY اگر قبر داشته باشند، اول هر موج زامبی بیرون می‌دهند
 */
public class DarkAgeStrategy extends NormalGame {

    public DarkAgeStrategy(Game game) {
        super(game);
    }

    /** طبق داک: شب است و از آسمان خورشید نمی‌افتد (تولید خورشید فقط با گیاهان) */
    @Override
    public String sunMaking() {
        return "";
    }

    @Override
    protected String onWaveStart() {
        StringBuilder result = new StringBuilder();
        result.append(spawnRandomGraves());
        result.append(spawnNecromancyZombies());
        return result.toString();
    }

    /** اول هر موج: قبرهای تصادفی روی خانه‌های بدون گیاه و بدون قبر */
    private String spawnRandomGraves() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";
        StringBuilder result = new StringBuilder();

        int count = ThreadLocalRandom.current().nextInt(
                DarkAgesChapter.MIN_GRAVES_PER_WAVE, DarkAgesChapter.MAX_GRAVES_PER_WAVE + 1);

        for (int i = 0; i < count; i++) {
            Tile tile = pickRandomFreeTile(gameData);
            if (tile == null) break; // خانه خالی نمانده

            Grave.GraveBonus bonus = rollGraveBonus();
            tile.setGrave(new Grave(bonus));
            // نقشه پایه Game هم قبر می‌گیرد تا دو گرید هماهنگ بمانند
            // (بدون جایزه، که جایزه دوبار حساب نشود)
            game.getGameplay()[tile.getRow()][tile.getCol()].setGrave(new Grave());

            // طبق داک: بازیکن باید از جنس قبر مطلع شود
            String bonusName = (bonus == Grave.GraveBonus.SUN_50) ? "sun (50)"
                    : (bonus == Grave.GraveBonus.PLANT_FOOD) ? "plant food" : "normal";
            result.append(String.format("A %s grave rose at (%d,%d)!%n", bonusName, tile.getRow(), tile.getCol()));
        }
        return result.toString();
    }

    /** یک خانه تصادفی بدون گیاه و بدون قبر از زمین واقعی (ستون‌های ۰ تا ۸) */
    private Tile pickRandomFreeTile(CurrentGameData gameData) {
        List<Tile> candidates = new ArrayList<>();
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null) continue;
                if (tile.hasGrave() || !tile.getPlants().isEmpty()) continue;
                candidates.add(tile);
            }
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    /** جنس قبر جدید: با شانس مشخص ۵۰ خورشید یا غذای گیاه دارد */
    private Grave.GraveBonus rollGraveBonus() {
        int roll = ThreadLocalRandom.current().nextInt(100);
        if (roll < DarkAgesChapter.GRAVE_SUN_CHANCE_PERCENT) return Grave.GraveBonus.SUN_50;
        if (roll < DarkAgesChapter.GRAVE_SUN_CHANCE_PERCENT + DarkAgesChapter.GRAVE_PLANT_FOOD_CHANCE_PERCENT)
            return Grave.GraveBonus.PLANT_FOOD;
        return Grave.GraveBonus.NONE;
    }

    /** نکرومنسی: هر خانه NECROMANCY که قبر دارد، اول موج یک زامبی بیرون می‌دهد */
    private String spawnNecromancyZombies() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";
        List<ZombieType> allowed = game.getAllowedZombies();
        if (allowed == null || allowed.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null || tile.getType() != TileType.NECROMANCY || !tile.hasGrave()) continue;

                // نوع زامبی احضارشده تصادفی از زامبی‌های مجاز مرحله است // to complete
                ZombieType type = allowed.get(ThreadLocalRandom.current().nextInt(allowed.size()));
                Zombie zombie = ZombieFactory.createNewZombie(type, tile);
                gameData.spawnZombie(zombie);
                result.append(String.format("A %s zombie rose from the grave at (%d,%d)!%n",
                        type.getZombieName(), row, col));
            }
        }
        return result.toString();
    }
}
