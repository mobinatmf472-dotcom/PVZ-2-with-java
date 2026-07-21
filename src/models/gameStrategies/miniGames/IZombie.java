package models.gameStrategies.miniGames;

import factories.PlantFactory;
import factories.ZombieFactory;
import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IZombie implements GameStrategy {
    private final Game game;
    private boolean[] brainsEaten = new boolean[5];

    private final List<Zombie> sunGenerators = new ArrayList<>();
    private final Map<Zombie, Integer> generatorTicks = new HashMap<>();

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
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        gameData.clearLawnMovers();
        for (int i = 0; i < 5; i++) {
            brainsEaten[i] = false;
        }

        gameData.setSunAmount(150);

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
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

        for (int r = 0; r < 5; r++) {
            Zombie sunGenZombie = ZombieFactory.createNewZombie(ZombieType.BUCKET_HEAD, gameData.findTile(r, 9));
            gameData.spawnZombie(sunGenZombie);
            sunGenerators.add(sunGenZombie);
            generatorTicks.put(sunGenZombie, 0);
        }
    }

    @Override
    public String spawnZombies() {
        return "";
    }

    @Override
    public boolean checkWining() {
        for (boolean eaten : brainsEaten) {
            if (!eaten) return false;
        }
        return true;
    }

    @Override
    public String sunMaking() {
        return "";
    }

    @Override
    // هر تیک منطق مینی‌گیم I, Zombie مثل خورده‌شدن مغزها و برد و باخت را بررسی می‌کند
    public void onTick() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        List<Zombie> deadGenerators = new ArrayList<>();
        for (Zombie gen : sunGenerators) {
            if (!gen.isAlive()) {
                deadGenerators.add(gen);
                continue;
            }

            int ticksAlive = generatorTicks.getOrDefault(gen, 0) + 1;
            generatorTicks.put(gen, ticksAlive);

            int interval = Math.max(100, 300 - (ticksAlive / 15));
            if (ticksAlive % interval == 0) {
                gameData.increaseSun(25);
            }
        }
        sunGenerators.removeAll(deadGenerators);

        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive() && zombie.getColumn() <= 0) {
                int r = zombie.getRow();
                if (r >= 0 && r < 5 && !brainsEaten[r]) {
                    brainsEaten[r] = true;
                    gameData.unregisterEntity(zombie);
                }
            }
        }

        if (gameData.getZombies().isEmpty() && gameData.getSunAmount() < 50) {
            game.setGameOver(true);
        }
    }

    @Override
    public void handleSurroundingEffect() {
    }

    public static int getZombiePrice(ZombieType type) {
        return ZOMBIE_PRICES.getOrDefault(type, 50);
    }

    public boolean[] getBrainsEaten() {
        return brainsEaten;
    }
    public void setBrainsEaten(boolean[] brainsEaten) {
        this.brainsEaten = brainsEaten;
    }
}