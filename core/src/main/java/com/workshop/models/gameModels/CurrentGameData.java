package com.workshop.models.gameModels;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.entities.*;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.*;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.*;

public class CurrentGameData {
    private int sunAmount;
    // مقدارِ خورشیدِ اولیه‌ی همین مرحله (پیش از هر خرج‌کردن/جمع‌کردنی)؛ برای این نگه داشته
    // می‌شود که بعد از «ری‌استارت» (از منوی pause) خورشید به همین مقدار برگردد، نه صفر
    private int initialSunAmount = 50;
    private float elapsedTime;
    private float firstWaveStartTime= -1;
    private int plantFoodCount = 0;
    private int plantsLostCount = 0;

    private final ArrayList<Entity> currentLivingThings = new ArrayList<>();
    private final ArrayList<Plant> plants = new ArrayList<>();
    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Sun> sunsOnFloor = new ArrayList<>();
    private final ArrayList<IceWind> iceWinds = new ArrayList<>();
    private final List<PlantFoodDrop> plantFoodDrops = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<LawnMover> lawnMovers = new ArrayList<>();

    private int killedZombies;
    private int zombiesKilledInFirstColumn;
    private int zombiesKilledWithLawnMover;
    // مرحله‌ی ویژه‌ی Timed War: لحظه‌ی (elapsedTime) هر کشتنِ زامبی، برای حساب‌کردنِ «چند زامبی
    // در N ثانیه‌ی اخیر کشته شده» (پنجره‌ی رولینگ، نه یک ددلاینِ ثابتِ از ابتدای بازی)
    private final Deque<Float> recentZombieKillTimestamps = new ArrayDeque<>();
    // یک‌بار که ماموریتِ Timed War کامل شد (پنجره‌ی رولینگ به هدف رسید)، این فلگ برای همیشه
    // true می‌ماند، حتی اگر بعداً کشته‌های اخیر از پنجره خارج شوند
    private boolean timedWarMissionCompleted = false;
    private static CurrentGameData currentGameData;
    private Tile[][] gamePlay = new Tile[5][10];
    private Game currGame;
    private List<PlantType> chosenPlants;
    // پلنت‌های موقتی که با شکستن کوزه‌ی سبز تو مینی‌گیم Vase Breaker به‌دست میان (رایگان، بدون
    // کول‌داون/هزینه‌ی خورشید - برخلاف chosenPlants که پاکت‌های همیشگی نوار پایین هستن)
    private final List<PlantType> vaseHand = new ArrayList<>();
    private final List<ZombieType> zombieHand = new ArrayList<>();
    private List<PlantType> boostedPlantTypes = new ArrayList<>();
    private final Map<String, Float> lastPlantingTimes = new HashMap<>(); // was lastPlantingTicks (seconds now)
    private PlantType imitaterCopiedType = null;

    private final List<PlantType> plantedPlantTypes = new ArrayList<>();
    private final Set<Integer> plantedRows = new HashSet<>();
    private final Set<Integer> plantedCols = new HashSet<>();

    // داده‌های بازی  را مقداردهی اولیه می‌کند
    public CurrentGameData(Game game) {
        this.currGame = game;
        for (PlantType type : PlantType.values()) {
            lastPlantingTimes.put(type.getPlantName(), (float) -100000);
        }

        Tile[][] tiles = currGame.getGameplay();
        for (int index = 0; index < tiles.length; index++) {
            for (int innerIndex =0; innerIndex < tiles[0].length; innerIndex++) {
                Tile source = tiles[index][innerIndex];
                Tile copy = new Tile(source != null ? source.getType() : TileType.NORMAL, index, innerIndex);
                if (source != null) {
                    copy.setSlipDirection(source.getSlipDirection());
                    copy.setLeafy(source.isLeafy());
                    if (source.hasGrave()) copy.setGrave(new Grave());
                }
                gamePlay[index][innerIndex] = copy;
            }
        }
        for (int rowIndex = 0; rowIndex < gamePlay.length; rowIndex++) {
            registerEntity(new LawnMover(rowIndex, 50));
        }

        // clear stale queued messages left over from a previous game
        MESSAGE_QUEUE.setLength(0);

        currentGameData = this;
    }

