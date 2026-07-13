package models.quests.qusetReward;

import models.Player;
import models.gameModels.enums.PlantType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Unlockable: تغییر وضعیت یک گیاه (یا مرحله) از Locked به Available
 */
public class Unlockable implements Reward {
    private final PlantType plant; // اگر null باشد یک گیاه قفل تصادفی باز می‌شود (گیاه جدید شانسی)
    private final Random random = new Random();
    // to doooooooo

    public Unlockable(PlantType plant) {
        this.plant = plant;
    }

    @Override
    public String applyReward(Player player) {
        if (player == null) return "";
        PlantType toUnlock = plant;
        if (toUnlock == null) {
            List<PlantType> locked = new ArrayList<>();
            for (PlantType p : PlantType.values()) {
                if (!player.getOpenedPlants().contains(p)) locked.add(p);
            }
            if (locked.isEmpty()) return "All plants are already unlocked!";
            toUnlock = locked.get(random.nextInt(locked.size()));
        }
        if (!player.getOpenedPlants().contains(toUnlock)) {
            player.getOpenedPlants().add(toUnlock);
        }
        return "Plant '" + toUnlock.getPlantName() + "' unlocked!";
    }

    @Override
    public String describe() {
        return plant == null ? "A random new plant" : "Unlock '" + plant.getPlantName() + "'";
    }
    // to complete: باز کردن مرحله (level) هم طبق داک می‌تواند Unlockable باشد
}
