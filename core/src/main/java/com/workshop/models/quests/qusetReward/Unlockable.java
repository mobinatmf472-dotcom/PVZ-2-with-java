package com.workshop.models.quests.qusetReward;

import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Unlockable implements Reward {
    private final PlantType plant;
    private final Random random = new Random();

    public Unlockable(PlantType plant) {
        this.plant = plant;
    }

    @Override
    public String applyReward(Player player) {
        if (player == null) return "";
        PlantType toUnlock = plant;
        if (toUnlock == null) {
            List<PlantType> locked = new ArrayList<>();
            for (PlantType plantType : PlantType.values()) {
                if (!player.getOpenedPlants().contains(plantType)) locked.add(plantType);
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
}