    public void registerEntity(Entity entity) {
        if (entity == null || entity instanceof Tile) return;

        if (!currentLivingThings.contains(entity)) currentLivingThings.add(entity);

        if (entity instanceof Plant plant) {
            if (!plants.contains(plant)) plants.add(plant);
        } else if (entity instanceof Zombie zombie) {
            if (!zombies.contains(zombie)) zombies.add(zombie);
        } else if (entity instanceof Sun sun) {
            if (!sunsOnFloor.contains(sun)) sunsOnFloor.add(sun);
        } else if (entity instanceof PlantFoodDrop drop) {
            if (!plantFoodDrops.contains(drop)) plantFoodDrops.add(drop);
        } else if (entity instanceof Projectile projectile) {
            if (!projectiles.contains(projectile)) projectiles.add(projectile);
        } else if (entity instanceof LawnMover lawnMover) {
            if (!lawnMovers.contains(lawnMover)) lawnMovers.add(lawnMover);
        } else if (entity instanceof IceWind iceWind) {
            if (!iceWinds.contains(iceWind)) iceWinds.add(iceWind);
        }
    }

    // entity ها را از همه‌ی لیست‌های بازی حذف می‌کند
    public void unregisterEntity(Entity entity) {
        if (entity == null) return;

        currentLivingThings.remove(entity);

        if (entity instanceof Plant plant) {
            plants.remove(plant);
            if (plant.getTile() != null) plant.getTile().removePlant(plant);
        } else if (entity instanceof Zombie zombie) {
            zombies.remove(zombie);
            if (zombie.getPosition() != null) {
                Tile tile = findTile(zombie.getRow(), zombie.getColumn());
                if (tile != null) tile.removeZombie(zombie);
            }
        } else if (entity instanceof Sun sun) {
            sunsOnFloor.remove(sun);
            if (sun.getTile() != null) sun.getTile().removeSun(sun);
        } else if (entity instanceof PlantFoodDrop drop) {
            plantFoodDrops.remove(drop);
        } else if (entity instanceof Projectile projectile) {
            projectiles.remove(projectile);
        } else if (entity instanceof LawnMover lawnMover) {
            lawnMovers.remove(lawnMover);
        } else if (entity instanceof IceWind iceWind) {
            iceWinds.remove(iceWind);
        }
    }

    private static final StringBuilder MESSAGE_QUEUE = new StringBuilder();

    public static void postMessage(String message) {
        if (message == null || message.isEmpty()) return;
        MESSAGE_QUEUE.append(message);
        if (!message.endsWith("\n")) MESSAGE_QUEUE.append('\n');
    }

    public static String drainMessages() {
        if (MESSAGE_QUEUE.length() == 0) return "";
        String queued = MESSAGE_QUEUE.toString();
        MESSAGE_QUEUE.setLength(0);
        return queued;
    }

    // طبقِ درخواستِ کاربر: پیامِ «Collect plantfood!» باید مثلِ اعلانِ امتیازی (scoreAnnouncement)
    // یک کانالِ کاملاً جدا از پیام‌های عمومیِ بالا (که همیشه قرمز نشان داده می‌شوند) داشته باشد تا
    // بتواند سفید نشان داده شود؛ GameScreen هر فریم این را می‌خواند و روی messageLabel سفید می‌نویسد
    private static volatile boolean collectPlantFoodPending = false;

    public static void postCollectPlantFoodMessage() {
        collectPlantFoodPending = true;
    }

    public static boolean consumeCollectPlantFoodMessage() {
        if (!collectPlantFoodPending) return false;
        collectPlantFoodPending = false;
        return true;
    }

