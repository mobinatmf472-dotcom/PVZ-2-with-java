package com.workshop.controllers.menues.miniGamesController;

import com.workshop.controllers.GameEngine;
import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Vase;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.services.GameMechanismServices;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.workshop.models.enums.messages.VaseBreakerMessages;
import com.workshop.models.enums.messages.GameMenuMessages;

public class VaseBreakerController {
    private CurrentGameData currentGameData;
    private GameEngine gameEngine;
    private final PlantFactory plantFactory = new PlantFactory();
    private final GameMechanismServices service = new GameMechanismServices();

    // the found seed packets in hand and access
    private final List<PlantType> hand = new ArrayList<>();
    private final List<Float> tickadded = new ArrayList<>();

    private String getLawnMowerMark(int row) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "(?   ) ";
        for (LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "(X   ) ";
                return mower.isActive() ? "(~M  ) " : "(M   ) ";
            }
        }
        return "(X   ) "; // it is gone
    }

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

    public GameEngine getGameEngine() {
        ensureActiveGame();
        return gameEngine;
    }

    public CurrentGameData getCurrentGameData() {
        ensureActiveGame();
        return currentGameData;
    }

    /** لیست گیاهان تو دست (بعد از حذف اونایی که منقضی شدن) - برای UI گرافیکی. */
    public List<PlantType> getHandList() {
        while (hand.size() != 0 && currentGameData != null) {
            if (currentGameData.getElapsedTime() - tickadded.getFirst() >= 10.0f) {
                tickadded.remove(0);
                hand.remove(0);
            } else {
                break;
            }
        }
        return new ArrayList<>(hand);
    }

    public String breakVase(int xPosition, int yPosition) {
        if (!ensureActiveGame()) return VaseBreakerMessages.NO_ACTIVE_GAME.getFormatted();
        Tile tile = currentGameData.findTile(yPosition, xPosition);
        if (tile == null) {
            return VaseBreakerMessages.INVALID_LOCATION.getFormatted();
        }
        Vase vase = findVaseAt(tile, xPosition, yPosition);
        if (vase == null) return VaseBreakerMessages.NO_VASE_FOUND.getFormatted();
        removeVaseFromTile(tile, vase);
        switch (vase.getType()) {
            case GARGANTUAR_VASE:
                ZombieType gargType = ZombieType.fromString("gargantuar");
                if (gargType == null) gargType = ZombieType.DEFAULT;
                Zombie gargantuar = ZombieFactory.createNewZombie(gargType, tile);
                setupZombiePosition(gargantuar, xPosition, yPosition);
                currentGameData.spawnZombie(gargantuar);
                return VaseBreakerMessages.GARGANTUAR_VASE_BROKEN.getFormatted();
            case PLANT_VASE:
                List<PlantType> allowed = currentGameData.getChosenPlants();
                if (allowed == null || allowed.isEmpty()) {
                    allowed = Arrays.asList(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.REPEATER);
                }
                PlantType wonPlant = allowed.get((int) (Math.random() * allowed.size()));
                hand.add(wonPlant);
                tickadded.add(currentGameData.getElapsedTime());
                return VaseBreakerMessages.PLANT_VASE_BROKEN.getFormatted(wonPlant.getPlantName());
            case NORMAL:
            default:
                Zombie zombie = ZombieFactory.createNewZombie(ZombieType.DEFAULT, tile);
                setupZombiePosition(zombie, xPosition, yPosition);
                currentGameData.spawnZombie(zombie);
                return VaseBreakerMessages.NORMAL_VASE_BROKEN.getFormatted();
        }
    }

    private void setupZombiePosition(Zombie zombie, int xPosition, int yPosition) {
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = xPosition * 100 + 50;
            zombie.getPosition().y = yPosition * 100 + 50;
        }
        zombie.setRow(yPosition);
    }

    public String plantPlant(String plantName, int xPosition, int yPosition) {
        if (!ensureActiveGame()) return VaseBreakerMessages.NO_ACTIVE_GAME.getFormatted();

        while (hand.size() != 0) {
            if (currentGameData.getElapsedTime() - tickadded.getFirst() >= 10.0f) {
                tickadded.remove(0);
                hand.remove(0);
            }
            else
                break;
        }

        Tile tile = currentGameData.findTile(yPosition, xPosition);
        if (tile == null) {
            return VaseBreakerMessages.INVALID_LOCATION.getFormatted();
        }

        PlantType toPlant = null;
        for (PlantType pt : hand) {
            if (pt.getPlantName().equalsIgnoreCase(plantName) || pt.name().equalsIgnoreCase(plantName)) {
                toPlant = pt;
                break;
            }
        }

        if (toPlant == null) return VaseBreakerMessages.PLANT_NOT_IN_HAND.getFormatted();

        boolean tileHasVase = false;
        for (Entity entity : currentGameData.getCurrentLivingThings()) {
            if (entity instanceof Vase) {
                Vase vase = (Vase) entity;
                if (vase.getRow() == yPosition && vase.getColumn() == xPosition) {
                    tileHasVase = true;
                    break;
                }
            }
        }

        if (tile.getPlant() != null || tileHasVase) {
            return VaseBreakerMessages.TILE_OCCUPIED.getFormatted();
        }

        Plant newPlant = plantFactory.createNewPlant(toPlant);
        service.addPlant(newPlant, tile, currentGameData);
        tickadded.remove(hand.indexOf(toPlant));
        hand.remove(toPlant);

        return VaseBreakerMessages.PLANTED.getFormatted(toPlant.getPlantName(), yPosition, xPosition);
    }

    public String showHand() {
        while (hand.size() != 0) {
            if (currentGameData.getElapsedTime() - tickadded.getFirst() >= 10.0f) {
                tickadded.remove(0);
                hand.remove(0);
            }
            else
                break;
        }
        if (hand.isEmpty()) return VaseBreakerMessages.HAND_EMPTY.getFormatted();

        StringBuilder sb = new StringBuilder("=== Plants in Hand ===\n");
        for (int index = 0; index < hand.size(); index++) {
            sb.append("[").append(index + 1).append("] ").append(hand.get(index).getPlantName()).append("\n");
        }
        return sb.toString();
    }

    public String showMap() {
        if (!ensureActiveGame()) return GameMenuMessages.NO_ACTIVE_GAME.getFormatted();
        StringBuilder mapBuilder = new StringBuilder();
        Tile[][] grid = currentGameData.getGamePlay();

        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        mapBuilder.append("Current Game Map (Vase Breaker):\n");
        mapBuilder.append("(M = mower ready | ~M = mower moving | X = mower used | V = Normal Vase | PV = Plant Vase" +
                " | GV = Gargantuar Vase | P = plant | Z = zombie | _ = empty)\n");
        mapBuilder.append("Entities sharing one tile are shown together, e.g. [VZ  ] = a zombie standing on a vase.\n");
        mapBuilder.append("Columns shown with ( ) are the mower column and the zombie spawn column, not planting" +
                " tiles.\n");

        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(getLawnMowerMark(row));
            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                String cell;
                if (tile == null) {
                    cell = "";
                } else {
                    StringBuilder cellBuilder = new StringBuilder();
                    // is there a vase
                    Vase tileVase = tile.getVase();
                    if (tileVase != null) {
                        switch (tileVase.getType()) {
                            case GARGANTUAR_VASE: cellBuilder.append("GV"); break;
                            case PLANT_VASE: cellBuilder.append("PV"); break;
                            case NORMAL: default: cellBuilder.append("V"); break;
                        }
                    }
                    if (tile.getPlant() != null) cellBuilder.append("P");
                    if (tile.getZombies() != null && !tile.getZombies().isEmpty()) cellBuilder.append("Z");
                    cell = (cellBuilder.length() == 0) ? "_" : cellBuilder.toString();
                }
                cell = String.format("%-4s", cell);
                if (col >= com.workshop.models.Game.PLAYABLE_COLS) {
                    mapBuilder.append("(").append(cell).append(") ");
                } else {
                    mapBuilder.append("[").append(cell).append("] ");
                }
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    private Vase findVaseAt(Tile tile, int col, int row) {
        try {
            java.lang.reflect.Method m = tile.getClass().getMethod("getVase");
            return (Vase) m.invoke(tile);
        } catch (Exception ignored) {
            for (Entity entity : currentGameData.getCurrentLivingThings()) {
                if (entity instanceof Vase) {
                    Vase v = (Vase) entity;
                    if (v.getRow() == row && v.getColumn() == col) return v;
                }
            }
        }
        return null;
    }
    private void removeVaseFromTile(Tile tile, Vase vase) {
        try {
            java.lang.reflect.Method m = tile.getClass().getMethod("setVase", Vase.class);
            m.invoke(tile, (Vase) null);
        } catch (Exception ignored) {}
        currentGameData.getCurrentLivingThings().remove(vase);
    }
}
