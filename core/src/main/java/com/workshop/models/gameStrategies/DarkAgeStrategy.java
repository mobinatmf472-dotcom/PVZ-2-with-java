package com.workshop.models.gameStrategies;

import com.workshop.factories.ZombieFactory;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameChapters.DarkAgesChapter;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DarkAgeStrategy extends NormalGame {

    // چند ثانیه قبل از اینکه زامبیِ نکرومنسی واقعاً از قبر بیرون بیاید، اعلانِ هشدار نشان
    // داده می‌شود (طبق درخواست کاربر)
    private static final float NECROMANCY_ZOMBIE_WARNING_LEAD_SECONDS = 2.0f;
    private float pendingNecromancySpawnDelay = -1f;
    private List<Tile> pendingNecromancyTiles;

    public DarkAgeStrategy(Game game) {
        super(game);
    }

    @Override
    public void sunMaking() {
    }

    @Override
    public void onTick(float delta) {
        super.onTick(delta);

        if (pendingNecromancySpawnDelay > 0f) {
            pendingNecromancySpawnDelay -= delta;
            if (pendingNecromancySpawnDelay <= 0f) {
                pendingNecromancySpawnDelay = -1f;
                spawnNecromancyZombiesOn(pendingNecromancyTiles);
                pendingNecromancyTiles = null;
            }
        }
    }

    @Override
    protected void onWaveStart() {
        spawnRandomGraves();
        queueNecromancyZombiesWithWarning();
    }

    // قبرهای تصادفی روی زمین می‌سازد
    private void spawnRandomGraves() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        int count = ThreadLocalRandom.current().nextInt(
                DarkAgesChapter.MIN_GRAVES_PER_WAVE, DarkAgesChapter.MAX_GRAVES_PER_WAVE + 1);

        for (int index = 0; index < count; index++) {
            Tile tile = pickRandomFreeTile(gameData);
            if (tile == null) break;

            Grave.GraveBonus bonus = rollGraveBonus();
            tile.setGrave(new Grave(bonus));
            game.getGameplay()[tile.getRow()][tile.getCol()].setGrave(new Grave());
        }
    }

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

    private Grave.GraveBonus rollGraveBonus() {
        return DarkAgesChapter.rollGraveBonus();
    }

    // قبرهایی که این موج قرار است از آن‌ها زامبی بیرون بیاید را پیدا می‌کند، اعلانِ قرمزِ
    // «زامبی از تایلِ نکرومنسی داره میاد بیرون» را صف می‌کند، و اسپاونِ واقعی را چند ثانیه به
    // تعویق می‌اندازد (طبق درخواست کاربر: هشدار کمی قبل از بیرون‌آمدنِ زامبی)
    private void queueNecromancyZombiesWithWarning() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        List<Tile> tiles = findNecromancyGraveTiles(gameData);
        if (tiles.isEmpty()) return;

        queueAnnouncement(GameMechanismMessages.ZOMBIE_COMING_FROM_TILE.getFormatted("necromency"));
        pendingNecromancyTiles = tiles;
        pendingNecromancySpawnDelay = NECROMANCY_ZOMBIE_WARNING_LEAD_SECONDS;
    }

    private List<Tile> findNecromancyGraveTiles(CurrentGameData gameData) {
        List<Tile> tiles = new ArrayList<>();
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null || tile.getType() != TileType.NECROMANCY || !tile.hasGrave()) continue;
                tiles.add(tile);
            }
        }
        return tiles;
    }

    // از قبرهای روی زمین زامبی احضار می‌کند
    private void spawnNecromancyZombiesOn(List<Tile> tiles) {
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
