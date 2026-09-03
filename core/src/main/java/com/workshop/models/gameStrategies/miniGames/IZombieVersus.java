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

public class IZombieVersus implements GameStrategy {

    public static final float MATCH_DURATION_SECONDS = 120f;
    public static final int ZOMBIE_START_SUN = 150;
    public static final int PLANT_START_SUN = 100;
    public static final int SUN_PER_REGEN = 25;
    public static final float PLANT_SUN_INTERVAL = 5f;

    public static final int ZOMBIE_SPAWN_MIN_COL = 5;

    public static final String WINNER_ZOMBIES = "ZOMBIES";
    public static final String WINNER_PLANTS = "PLANTS";

    public static final List<PlantType> PLANT_HAND = new ArrayList<>(List.of(
            PlantType.PEASHOOTER, PlantType.SNOW_PEA, PlantType.WALL_NUT, PlantType.REPEATER));

    public static final List<ZombieType> ZOMBIE_HAND = new ArrayList<>(List.of(
            ZombieType.DEFAULT, ZombieType.BUCKET_HEAD, ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO));

    private final Game game;
    private final boolean[] brainsEaten = new boolean[5];
    private final SunGeneratorZombies sunGenerators = new SunGeneratorZombies();

    private int plantSun = PLANT_START_SUN;
    private float plantSunTimer = 0f;
    private float elapsedSeconds = 0f;

    private String winner = null; // WINNER_ZOMBIES یا WINNER_PLANTS
    private String reason = "";
    private boolean couchPlayMode = false;

    public IZombieVersus(Game game) {
        this.game = game;
    }

    @Override
    public void setUpSurrounding() {
        if (game == null) return;
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        gameData.clearLawnMovers();
        sunGenerators.clear();
        for (int i = 0; i < 5; i++) brainsEaten[i] = false;

        gameData.setSunAmount(ZOMBIE_START_SUN);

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
        for (int rowIndex = 0; rowIndex < Game.ROWS; rowIndex++) {
            sunGenerators.spawnRow(gameData, rowIndex);
        }
        IZombie.ensureSunProducerInFirstColumn(gameData);
    }

    @Override
    public void spawnZombies() {

    }

    @Override
    public void sunMaking() {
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
        sunGenerators.tick(gameData, delta);
        tickPlantSunRegen(delta);
        tickBrainCrossings(gameData);
        if (couchPlayMode) checkCouchPlayWin(gameData);
        else checkStandardWin(gameData);
    }

    private void tickPlantSunRegen(float delta) {
        plantSunTimer += delta;
        while (plantSunTimer >= PLANT_SUN_INTERVAL) {
            plantSunTimer -= PLANT_SUN_INTERVAL;
            plantSun += SUN_PER_REGEN;
        }
    }

    private void tickBrainCrossings(CurrentGameData gameData) {
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive() && zombie.getColumn() <= 0) {
                int rowIndex = zombie.getRow();
                if (rowIndex >= 0 && rowIndex < 5 && !brainsEaten[rowIndex]) {
                    brainsEaten[rowIndex] = true;
                    gameData.unregisterEntity(zombie);
                }
            }
        }
    }

    private void checkStandardWin(CurrentGameData gameData) {
        if (allBrainsEaten()) {
            winner = WINNER_ZOMBIES;
            reason = "All brains were eaten!";
        } else if (getRemainingSeconds() <= 0f) {
            winner = WINNER_PLANTS;
            reason = "Time is up - the plants survived!";
        } else if (!sunGenerators.hasAliveGenerator() && allPlacedZombiesDead(gameData)
                && gameData.getSunAmount() < cheapestZombiePrice()) {
            winner = WINNER_PLANTS;
            reason = "Zombies ran out of sun and forces!";
        }
    }

    private void checkCouchPlayWin(CurrentGameData gameData) {
        boolean allZombiesDead = true;
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.isAlive()) allZombiesDead = false;
            if (zombie.isAlive() && zombie.getColumn() < 1) {
                winner = WINNER_ZOMBIES;
                reason = "A zombie crossed the red line!";
                return;
            }
        }
        if (!sunGenerators.hasAliveGenerator() && gameData.getSunAmount() < 100 && allZombiesDead) {
            winner = WINNER_PLANTS;
            reason = "All sun generators were destroyed!";
        }
    }

    public void setCouchPlayMode(boolean v) { couchPlayMode = v; }

    public boolean hasAliveSunGenerator() { return sunGenerators.hasAliveGenerator(); }

    @Override
    public boolean checkWining() {
        return winner != null;
    }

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
        zombie.setGlowing(false);
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = col * 100 + 50;
            zombie.getPosition().y = row * 100 + 50;
        }
        zombie.setRow(row);
        gameData.spawnZombie(zombie);
        return "";
    }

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

    private boolean allPlacedZombiesDead(CurrentGameData gameData) {
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie != null && zombie.isAlive() && !sunGenerators.isGenerator(zombie)) return false;
        }
        return true;
    }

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


    public int getPlantSun() {
        return plantSun;
    }

    public void addPlantSun(int amount) {
        plantSun += amount;
    }

    public String getWinner() {
        return winner;
    }

    public String getReason() {
        return reason;
    }

    public static int cheapestZombiePrice() {
        int cheapest = Integer.MAX_VALUE;
        for (ZombieType type : ZOMBIE_HAND) {
            cheapest = Math.min(cheapest, IZombie.getZombiePrice(type));
        }
        return cheapest == Integer.MAX_VALUE ? 50 : cheapest;
    }
}
