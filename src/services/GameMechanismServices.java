package services;

import models.Game;
import models.GeneralApp;
import models.enums.MenuMode;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.TileType;

public class GameMechanismServices {

    public void addPlant(Plant plant , Tile tile, CurrentGameData currentGameData){
        tile.addPlant(plant);
        plant.setTile(tile);
        currentGameData.addPlant(plant);
    }

    public boolean tileIsOutOfWorld(Tile tile){
        return tile == null || tile.getCol() >= Game.PLAYABLE_COLS;
    }

    public boolean checkCanPlant(Plant plant, Tile tile){
        if (tile == null || tile.getCol() >= Game.PLAYABLE_COLS) return false;

        if (!tile.getZombies().isEmpty()) {
            // Hot Potato may be planted on a tile with frozen zombie(s): it melts their ice
            if (plant.getPlantType() == models.gameModels.enums.PlantType.HOT_POTATO) {
                for (models.gameModels.entities.zombies.Zombie zombie : tile.getZombies()) {
                    for (models.gameModels.effects.Effect effect : zombie.getEffects()) {
                        if (effect instanceof models.gameModels.effects.ZombieFrozen) return true;
                    }
                }
            }
            return false;
        }

        // Grave tiles: only Grave Buster may be planted there (it eats that grave)
        if (tile.hasGrave()) return plant.getPlantType() == models.gameModels.enums.PlantType.GRAVE_BUSTER;
        if (plant.getPlantType() == models.gameModels.enums.PlantType.GRAVE_BUSTER) return false;
        if (tile.hasBarrel()) return false; // barrel tile is not plantable (like grave)

        if (tile.getType() == TileType.WATER) {
            boolean hasLilyPadUnder = false;
            for (Plant tilePlant : tile.getPlants()) {
                if (tilePlant.hasTag(PlantTag.LILY_PAD)) { hasLilyPadUnder = true; break; }
            }
            if (!hasLilyPadUnder && !plant.hasTag(PlantTag.WATER)) return false;
        }
        //water plant can not be planted on dry field
        else if (plant.hasTag(PlantTag.WATER)) return false;

        if (tile.getPlants().isEmpty()) return true;

        if (plant.getPlantType() == models.gameModels.enums.PlantType.HOT_POTATO) {
            for (Plant tilePlant : tile.getPlants()) {
                if (tilePlant.getFrozenEffect() != null) return true; // any ice level counts
            }
        }

        Plant topPlant = tile.getTopPlant();

        if (plant.hasTag(PlantTag.STACK) && plant.hasTag(PlantTag.PEA)
                && topPlant.getPlantType() == plant.getPlantType()) {
            return tile.countPlantsOfType(plant.getPlantType()) < 5;
        }

        if (tile.countPlantsOfType(plant.getPlantType()) > 0) return false;

        //can plant on the other if plant have one of the bellow
        return topPlant.hasTag(PlantTag.CAN_OTHERS_PLANT_ON_THIS)
                || plant.hasTag(PlantTag.CAN_PLANT_ON_OTHERS);
    }

    public void removePlant(Plant plant, Tile tile, CurrentGameData gameData) {
        // حذف فیزیکی از خانه
        if (tile != null) tile.removePlant(plant);

        // 🌟 حذف منطقی از همه لیست‌ها فقط از طریق سیستم مرکزی چرخه حیات
        gameData.unregisterEntity(plant);
    }

    public boolean canPlant(int currentSun,
                            int sunCost,
                            int currentTick,
                            int lastPlantedTick,
                            int cooldownDurationTicks) {
        return currentSun >= sunCost &&
            currentTick - lastPlantedTick >= cooldownDurationTicks;
    }

    public int getRemainingCooldownTicks(int currentTick,
                                         int lastPlantedTick,
                                         int cooldownDurationTicks) {
        int elapsedTicks = currentTick - lastPlantedTick;
        return Math.max(0, cooldownDurationTicks - elapsedTicks);
    }

    public boolean hasEnoughSun(int currentSun, int sunCost) {
        return currentSun >= sunCost;
    }
    public boolean isCooldownFinished(int currentTick,
                                      int lastPlantedTick,
                                      int cooldownDurationTicks) {
        return currentTick - lastPlantedTick >= cooldownDurationTicks;
    }

    // طبق داک، show tile status باید «همه» گیاهان و «همه» زامبی‌های خانه را نشان دهد
    public String getFormattedTileStatus(Tile tile) {

        StringBuilder sb = new StringBuilder();
        sb.append("Tile Status at (").append(tile.getRow()).append(", ").append(tile.getCol()).append(")\n");
        sb.append("----------------------------\n");

        // 1. اطلاعات کلی تایل
        sb.append("Tile:\n");
        sb.append("  - Has Sun: ").append(!tile.getSuns().isEmpty() ? "Yes" : "No").append("\n");
        sb.append("  - Plants Count: ").append(tile.getPlants().size()).append("\n");
        sb.append("  - Zombies Count: ").append(tile.getZombies().size()).append("\n\n");

        // 2. اطلاعات همه گیاهان این خانه (از پایین به بالا)
        sb.append("Plants:\n");
        if (tile.getPlants().isEmpty()) {
            sb.append("  - None\n");
        } else {
            for (int index = 0; index < tile.getPlants().size(); index++) {
                Plant plant = tile.getPlants().get(index);
                String name = (plant.getSpect() != null) ? plant.getSpect().getName()
                        : (plant.getPlantType() != null ? plant.getPlantType().getPlantName() : "Unknown Plant");

                String position = "";
                if (tile.getPlants().size() > 1) {
                    if (index == 0) position = " (bottom)";
                    else if (index == tile.getPlants().size() - 1) position = " (top)";
                }

                sb.append("  ").append(index + 1).append(") ").append(name).append(position).append("\n");
                sb.append("     - HP: ").append(plant.getHp()).append("\n");
                sb.append("     - State: ").append(plant.getState()).append("\n");
                sb.append("     - Sun Cost: ").append(plant.getSunCost()).append("\n");
                if (plant.getEffects() != null && !plant.getEffects().isEmpty()) {
                    sb.append("     - Active Effects: ").append(plant.getEffects().size()).append(" effects applied\n");
                }
            }
        }
        sb.append("\n");

        // 3. اطلاعات همه زامبی‌های این خانه (چند زامبی می‌توانند همزمان روی یک خانه باشند)
        sb.append("Zombies:\n");
        if (tile.getZombies().isEmpty()) {
            sb.append("  - None\n");
        } else {
            for (int index = 0; index < tile.getZombies().size(); index++) {
                Zombie zombie = tile.getZombies().get(index);
                sb.append("  ").append(index + 1).append(") ").append(zombie.getType()).append("\n");
                sb.append("     - HP: ").append(zombie.getHp()).append("\n");
                sb.append("     - State: ").append(zombie.getZombieState()).append("\n");
                sb.append("     - Speed: ")
                    .append(zombie.getSpeed() != null ? zombie.getSpeed().x + ", " + zombie.getSpeed().y : "0, 0")
                    .append("\n");                sb.append("     - DPS: ").append(zombie.getEatDps()).append("\n");
                sb.append("     - Hypnotized: ").append(zombie.isHypnotized() ? "Yes" : "No").append("\n");
                if (zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                    sb.append("     - Armor: ").append(zombie.getArmors()).append("\n");
                }
            }
        }

        return sb.toString();
    }


}
