package models.gameStrategies;

import factories.ZombieFactory;
import models.gameChapters.BigWaveBeachChapter;
import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * استراتژی فصل ساحل موج بزرگ — طبق داک:
 * - چند ستون سمت راست زمین دریا هستند
 * - سطح آب با هر موج زامبی تغییر می‌کند (حداکثر تا یک خط مشخص)
 * - گیاهان غیرآبی که زیر آب بروند (بدون Lily Pad) از بین می‌روند
 * - ساحل پست: اگر زیر آب باشد، ممکن است از زیرش زامبی بیرون بیاید
 *
 * (قانون کاشت روی آب — فقط با Lily Pad یا گیاه آبی — در GameMechanismServices.checkCanPlant هندل شده)
 */
public class WaterWaveStrategy extends NormalGame {

    /** تعداد ستون‌های آبی فعلی (از سمت راست زمین واقعی ۹ ستونی) */
    private int waterColumns = BigWaveBeachChapter.INITIAL_WATER_COLUMNS;

    public WaterWaveStrategy(Game game) {
        super(game);
    }

    @Override
    public void setUpSurrounding() {
        applyWaterLevel();
        markLowBeachTiles();
    }

    /** Marks the low beach tiles of this level (shown with @ in show map) on both grids. */
    private void markLowBeachTiles() {
        CurrentGameData gameData = game.getCurrentGameData();
        for (int[] pos : BigWaveBeachChapter.getLowBeachPositions(game.getChapterLevel())) {
            game.getGameplay()[pos[0]][pos[1]].setLowBeach(true);
            Tile tile = (gameData != null) ? gameData.findTile(pos[0], pos[1]) : null;
            if (tile != null) {
                tile.setLowBeach(true);
            }
        }
    }

    /** طبق داک: با هر موج زامبی سطح آب تغییر می‌کند */
    @Override
    protected String onWaveStart() {
        StringBuilder result = new StringBuilder();

        // سطح جدید آب تصادفی بین ۱ تا حداکثر انتخاب می‌شود // to complete
        int newLevel = ThreadLocalRandom.current().nextInt(1, BigWaveBeachChapter.MAX_WATER_COLUMNS + 1);
        if (newLevel != waterColumns) {
            waterColumns = newLevel;
            result.append(String.format("The water level changed: %d rightmost columns are now sea!%n", waterColumns));
            applyWaterLevel();
            result.append(drownInvalidPlants());
        }

        result.append(spawnLowBeachZombies());
        return result.toString();
    }

    /** هر دو گرید (نقشه پایه Game و کپی در حال بازی) با سطح آب فعلی هماهنگ می‌شوند */
    private void applyWaterLevel() {
        int firstWaterCol = Game.PLAYABLE_COLS - waterColumns;
        CurrentGameData gameData = game.getCurrentGameData();

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                TileType type = (col >= firstWaterCol) ? TileType.WATER : TileType.NORMAL;

                game.getGameplay()[row][col].setType(type);
                Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
                if (tile != null) {
                    tile.setType(type);
                }
            }
        }
    }

    /** طبق داک: گیاهان غیرآبی که بدون Lily Pad زیر آب بروند، غرق می‌شوند */
    private String drownInvalidPlants() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";
        StringBuilder result = new StringBuilder();

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null || tile.getType() != TileType.WATER) continue;

                boolean hasLilyPad = false;
                for (Plant p : tile.getPlants()) {
                    if (p.hasTag(PlantTag.LILY_PAD)) { hasLilyPad = true; break; }
                }
                if (hasLilyPad) continue; // گیاهان روی Lily Pad در امان‌اند

                for (Plant plant : new ArrayList<>(tile.getPlants())) {
                    if (plant.hasTag(PlantTag.WATER)) continue; // گیاهان آبی غرق نمی‌شوند
                    plant.dying();
                    result.append(String.format("%s at (%d,%d) drowned in the rising water!%n",
                            plant.getPlantType().getPlantName(), col, row));
                }
            }
        }
        return result.toString();
    }

    /** طبق داک: از ساحل پستِ زیر آب، گاهی زامبی بیرون می‌آید */
    private String spawnLowBeachZombies() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";
        List<ZombieType> allowed = game.getAllowedZombies();
        if (allowed == null || allowed.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        int firstWaterCol = Game.PLAYABLE_COLS - waterColumns;

        int[][] lowBeachPositions = BigWaveBeachChapter.getLowBeachPositions(game.getChapterLevel());
        for (int[] pos : lowBeachPositions) {
            if (pos[1] < firstWaterCol) continue; // ساحل پست فقط وقتی زیر آب باشد فعال است
            if (ThreadLocalRandom.current().nextInt(100) >= BigWaveBeachChapter.LOW_BEACH_ZOMBIE_CHANCE_PERCENT) continue;

            Tile tile = gameData.findTile(pos[0], pos[1]);
            if (tile == null) continue;

            // نوع زامبی بیرون‌آمده از ساحل پست تصادفی از زامبی‌های مجاز مرحله است // to complete
            ZombieType type = allowed.get(ThreadLocalRandom.current().nextInt(allowed.size()));
            Zombie zombie = ZombieFactory.createNewZombie(type, tile);
            gameData.spawnZombie(zombie);
            result.append(String.format("A %s zombie emerged from the low beach at (%d,%d)!%n",
                    type.getZombieName(), pos[1], pos[0]));
        }
        return result.toString();
    }
}
