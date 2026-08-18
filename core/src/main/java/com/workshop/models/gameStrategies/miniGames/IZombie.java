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
    private final Game game;
    private boolean[] brainsEaten = new boolean[5];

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
        for (int index = 0; index < 5; index++) {
            brainsEaten[index] = false;
        }

        gameData.setSunAmount(150);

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

        for (int rowIndex = 0; rowIndex < 5; rowIndex++) {
            Zombie sunGenZombie = ZombieFactory.createNewZombie(ZombieType.BUCKET_HEAD, gameData.findTile(rowIndex, 9));
            gameData.spawnZombie(sunGenZombie);
            sunGenerators.add(sunGenZombie);
            generatorSeconds.put(sunGenZombie, 0f);
        }
    }

    @Override
    public void spawnZombies() {
    }

    @Override
    public boolean checkWining() {
        for (boolean eaten : brainsEaten) {
            if (!eaten) return false;
        }

        // اگر بازیکن بازی را برده باشد، مقادیر لازم ثبت می‌شود
        // در صورت نیاز به ذخیره موفقیت‌ها، این مورد از سوی موتور بازی (GameEngine) کنترل می‌شود.
        return true;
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

        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive() && zombie.getColumn() <= 0) {
                int rowIndex = zombie.getRow();
                if (rowIndex >= 0 && rowIndex < 5 && !brainsEaten[rowIndex]) {
                    brainsEaten[rowIndex] = true;
                    gameData.unregisterEntity(zombie);
                }
            }
        }

        if (gameData.getZombies().isEmpty() && gameData.getSunAmount() < 50) {
            game.setGameOver(true);
        }
    }

    @Override
    public void handleSurroundingEffect(float delta) {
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

    // متد دیگر static نیست و لیست گیاهان را مستقیماً از آبجکت game می‌گیرد
    public static List<PlantType> giveIZombiePlants () {
        List<PlantType> plantTypes = new ArrayList<>(GeneralApp.getInstance().getAllPlants());

        plantTypes.removeIf(plant ->
            plant.getFamily() == PlantCategory.SUN_PRODUCER || plant.getFirstHp() == 0
        );

        return plantTypes;
    }
}
