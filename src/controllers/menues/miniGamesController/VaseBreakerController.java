package controllers.menues.miniGamesController;

import controllers.GameEngine;
import factories.PlantFactory;
import factories.ZombieFactory;
import models.GeneralApp;
import models.Player;
import models.Vase;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.gameStrategies.miniGames.VaseBreaker;
import services.GameMechanismServices;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VaseBreakerController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;
    private final PlantFactory plantFactory = new PlantFactory();
    private final GameMechanismServices service = new GameMechanismServices();

    // 🌟 ذخیره کارت‌های گیاهی به دست آمده در دست کنترلر برای عدم تغییر کلاس استراتژی
    private final List<PlantType> hand = new ArrayList<>();

    private void refreshCurrentGame() {
        this.currentGameData = GeneralApp.getInstance().getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            if (gameEngine == null) {
                gameEngine = new GameEngine(currentGameData.getCurrGame());
            } else {
                gameEngine.setGame(currentGameData.getCurrGame());
            }
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) {
                player.getRamApp().setCurrentGame(currentGameData.getCurrGame());
            }
        }
    }

    private boolean ensureActiveGame() {
        refreshCurrentGame();
        return currentGameData != null && currentGameData.getCurrGame() != null;
    }

    public String breakVase(int x, int y) {
        if (!ensureActiveGame()) return "Error: No active game.";

        // در کانوکشن داک: x = ستون، y = سطر
        Tile tile = currentGameData.findTile(y, x);
        if (tile == null) {
            return "Error: Invalid location.";
        }

        // ۱. پیدا کردن کوزه به صورت دو لایه و امن
        Vase vase = null;
        try {
            // روش اول: بررسی مستقیم تایل (در صورت وجود متد getVase)
            java.lang.reflect.Method getVaseMethod = tile.getClass().getMethod("getVase");
            vase = (Vase) getVaseMethod.invoke(tile);
        } catch (Exception ignored) {
            // روش دوم (بک‌آپ): سرچ در لیست کل انتیتی‌های زنده زمین
            for (Entity entity : currentGameData.getCurrentLivingThings()) {
                if (entity instanceof Vase) {
                    Vase v = (Vase) entity;
                    if (v.getRow() == y && v.getColumn() == x) {
                        vase = v;
                        break;
                    }
                }
            }
        }

        if (vase == null) {
            return "Error: No vase found at this location.";
        }

        // ۲. حذف کوزه از نقشه و لیست بازی
        try {
            java.lang.reflect.Method setVaseMethod = tile.getClass().getMethod("setVase", Vase.class);
            setVaseMethod.invoke(tile, (Vase) null);
        } catch (Exception ignored) {}

        currentGameData.getCurrentLivingThings().remove(vase);

        // ۳. پردازش محتویات کوزه بر اساس نوع آن
        switch (vase.getType()) {
            case GARGANTUAR_VASE:
                ZombieType gargType = ZombieType.fromString("gargantuar");
                if (gargType == null) gargType = ZombieType.DEFAULT;
                Zombie gargantuar = ZombieFactory.createNewZombie(gargType, tile);
                setupZombiePosition(gargantuar, x, y);
                currentGameData.spawnZombie(gargantuar);
                return "You broke a GARGANTUAR VASE! A Gargantuar has emerged!";

            case PLANT_VASE:
                // انتخاب یک گیاه تصادفی از گیاهان مجاز یا پیش‌فرض
                List<PlantType> allowed = currentGameData.getChosenPlants();
                if (allowed == null || allowed.isEmpty()) {
                    allowed = Arrays.asList(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.REPEATER);
                }
                PlantType wonPlant = allowed.get((int) (Math.random() * allowed.size()));
                hand.add(wonPlant);
                return "You broke a PLANT VASE! Added " + wonPlant.getPlantName() + " to your hand.";

            case NORMAL:
            default:
                Zombie zombie = ZombieFactory.createNewZombie(ZombieType.DEFAULT, tile);
                setupZombiePosition(zombie, x, y);
                currentGameData.spawnZombie(zombie);
                return "You broke a NORMAL VASE! A zombie has spawned!";
        }
    }

    private void setupZombiePosition(Zombie zombie, int x, int y) {
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = x * 100 + 50;
            zombie.getPosition().y = y * 100 + 50;
        }
        zombie.setRow(y);
    }

    public String plantPlant(String plantName, int x, int y) {
        if (!ensureActiveGame()) return "Error: No active game.";

        Tile tile = currentGameData.findTile(y, x);
        if (tile == null) {
            return "Error: Invalid location.";
        }

        // پیدا کردن گیاه در دست بازیکن
        PlantType toPlant = null;
        for (PlantType pt : hand) {
            if (pt.getPlantName().equalsIgnoreCase(plantName) || pt.name().equalsIgnoreCase(plantName)) {
                toPlant = pt;
                break;
            }
        }

        if (toPlant == null) {
            return "Error: You do not have this plant in your hand!";
        }

        // مینی‌گیم کوزه‌شکنی: کاشت روی خانه‌هایی که کوزه نشکسته دارند مجاز نیست
        boolean tileHasVase = false;
        for (Entity entity : currentGameData.getCurrentLivingThings()) {
            if (entity instanceof Vase) {
                Vase v = (Vase) entity;
                if (v.getRow() == y && v.getColumn() == x) {
                    tileHasVase = true;
                    break;
                }
            }
        }

        if (tile.getPlant() != null || tileHasVase) {
            return "Error: This tile is already occupied!";
        }

        // اضافه کردن گیاه بدون نیاز به مصرف خورشید یا بررسی کول‌داون
        Plant newPlant = plantFactory.createNewPlant(toPlant);
        service.addPlant(newPlant, tile, currentGameData);
        hand.remove(toPlant);

        return "Planted " + toPlant.getPlantName() + " at row " + y + ", col " + x;
    }

    public String showHand() {
        if (hand.isEmpty()) {
            return "Your hand is currently empty. Shatter more green Plant Vases!";
        }
        StringBuilder sb = new StringBuilder("=== Plants in Hand ===\n");
        for (int i = 0; i < hand.size(); i++) {
            sb.append("[").append(i + 1).append("] ").append(hand.get(i).getPlantName()).append("\n");
        }
        return sb.toString();
    }

    public String showMap() {
        if (!ensureActiveGame()) return "No active game. Enter a chapter/level first.";
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return "Map is empty.";

        mapBuilder.append("Current Game Map (Vase Breaker):\n");
        mapBuilder.append("(M = mower ready | ~M = mower moving | X = mower used | V = Normal Vase | PV = Plant Vase | GV = Gargantuar Vase | P = plant | Z = zombie | _ = empty)\n");

        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row));
            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                String cell;

                if (tile == null) {
                    cell = "";
                } else {
                    StringBuilder cellBuilder = new StringBuilder();

                    // چک کردن وجود کوزه در این خانه
                    Vase tileVase = null;
                    for (Entity entity : currentGameData.getCurrentLivingThings()) {
                        if (entity instanceof Vase) {
                            Vase v = (Vase) entity;
                            if (v.getRow() == row && v.getColumn() == col) {
                                tileVase = v;
                                break;
                            }
                        }
                    }

                    if (tileVase != null) {
                        switch (tileVase.getType()) {
                            case GARGANTUAR_VASE: cellBuilder.append("GV"); break;
                            case PLANT_VASE: cellBuilder.append("PV"); break;
                            case NORMAL: default: cellBuilder.append("V"); break;
                        }
                    }

                    if (tile.getPlant() != null) {
                        cellBuilder.append("P");
                    }

                    if (tile.getZombies() != null && !tile.getZombies().isEmpty()) {
                        cellBuilder.append("Z");
                    }

                    cell = (cellBuilder.length() == 0) ? "_" : cellBuilder.toString();
                }

                cell = String.format("%-4s", cell);

                if (col >= models.Game.PLAYABLE_COLS) {
                    mapBuilder.append("(").append(cell).append(") ");
                } else {
                    mapBuilder.append("[").append(cell).append("] ");
                }
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    private String getLawnMowerMark(int row) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "[?  ] ";
        for (models.gameModels.entities.LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "[X  ] ";
                return mower.isActive() ? "[~M ] " : "[M  ] ";
            }
        }
        return "[X  ] ";
    }
}