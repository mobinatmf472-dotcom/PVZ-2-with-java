package com.workshop.models.gameStrategies;

import com.workshop.factories.ZombieFactory;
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

    public DarkAgeStrategy(Game game) {
        super(game);
    }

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

    // قبرهای تصادفی روی زمین می‌سازد
    private String spawnRandomGraves() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";
        StringBuilder result = new StringBuilder();

        int count = ThreadLocalRandom.current().nextInt(
                DarkAgesChapter.MIN_GRAVES_PER_WAVE, DarkAgesChapter.MAX_GRAVES_PER_WAVE + 1);

        for (int index = 0; index < count; index++) {
            Tile tile = pickRandomFreeTile(gameData);
            if (tile == null) break;

            Grave.GraveBonus bonus = rollGraveBonus();
            tile.setGrave(new Grave(bonus));
            game.getGameplay()[tile.getRow()][tile.getCol()].setGrave(new Grave());

            String bonusName = (bonus == Grave.GraveBonus.SUN_50) ? "sun (50)"
                    : (bonus == Grave.GraveBonus.PLANT_FOOD) ? "plant food" : "normal";
            result.append(String.format("A %s grave rose at (%d,%d)!%n", bonusName, tile.getCol(), tile.getRow()));
        }
        return result.toString();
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

    // از قبرهای روی زمین زامبی احضار می‌کند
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

                ZombieType type = allowed.get(ThreadLocalRandom.current().nextInt(allowed.size()));
                Zombie zombie = ZombieFactory.createNewZombie(type, tile);
                gameData.spawnZombie(zombie);
                result.append(String.format("A %s zombie rose from the grave at (%d,%d)!%n",
                        type.getZombieName(), col, row));
            }
        }
        return result.toString();
    }
}
