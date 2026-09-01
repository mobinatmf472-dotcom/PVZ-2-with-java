package com.workshop.models.gameStrategies.miniGames;

import com.badlogic.gdx.math.Vector2;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.SunOwner;
import com.workshop.models.gameModels.enums.SunType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SunGeneratorZombies {

    public static final int SUN_AWARD = 25;
    private static final float MIN_INTERVAL_SECONDS = 7.0f;
    private static final float MAX_INTERVAL_SECONDS = 10.0f;
    private static final float RAMP_SECONDS = 150.0f;

    private final List<Zombie> generators = new ArrayList<>();
    private final Map<Zombie, Float> secondsAlive = new HashMap<>();

    public void clear() {
        generators.clear();
        secondsAlive.clear();
    }

    public void spawnRow(CurrentGameData gameData, int row) {
        if (gameData == null) return;
        Tile tile = gameData.findTile(row, Game.PLAYABLE_COLS - 1);
        if (tile == null) return;
        Zombie generator = ZombieFactory.createNewZombie(ZombieType.SUN_ZOMBIE, tile);
        generator.setSpeed(new Vector2(0f, 0f));
        gameData.spawnZombie(generator);
        generators.add(generator);
        secondsAlive.put(generator, 0f);
    }

    public void tick(CurrentGameData gameData, float delta) {
        if (gameData == null) return;
        List<Zombie> deadGenerators = new ArrayList<>();
        for (Zombie generator : generators) {
            if (!generator.isAlive()) {
                deadGenerators.add(generator);
                continue;
            }
            float alive = secondsAlive.getOrDefault(generator, 0f) + delta;
            secondsAlive.put(generator, alive);
            float interval = intervalSeconds(alive);
            float previous = alive - delta;
            if (Math.floor(alive / interval) > Math.floor(previous / interval)) {
                spawnGroundSun(generator);
            }
        }
        generators.removeAll(deadGenerators);
    }

    private void spawnGroundSun(Zombie generator) {
        Tile tile = generator.getTile();
        if (tile == null) return;
        Sun sun = new Sun(tile, 5.0f, SunType.NORMAL, true);
        sun.setOwner(SunOwner.ZOMBIE);
    }

    public boolean isGenerator(Zombie zombie) {
        return zombie != null && generators.contains(zombie);
    }

    public boolean hasAliveGenerator() {
        for (Zombie generator : generators) {
            if (generator != null && generator.isAlive()) return true;
        }
        return false;
    }

    private static float intervalSeconds(float secondsAlive) {
        return Math.max(MIN_INTERVAL_SECONDS, MAX_INTERVAL_SECONDS - (secondsAlive / RAMP_SECONDS));
    }
}
