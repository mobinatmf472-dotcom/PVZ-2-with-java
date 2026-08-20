package com.workshop.models.gameStrategies;

import com.workshop.factories.ZombieFactory;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameChapters.BigWaveBeachChapter;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WaterWaveStrategy extends NormalGame {

    private int waterColumns = BigWaveBeachChapter.INITIAL_WATER_COLUMNS;

    // چند ثانیه قبل از اینکه زامبیِ ساحلِ کم‌عمق واقعاً بیرون بیاید، اعلانِ هشدار نشان داده
    // می‌شود (طبق درخواست کاربر)
    private static final float LOW_BEACH_ZOMBIE_WARNING_LEAD_SECONDS = 2.0f;
    private float pendingLowBeachSpawnDelay = -1f;
    private List<Tile> pendingLowBeachTiles;

    public WaterWaveStrategy(Game game) {
        super(game);
    }

    @Override
    public void onTick(float delta) {
        super.onTick(delta);

        if (pendingLowBeachSpawnDelay > 0f) {
            pendingLowBeachSpawnDelay -= delta;
            if (pendingLowBeachSpawnDelay <= 0f) {
                pendingLowBeachSpawnDelay = -1f;
                spawnZombiesOnTiles(pendingLowBeachTiles);
                pendingLowBeachTiles = null;
            }
        }
    }

    @Override
    public void setUpSurrounding() {
        applyWaterLevel();
        markLowBeachTiles();
    }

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

    @Override
    protected void onWaveStart() {
        int newLevel = ThreadLocalRandom.current().nextInt(1, BigWaveBeachChapter.MAX_WATER_COLUMNS + 1);
        if (newLevel != waterColumns) {
            waterColumns = newLevel;
            applyWaterLevel();
            drownInvalidPlants();
        }

        queueLowBeachZombiesWithWarning();
    }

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

    // گیاه‌های کاشته‌شده در جای نامعتبر آبی را غرق می‌کند
    private void drownInvalidPlants() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null || tile.getType() != TileType.WATER) continue;

                boolean hasLilyPad = false;
                for (Plant plant : tile.getPlants()) {
                    if (plant.hasTag(PlantTag.LILY_PAD)) { hasLilyPad = true; break; }
                }
                if (hasLilyPad) continue;

                for (Plant plant : new ArrayList<>(tile.getPlants())) {
                    if (plant.hasTag(PlantTag.WATER)) continue;
                    plant.dying();
                }
            }
        }
    }

    // تایل‌های ساحلِ کم‌عمقی که این موج قرار است از آن‌ها زامبی بیرون بیاید را (با همان شانسِ
    // تصادفیِ قبلی) مشخص می‌کند، اعلانِ قرمزِ «زامبی از تایلِ ساحلِ پست داره میاد بیرون» را صف
    // می‌کند، و اسپاونِ واقعی را چند ثانیه به تعویق می‌اندازد (طبق درخواست کاربر: هشدار کمی قبل
    // از بیرون‌آمدنِ زامبی)
    private void queueLowBeachZombiesWithWarning() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        List<Tile> tiles = rollLowBeachSpawnTiles(gameData);
        if (tiles.isEmpty()) return;

        queueAnnouncement(GameMechanismMessages.ZOMBIE_COMING_FROM_TILE.getFormatted("low beach"));
        pendingLowBeachTiles = tiles;
        pendingLowBeachSpawnDelay = LOW_BEACH_ZOMBIE_WARNING_LEAD_SECONDS;
    }

    private List<Tile> rollLowBeachSpawnTiles(CurrentGameData gameData) {
        List<Tile> tiles = new ArrayList<>();
        int firstWaterCol = Game.PLAYABLE_COLS - waterColumns;

        int[][] lowBeachPositions = BigWaveBeachChapter.getLowBeachPositions(game.getChapterLevel());
        for (int[] pos : lowBeachPositions) {
            if (pos[1] < firstWaterCol) continue;
            if (ThreadLocalRandom.current().nextInt(100) >= BigWaveBeachChapter
                .LOW_BEACH_ZOMBIE_CHANCE_PERCENT) continue;

            Tile tile = gameData.findTile(pos[0], pos[1]);
            if (tile == null) continue;
            tiles.add(tile);
        }
        return tiles;
    }

    // زامبی‌های بخش کم‌عمق ساحل را اسپاون می‌کند
    private void spawnZombiesOnTiles(List<Tile> tiles) {
        if (tiles == null || tiles.isEmpty()) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;
        List<ZombieType> allowed = game.getAllowedZombies();
        if (allowed == null || allowed.isEmpty()) return;

        for (Tile tile : tiles) {
            ZombieType type = allowed.get(ThreadLocalRandom.current().nextInt(allowed.size()));
            Zombie zombie = ZombieFactory.createNewZombie(type, tile);
            gameData.spawnZombie(zombie);
        }
    }
}
