package com.workshop.models.quests.qusetReward;

import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;

import java.util.List;
import java.util.Random;

public class Inventory implements Reward {
    private final int seedPacketCount;
    private final Random random = new Random();

    public Inventory(int seedPacketCount) {
        this.seedPacketCount = seedPacketCount;
    }

    @Override
    public String applyReward(Player player) {
        if (player == null || seedPacketCount <= 0) return "";
        List<PlantType> pool = player.getOpenedPlants().isEmpty()
                ? List.of(PlantType.values())
                : List.copyOf(player.getOpenedPlants());
        for (int index = 0; index < seedPacketCount; index++) {
            player.getSeedPackets().add(pool.get(random.nextInt(pool.size())));
        }
        return seedPacketCount + " seed packets added to your inventory";
    }

    @Override
    public String describe() {
        return seedPacketCount + " Seed Packets";
    }
}
