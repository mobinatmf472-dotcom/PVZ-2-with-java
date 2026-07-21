package services;

import models.Game;
import models.enums.messages.GameMechanismMessages;
import models.enums.messages.GameMenuMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.effects.Effect;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.Direction;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.TileType;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the long display strings for GameController (zombies info, map, plants status).
 * Extracted into a service so no class exceeds the 500-line limit required by the doc.
 */
public class GameInfoStringService {

    private final GameMechanismServices mechanismServices = new GameMechanismServices();

    /** Full info of all zombies on the lawn. */
    public String buildZombiesInfo(CurrentGameData currentGameData) {
        ArrayList<Zombie> zombies = currentGameData.getZombies();
        if (zombies == null || zombies.isEmpty()) return GameMenuMessages.NO_ZOMBIES_ON_GROUND.getFormatted();

        int currentTick = currentGameData.getElapsedTick();
        StringBuilder sb = new StringBuilder();
        for (Zombie zombie : new ArrayList<>(zombies)) {
            if (zombie == null) continue;
            sb.append(zombie.getType().getZombieName()).append(":\n");
            sb.append("position: ").append(zombie.getColumn()).append(", ").append(zombie.getRow()).append("\n");
            sb.append("health: ").append(zombie.getHp()).append("\n");
            sb.append("armor:\n");
            List<ArmorType> armors = zombie.getArmors();
            List<Integer> armorsHp = zombie.getArmorsHp();
            if (armors != null && armorsHp != null) {
                for (int index = 0; index < armors.size() && index < armorsHp.size(); index++) {
                    sb.append(armors.get(index).name().toLowerCase()).append(": ").append(armorsHp.get(index)).append("\n");
                }
            }
            sb.append("effects:\n");
            for (Effect effect : zombie.getEffects()) {
                if (effect == null) continue;
                sb.append(effect.getInfoLabel(currentTick)).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    /** The full game map with the legend guide. */
    public String buildMapText(CurrentGameData currentGameData) {
        Tile[][] grid = currentGameData.getGamePlay();
        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        StringBuilder mapBuilder = new StringBuilder();
        mapBuilder.append(GameMechanismMessages.MAP_GUIDE.getFormatted());
        for (int row = 0; row < grid.length; row++) {
            mapBuilder.append(mechanismServices.getLawnMowerMark(row, currentGameData));
            for (int col = 0; col < grid[row].length; col++) {
                String cell = String.format("%-4s", buildTileCell(grid[row][col]));
                if (col >= Game.PLAYABLE_COLS) mapBuilder.append("(").append(cell).append(") ");
                else mapBuilder.append("[").append(cell).append("] ");
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    private String buildTileCell(Tile tile) {
        if (tile == null) return "";
        StringBuilder cellBuilder = new StringBuilder();
        if (tile.hasGrave()) {
            switch (tile.getGrave().getBonus()) {
                case SUN_50: cellBuilder.append("G$"); break;
                case PLANT_FOOD: cellBuilder.append("GF"); break;
                default: cellBuilder.append("G"); break;
            }
        }
        if (tile.hasBarrel()) cellBuilder.append("B");
        if (tile.getPlant() != null) cellBuilder.append("P");
        int zombieCount = tile.getZombies().size();
        if (zombieCount == 1) cellBuilder.append("Z");
        else if (zombieCount > 1) cellBuilder.append(zombieCount).append("Z");
        String sunMark = sunMarkAt(tile);
        if (sunMark != null) cellBuilder.append(sunMark);
        return (cellBuilder.length() == 0) ? emptyMark(tile) : cellBuilder.toString();
    }

    private String emptyMark(Tile tile) {
        if (tile.getType() == TileType.SLIPPERY)
            return (tile.getSlipDirection() == Direction.UP) ? "/" : "\\";
        if (tile.getType() == TileType.WATER) return tile.isLowBeach() ? "@" : "~";
        if (tile.isLowBeach()) return "@";
        if (tile.getType() == TileType.NECROMANCY) return "&";
        return "_";
    }

    private String sunMarkAt(Tile tile) {
        if (tile == null || tile.getSuns() == null || tile.getSuns().isEmpty()) return null;
        boolean hasFallingSun = false;
        for (Sun sun : tile.getSuns()) {
            if (sun == null) continue;
            if (sun.isOnGround()) return "*";
            hasFallingSun = true;
        }
        return hasFallingSun ? "^" : null;
    }

    /** Status of the chosen plants plus current sun and tick. */
    public String buildPlantsStatusText(CurrentGameData currentGameData) {
        int currentSun = currentGameData.getSunAmount();
        int currentTick = currentGameData.getElapsedTick();

        StringBuilder sb = new StringBuilder();
        sb.append(GameMechanismMessages.PLANTS_STATUS_HEADER.getFormatted(currentSun, currentTick));
        List<PlantType> chosenPlants = currentGameData.getChosenPlants();
        if (chosenPlants == null || chosenPlants.isEmpty()) {
            sb.append(GameMechanismMessages.NO_PLANTS_CHOSEN.getFormatted());
        } else {
            for (PlantType plantType : chosenPlants) {
                sb.append(mechanismServices.buildPlantStatusText(plantType, currentSun, currentTick, currentGameData));
            }
        }
        return sb.toString();
    }
}
