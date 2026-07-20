package models.gameModels;

import controllers.GameEngine;
import models.Game;
import models.gameModels.entities.*;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.tiles.*;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.TileType;
import models.gameStrategies.NormalGame;

import java.util.*;

public class CurrentGameData {
    private int sunAmount;
    private int elapsedTick;
    // tick at which the first wave started; -1 means it has not started yet (used by quest "Quick Action")
    private int firstWaveStartTick = -1;
    /** تعداد غذای گیاه موجود در اینونتوری بازیکن */
    private int plantFoodCount = 0;
    /** تعداد گیاهان از دست رفته در این مرحله (برای مرحله ویژه «از دست نده») */
    private int plantsLostCount = 0;

    // ==========================================================
    // 🌟 سیستم مرکزی چرخه حیات (Entity Lifecycle System)
    // این لیست‌ها فقط از طریق registerEntity / unregisterEntity تغییر می‌کنند.
    // هیچ جای دیگری از پروژه نباید مستقیم add/remove کند.
    // ==========================================================
    private final ArrayList<Entity> currentLivingThings = new ArrayList<>();
    private final ArrayList<Plant> plants = new ArrayList<>();
    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Sun> sunsOnFloor = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<LawnMover> lawnMovers = new ArrayList<>();

    private ArrayList<Plant> implantedPlants;
    private Map<Plant, Integer> killsByPlant;
    private int killedZombies;
    private ArrayList<Plant> usedPlantsNumber = new ArrayList<>();
    private int ZombiesKilledInFirstColumn;
    private int ZombiesKilledWithLawnMover;
    private static CurrentGameData currentGameData;
    private Tile[][] gamePlay = new Tile[5][10];
    private Game currGame;
    private List<PlantType> chosenPlants;
    private List<PlantType> boostedPlantTypes = new ArrayList<>();
    private final Map<String, Integer> lastPlantingTicks = new HashMap<>();

    // ردیابی کاشت‌های این مرحله برای کوئست‌ها (نوع گیاهان کاشته‌شده و سطر/ستون‌های استفاده‌شده)
    private final List<PlantType> plantedPlantTypes = new ArrayList<>();
    private final Set<Integer> plantedRows = new HashSet<>();
    private final Set<Integer> plantedCols = new HashSet<>();

    public CurrentGameData(Game game) {
        this.currGame = game;
        for (PlantType type : PlantType.values()) {
            // 🌟 مقدار خیلی منفی یعنی «هیچ‌وقت کاشته نشده» تا اول بازی کارت‌ها آماده باشند
            lastPlantingTicks.put(type.getPlantName(), -100000);
        }

        // 🌟 معماری جدید تایل: به جای ۶ تا instanceof، یک کپی ساده با همان TileType و ویژگی‌ها
        // (row/col هم ست می‌شود که در کپی قبلی فراموش شده بود و تایل‌ها همه خودشان را (0,0) می‌دانستند)
        Tile[][] tiles = currGame.getGameplay();
        for (int i = 0; i < tiles.length; i++) {
            for (int j =0; j < tiles[0].length; j++) {
                Tile source = tiles[i][j];
                Tile copy = new Tile(source != null ? source.getType() : TileType.NORMAL, i, j);
                if (source != null) {
                    copy.setSlipDirection(source.getSlipDirection());
                    copy.setLeafy(source.isLeafy());
                    if (source.hasGrave()) copy.setGrave(new Grave());
                }
                gamePlay[i][j] = copy;
            }
        }
        // \ud83c\udf1f ماشین چمن‌زنی: یکی در انتهای مسیر هر ردیف (x = -100 یعنی یک تایل بعد از ستون 0؛
        // مبدا مختصات بالا-چپ است و زامبی‌ها به سمت x کمتر حرکت می‌کنند)
        for (int r = 0; r < gamePlay.length; r++) {
            registerEntity(new LawnMover(r, 50)); // سرعت جارو: 50 پیکسل بر تیک
        }

        currentGameData = this;
    }

    // ==========================================================
    // ورود و خروج موجودیت‌ها — تنها نقطه‌های ورود/خروج بازی
    // ==========================================================

    /**
     * تنها نقطه ورود یک Entity به بازی.
     * بر اساس نوع واقعی‌اش، هم به لیست تخصصی خودش و هم به currentLivingThings اضافه می‌شود.
     * idempotent است؛ چند بار صدا زدن باعث تکراری شدن نمی‌شود.
     */
    public void registerEntity(Entity entity) {
        if (entity == null || entity instanceof Tile) return; // تایل‌ها موجودیت داخل لیست‌ها نیستند

        if (!currentLivingThings.contains(entity)) currentLivingThings.add(entity);

        if (entity instanceof Plant plant) {
            if (!plants.contains(plant)) plants.add(plant);
        } else if (entity instanceof Zombie zombie) {
            if (!zombies.contains(zombie)) zombies.add(zombie);
        } else if (entity instanceof Sun sun) {
            if (!sunsOnFloor.contains(sun)) sunsOnFloor.add(sun);
        } else if (entity instanceof Projectile projectile) {
            if (!projectiles.contains(projectile)) projectiles.add(projectile);
        } else if (entity instanceof LawnMover lawnMover) {
            if (!lawnMovers.contains(lawnMover)) lawnMovers.add(lawnMover);
        }
    }