    public void spawnZombie(Zombie zombie) {
        if (zombie == null) return;
        if (GeneralApp.getCurrentPlayer() != null) {
            com.workshop.models.GeneralApp.getCurrentPlayer().unlockZombie(zombie.getType());
        }
        registerEntity(zombie);
        if (zombie.getPosition() != null) {
            Tile tile = findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null && !tile.getZombies().contains(zombie)) {
                tile.addZombie(zombie);
            }
        }
    }
    public void spawnPlant(Plant plant) {
        if ( plant == null) return;
        registerEntity( plant);
        if ( plant.getPosition() != null) {
            Tile tile = findTile( plant.getRow(), plant.getColumn());
            if (tile != null && !tile.getPlants().contains( plant)) {
                tile.addPlant(plant);
            }
        }
    }

    public void addProjectile(Projectile projectile) {
        registerEntity(projectile);
    }

    public void removeProjectile(Projectile projectile) {
        unregisterEntity(projectile);
    }

    public void addPlant(Plant plant) {
        registerEntity(plant);
    }

    public void cleanupDeadEntities() {
        for (Entity entity : new ArrayList<>(currentLivingThings)) {
            boolean shouldRemove = false;
            if (entity instanceof Living living && !living.isAlive()) shouldRemove = true;
            else if (entity instanceof Projectile projectile && projectile.isDestroyed()) shouldRemove = true;
            else if (entity instanceof LawnMover mover && mover.isDestroyed()) shouldRemove = true;
            else if (entity.getPosition() != null
                    && (entity.getPosition().x < -200 || entity.getPosition().x > 1200)) {
                shouldRemove = true;
            }

            if (shouldRemove) unregisterEntity(entity);
        }
    }

    // یک فریم بازی را به اندازهی delta ثانیه جلو می‌برد (جایگزین قدیمی tick())
    public void advance(float delta) {
        elapsedTime += delta;
        for (Entity entity : new ArrayList<>(currentLivingThings)) {
            entity.update(delta);
        }
        cleanupDeadEntities();
    }

    public Tile[][] getGamePlay() {
        return gamePlay;
    }

    public static CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public float getFirstWaveStartTime() {
        return firstWaveStartTime;
    }

    public void markFirstWaveStarted() {
        if (firstWaveStartTime < 0) firstWaveStartTime = elapsedTime;
    }

    public ArrayList<Entity> getCurrentLivingThings() {
        return currentLivingThings;
    }

    public Tile findTile(int row, int col) {
        if (row < 0 || row >= gamePlay.length || col < 0 || col >= gamePlay[0].length){
            return null;
        }
        return gamePlay[row][col];
    }

    public void setTile(int row, int col, Tile newTile) {
        if (row < 0 || row >= gamePlay.length || col < 0 || col >= gamePlay[0].length)  return;
        gamePlay[row][col] = newTile;
    }

    public ArrayList<Plant> getPlants() {
        return plants;
    }

    public ArrayList<Zombie> getZombies() {
        return zombies;
    }

    public void increaseSun(int increasingAmount) {
        sunAmount += increasingAmount;
    }

    public void decreaseSun(int decreasingAmount) {
        sunAmount -= decreasingAmount;
    }

    public int getSunAmount() {
        return sunAmount;
    }

    public int getInitialSunAmount() {
        return initialSunAmount;
    }

    public void increasePlantFood() {
        if (plantFoodCount < 3) plantFoodCount++;
    }

    public void decreasePlantFood() {
        if (plantFoodCount > 0) plantFoodCount--;
    }

    public int getPlantFoodCount() {
        return plantFoodCount;
    }

    public int getKilledZombies() {
        return killedZombies;
    }

    public void increaseKilledZombies() {
        killedZombies++;

        // مرحله‌ی ویژه‌ی Timed War: لحظه‌ی این کشتن را برای پنجره‌ی رولینگ ثبت می‌کنیم و اگر
        // هنوز ماموریت کامل نشده، چک می‌کنیم که آیا همین الان به هدف رسیده یا نه
        recentZombieKillTimestamps.addLast(elapsedTime);
        if (currGame != null && currGame.getSpecialLevelType() == SpecialLevelType.TIMED_WAR
                && !timedWarMissionCompleted) {
            pruneOldZombieKillTimestamps(currGame.getTimedWarDurationSeconds());
            if (recentZombieKillTimestamps.size() >= currGame.getTimedWarTargetKills()) {
                timedWarMissionCompleted = true;
            }
        }
    }

    // فقط زمان‌های کشتنی که از پنجره‌ی رولینگِ windowSeconds ثانیه‌ی اخیر بیرون افتاده‌اند را پاک می‌کند
    private void pruneOldZombieKillTimestamps(float windowSeconds) {
        float cutoff = elapsedTime - windowSeconds;
        while (!recentZombieKillTimestamps.isEmpty() && recentZombieKillTimestamps.peekFirst() < cutoff) {
            recentZombieKillTimestamps.pollFirst();
        }
    }

    // تعدادِ زامبیِ کشته‌شده در windowSeconds ثانیه‌ی اخیر (طبقِ elapsedTime همین CurrentGameData)؛
    // برای مرحله‌ی Timed War هم توسط منطقِ برد/باخت و هم توسطِ HUD (نوشته‌ی بالای صفحه) استفاده می‌شود
    public int getZombiesKilledInLastSeconds(float windowSeconds) {
        pruneOldZombieKillTimestamps(windowSeconds);
        return recentZombieKillTimestamps.size();
    }

    public boolean isTimedWarMissionCompleted() {
        return timedWarMissionCompleted;
    }

    public void setTimedWarMissionCompleted(boolean timedWarMissionCompleted) {
        this.timedWarMissionCompleted = timedWarMissionCompleted;
    }

    // برای سیو/لود: لیستِ خامِ زمان‌های کشتنِ اخیر (تا پنجره‌ی رولینگ بعدِ لودِ بازی هم درست بماند)
    public List<Float> getRecentZombieKillTimestampsSnapshot() {
        return new ArrayList<>(recentZombieKillTimestamps);
    }

    public void restoreRecentZombieKillTimestamps(List<Float> timestamps) {
        recentZombieKillTimestamps.clear();
        if (timestamps != null) recentZombieKillTimestamps.addAll(timestamps);
    }

    public int getPlantsLostCount() {
        return plantsLostCount;
    }

    public void increasePlantsLost() {
        plantsLostCount++;
    }

    public ArrayList<Sun> getSunsOnFloor() {
        return sunsOnFloor;
    }

    // جلوه‌های بصریِ «باد یخی» (فصل غارهای یخی) که هنوز روی صفحه فعال‌اند
    public ArrayList<IceWind> getIceWinds() {
        return iceWinds;
    }

    // غذاهای گیاهی که روی زمین افتاده‌اند و منتظر برداشته‌شدن توسط بازیکن‌اند
    public List<PlantFoodDrop> getPlantFoodDrops() {
        return plantFoodDrops;
    }

    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    public Game getCurrGame() {
        return currGame;
    }

    public void setCurrGame(Game currGame) {
        this.currGame = currGame;
    }

    public boolean hasChosen(PlantType plantType) {
        return chosenPlants != null && chosenPlants.contains(plantType);
    }

    public Map<String, Float> getLastPlantingTimes() {
        return lastPlantingTimes;
    }

    private boolean cooldownsRemoved = false;

    public boolean isCooldownsRemoved() {
        return cooldownsRemoved;
    }

    public void setCooldownsRemoved(boolean cooldownsRemoved) {
        this.cooldownsRemoved = cooldownsRemoved;
    }

    public List<LawnMover> getLawnMovers() {
        return lawnMovers;
    }

    public void setElapsedTime(float elapsedTime) {
        this.elapsedTime = elapsedTime;
    }
    public void setSunAmount(int sunAmount) { this.sunAmount = Math.max(0, sunAmount); }
    public void setInitialSunAmount(int initialSunAmount) { this.initialSunAmount = Math.max(0, initialSunAmount); }
    public void setPlantFoodCount(int plantFoodCount) { this.plantFoodCount = Math.max(0, plantFoodCount); }

    public boolean absorbPurchasedPlantFood(Player player) {
        if (player == null || player.getFoodEffectsHave() <= 0) return false;
        this.plantFoodCount = Math.min(3, this.plantFoodCount + player.getFoodEffectsHave());
        player.setFoodEffectsHave(0);
        return true;
    }
    public void setKilledZombies(int killedZombies) { this.killedZombies = Math.max(0, killedZombies); }
    public void setPlantsLostCount(int plantsLostCount) { this.plantsLostCount = Math.max(0, plantsLostCount); }
    public void setZombiesKilledWithLawnMover(int count) { this.zombiesKilledWithLawnMover = Math.max(0, count); }
    public void setZombiesKilledInFirstColumn(int count) { this.zombiesKilledInFirstColumn = Math.max(0, count); }
    public void clearLawnMovers() {
        for (LawnMover mover : new ArrayList<>(lawnMovers)) unregisterEntity(mover);
    }

    public void setChosenPlants(List<PlantType> chosenPlants) {
        this.chosenPlants = chosenPlants;
    }

    public void setBoostedPlantTypes(List<PlantType> boostedPlantTypes) {
        this.boostedPlantTypes = boostedPlantTypes;
    }

    public List<PlantType> getChosenPlants() {
        return chosenPlants;
    }

    /** لیست گیاهان موقتی حاصل از شکستن کوزه (مینی‌گیم Vase Breaker). */
    public List<PlantType> getVaseHand() {
        return vaseHand;
    }

    public List<ZombieType> getZombieHand() {
        return zombieHand;
    }

    public List<PlantType> getBoostedPlantTypes() {
        return boostedPlantTypes;
    }

    public boolean isBoosted(PlantType plantType) {
        return boostedPlantTypes != null && boostedPlantTypes.contains(plantType);
    }

    public PlantType getImitaterCopiedType() {
        return imitaterCopiedType;
    }

    public void setImitaterCopiedType(PlantType type) {
        this.imitaterCopiedType = type;
    }

    public int getZombiesKilledWithLawnMover() {
        return zombiesKilledWithLawnMover;
    }

    public void increaseZombiesKilledWithLawnMover() {
        zombiesKilledWithLawnMover++;
    }

    public void recordPlanting(PlantType type, int row, int col) {
        if (type != null) plantedPlantTypes.add(type);
        plantedRows.add(row);
        plantedCols.add(col);
    }

    public List<PlantType> getPlantedPlantTypes() { return plantedPlantTypes; }
    public Set<Integer> getPlantedRows() { return plantedRows; }
    public Set<Integer> getPlantedCols() { return plantedCols; }

    public int getZombiesKilledInFirstColumn() { return zombiesKilledInFirstColumn; }
    public void increaseZombiesKilledInFirstColumn() { zombiesKilledInFirstColumn++; }
}
