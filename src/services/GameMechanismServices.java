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
        // 🌟 ستون آخر (ایندکس 9) فرضی است و فقط جای ورود زامبی‌هاست؛ کاشت در آن ممنوع
        if (tile == null || tile.getCol() >= Game.PLAYABLE_COLS) return false;

        // روی خانه‌ای که زامبی دارد (حتی چند زامبی) نمی‌شود کاشت
        if (!tile.getZombies().isEmpty()) {
            // Hot Potato may be planted on a tile with frozen zombie(s): it melts their ice
            if (plant.getPlantType() == models.gameModels.enums.PlantType.HOT_POTATO) {
                for (models.gameModels.entities.zombies.Zombie z : tile.getZombies()) {
                    for (models.gameModels.effects.Effect e : z.getEffects()) {
                        if (e instanceof models.gameModels.effects.ZombieFrozen) return true;
                    }
                }
            }
            return false;
        }

        // Grave tiles: only Grave Buster may be planted there (it eats that grave)
        if (tile.hasGrave()) return plant.getPlantType() == models.gameModels.enums.PlantType.GRAVE_BUSTER;
        // Grave Buster is only meaningful on a grave tile
        if (plant.getPlantType() == models.gameModels.enums.PlantType.GRAVE_BUSTER) return false;
        if (tile.hasBarrel()) return false; // barrel tile is not plantable (like grave)

        // قانون آب (فصل ساحل موج بزرگ): روی خانه آبی فقط گیاه آبی (تگ WATER مثل Lily Pad و Tangle Kelp)
        // مستقیم کاشته می‌شود؛ بقیه گیاهان باید Lily Pad زیرشان باشد
        if (tile.getType() == TileType.WATER) {
            boolean hasLilyPadUnder = false;
            for (Plant p : tile.getPlants()) {
                if (p.hasTag(PlantTag.LILY_PAD)) { hasLilyPadUnder = true; break; }
            }
            if (!hasLilyPadUnder && !plant.hasTag(PlantTag.WATER)) return false;
        }
        // گیاه مخصوص آب را نمی‌شود روی زمین خشک کاشت
        else if (plant.hasTag(PlantTag.WATER)) return false;

        // خانه بدون گیاه همیشه قابل کاشت است
        if (tile.getPlants().isEmpty()) return true;

        // Hot Potato: its whole purpose is being planted on a fully frozen plant to thaw it
        if (plant.getPlantType() == models.gameModels.enums.PlantType.HOT_POTATO) {
            for (Plant p : tile.getPlants()) {
                if (p.getFrozenEffect() != null) return true; // any ice level counts
            }
        }

        Plant topPlant = tile.getTopPlant();

        // Pea Pod: کاشت گیاه هم‌نوع روی خودش تا سقف ۵ عدد
        if (plant.hasTag(PlantTag.STACK) && plant.hasTag(PlantTag.PEA)
                && topPlant.getPlantType() == plant.getPlantType()) {
            return tile.countPlantsOfType(plant.getPlantType()) < 5;
        }

        // به جز Pea Pod، دو گیاه هم‌نوع روی هم مجاز نیست (مثلا Pumpkin روی Pumpkin)
        if (tile.countPlantsOfType(plant.getPlantType()) > 0) return false;

        // قانون داک: دو گیاه فقط وقتی روی هم کاشته می‌شوند که
        // گیاه زیری (مثل Lily Pad یا Pumpkin) اجازه کاشتِ روی خودش را بدهد
        // یا گیاه جدید (مثل Pumpkin) قابلیت کاشته شدن روی بقیه را داشته باشد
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
            for (int i = 0; i < tile.getPlants().size(); i++) {
                Plant plant = tile.getPlants().get(i);
                String name = (plant.getSpect() != null) ? plant.getSpect().getName()
                        : (plant.getPlantType() != null ? plant.getPlantType().getPlantName() : "Unknown Plant");

                String position = "";
                if (tile.getPlants().size() > 1) {
                    if (i == 0) position = " (bottom)";
                    else if (i == tile.getPlants().size() - 1) position = " (top)";
                }

                sb.append("  ").append(i + 1).append(") ").append(name).append(position).append("\n");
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
            for (int i = 0; i < tile.getZombies().size(); i++) {
                Zombie zombie = tile.getZombies().get(i);
                sb.append("  ").append(i + 1).append(") ").append(zombie.getType()).append("\n");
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