    /**
     * تنها نقطه خروج یک Entity از بازی.
     * از همه لیست‌ها و در صورت نیاز از تایل مربوطه هم حذف می‌شود.
     */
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
        } else if (entity instanceof Projectile projectile) {
            projectiles.remove(projectile);
        } else if (entity instanceof LawnMover lawnMover) {
            lawnMovers.remove(lawnMover);
        }
    }

    /** ورود زامبی به زمین (اسپان): ثبت در لیست‌ها + قرار گرفتن روی تایل، همه یکجا */
    // ================== central gameplay message queue ==================
    // MVC: nothing outside the views may print. Models/services queue their
    // messages here and the GameEngine drains the queue into the tick output
    // right after each update phase, so messages keep their real order.
    private static final StringBuilder MESSAGE_QUEUE = new StringBuilder();

    /** Queue a gameplay message instead of printing it. */
    public static void postMessage(String message) {
        if (message == null || message.isEmpty()) return;
        MESSAGE_QUEUE.append(message);
        if (!message.endsWith("\n")) MESSAGE_QUEUE.append('\n');
    }

    /** Drain queued messages; called by the GameEngine after each update phase. */
    public static String drainMessages() {
        if (MESSAGE_QUEUE.length() == 0) return "";
        String queued = MESSAGE_QUEUE.toString();
        MESSAGE_QUEUE.setLength(0);
        return queued;
    }

    public void spawnZombie(Zombie zombie) {
        if (zombie == null) return;
        // Seeing a zombie unlocks it for the player's menus (list of zombies the player has seen)
        if (models.GeneralApp.getCurrentPlayer() != null) {
            models.GeneralApp.getCurrentPlayer().unlockZombie(zombie.getType());
        }
        registerEntity(zombie);
        if (zombie.getPosition() != null) {
            Tile tile = findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null && !tile.getZombies().contains(zombie)) {
                tile.addZombie(zombie);
            }
        }
    }
// where to use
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

    /** اضافه شدن پرتابه — به صورت خودکار از سازنده Projectile صدا زده می‌شود */
    public void addProjectile(Projectile projectile) {
        registerEntity(projectile);
    }

    /** حذف پرتابه — به صورت خودکار از Projectile.destroy() صدا زده می‌شود */
    public void removeProjectile(Projectile projectile) {
        unregisterEntity(projectile);
    }

    public void addPlant(Plant plant) {
        registerEntity(plant);
    }

    /**
     * جاروبگر ایمنی: هر موجودی که مرده/نابود شده ولی هنوز در لیست‌ها مانده، حذف می‌شود.
     * در انتهای هر tick() صدا زده می‌شود تا هیچ چیزی جا نماند.
     */
    public void cleanupDeadEntities() {
        for (Entity entity : new ArrayList<>(currentLivingThings)) {
            boolean shouldRemove = false;
            if (entity instanceof Living living && !living.isAlive()) shouldRemove = true;
            else if (entity instanceof Projectile projectile && projectile.isDestroyed()) shouldRemove = true;
            else if (entity instanceof LawnMover mover && mover.isDestroyed()) shouldRemove = true;
            // 🌟 موجوداتی که کاملا از زمین خارج شده‌اند (زمین: ۱۰ ستون × ۱۰۰ پیکسل)
            // حاشیه ۲۰۰ پیکسلی برای موجوداتی که کمی بیرون زمین معنا دارند (مثل ماشین چمن‌زنی آماده یا زامبی تازه اسپاون‌شده)
            else if (entity.getPosition() != null
                    && (entity.getPosition().x < -200 || entity.getPosition().x > 1200)) {
                shouldRemove = true;
            }

            if (shouldRemove) unregisterEntity(entity);
        }
    }

    /**
     * یک تیک کامل بازی: جلو بردن زمان + آپدیت همه موجودات + پاکسازی مرده‌ها.
     * روی «کپی» لیست حرکت می‌کنیم تا اضافه/کم شدن موجودات وسط آپدیت خطا ندهد.
     */
    public String tick() {
        elapsedTick++;
        StringBuilder output = new StringBuilder();
        for (Entity entity : new ArrayList<>(currentLivingThings)) {
            String result = entity.update();
            if (result != null && !result.isEmpty()) output.append(result);
        }
        cleanupDeadEntities();
        return output.toString();
    }

    // ==========================================================
    // گترها و متدهای قبلی
    // ==========================================================

    public Tile[][] getGamePlay() {
        return gamePlay;
    }

    public static CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public int getElapsedTick() {
        return elapsedTick;
    }

    public int getFirstWaveStartTick() {
        return firstWaveStartTick;
    }

    /** records the first-wave start tick; only the first call has any effect */
    public void markFirstWaveStarted() {
        if (firstWaveStartTick < 0) firstWaveStartTick = elapsedTick;
    }

    public ArrayList<Entity> getCurrentLivingThings() {
        return currentLivingThings;
    }

    /** پیدا کردن تایل به صورت امن؛ اگر مختصات خارج از زمین باشد null برمی‌گرداند */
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

    // ============================================================
    // غذای گیاه (Plant Food)
    // ============================================================
    public void increasePlantFood() {
        // Doc: the player can store at most 3 plant foods at the same time
        if (plantFoodCount < 3) plantFoodCount++;
    }

    public void decreasePlantFood() {
        if (plantFoodCount > 0) plantFoodCount--;
    }

    public int getPlantFoodCount() {
        return plantFoodCount;
    }

    // ============================================================
    // آمار مرحله (برای مراحل ویژه)
    // ============================================================
    /** تعداد زامبی‌های کشته‌شده در این مرحله (نبرد زمان‌دار) */
    public int getKilledZombies() {
        return killedZombies;
    }

    public void increaseKilledZombies() {
        killedZombies++;
    }

    /** تعداد گیاهان از دست رفته در این مرحله (مرحله ویژه «از دست نده») */
    public int getPlantsLostCount() {
        return plantsLostCount;
    }

    public void increasePlantsLost() {
        plantsLostCount++;
    }

    public ArrayList<Sun> getSunsOnFloor() {
        return sunsOnFloor;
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

    public Map<String, Integer> getLastPlantingTicks() {
        return lastPlantingTicks;
    }

    // 🌟 چیت remove-cooldown: وقتی true باشد، در کل این دور بازی کول‌داون گیاهان صفر می‌ماند (نه فقط یک بار ریست)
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

    public void setElapsedTick(int elapsedTick) {
        this.elapsedTick = elapsedTick;
    }
    public void setSunAmount(int sunAmount) { this.sunAmount = Math.max(0, sunAmount); }
    public void setPlantFoodCount(int plantFoodCount) { this.plantFoodCount = Math.max(0, plantFoodCount); }

    /**
     * Shop-bought plant foods enter this game's storage (max 3) and are removed
     * from the player. Plant food never carries over from one game to the next:
     * this data object dies with the game, so unused foods are simply lost.
     * @return true when at least one food was absorbed (caller should persist the player)
     */
    public boolean absorbPurchasedPlantFood(models.Player player) {
        if (player == null || player.getFoodEffectsHave() <= 0) return false;
        this.plantFoodCount = Math.min(3, this.plantFoodCount + player.getFoodEffectsHave());
        player.setFoodEffectsHave(0);
        return true;
    }
    public void setKilledZombies(int killedZombies) { this.killedZombies = Math.max(0, killedZombies); }
    public void setPlantsLostCount(int plantsLostCount) { this.plantsLostCount = Math.max(0, plantsLostCount); }
    public void setZombiesKilledWithLawnMover(int count) { this.ZombiesKilledWithLawnMover = Math.max(0, count); }
    public void setZombiesKilledInFirstColumn(int count) { this.ZombiesKilledInFirstColumn = Math.max(0, count); }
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



    public List<PlantType> getBoostedPlantTypes() {
        return boostedPlantTypes;
    }

    /** آیا این نوع گیاه در این مرحله بوست شده است؟ */
    public boolean isBoosted(PlantType plantType) {
        return boostedPlantTypes != null && boostedPlantTypes.contains(plantType);
    }

    public int getZombiesKilledWithLawnMover() {
        return ZombiesKilledWithLawnMover;
    }

    public void increaseZombiesKilledWithLawnMover() {
        ZombiesKilledWithLawnMover++;
    }

    // ================== متدهای آماری کوئست‌ها ==================

    /** ثبت هر کاشت گیاه (برای کوئست‌های تقارن، ستون/سطر خالی، خانواده‌ها و...) */
    public void recordPlanting(PlantType type, int row, int col) {
        if (type != null) plantedPlantTypes.add(type);
        plantedRows.add(row);
        plantedCols.add(col);
    }

    public List<PlantType> getPlantedPlantTypes() { return plantedPlantTypes; }
    public Set<Integer> getPlantedRows() { return plantedRows; }
    public Set<Integer> getPlantedCols() { return plantedCols; }

    /** کشتن زامبی در ستون اول ردیفی که چمن‌زن ندارد (کوئست «تقریبا پیروز») */
    public int getZombiesKilledInFirstColumn() { return ZombiesKilledInFirstColumn; }
    public void increaseZombiesKilledInFirstColumn() { ZombiesKilledInFirstColumn++; }
}
