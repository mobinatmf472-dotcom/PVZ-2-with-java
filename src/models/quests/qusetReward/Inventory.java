package models.quests.qusetReward;

import models.Player;
import models.gameModels.enums.PlantType;

import java.util.List;
import java.util.Random;

/**
 * Inventory: اضافه کردن آیتم‌های مصرفی مثل بسته‌های بذر (Seed Packet) به انبار کاربر
 */
public class Inventory implements Reward {
    private final int seedPacketCount;
    private final Random random = new Random();

    public Inventory(int seedPacketCount) {
        this.seedPacketCount = seedPacketCount;
    }

    @Override
    public String applyReward(Player player) {
        if (player == null || seedPacketCount <= 0) return "";
        // پک دانه از بین گیاهان باز شده‌ی کاربر (و اگر خالی بود از همه گیاهان) انتخاب می‌شود
        List<PlantType> pool = player.getOpenedPlants().isEmpty()
                ? List.of(PlantType.values())
                : List.copyOf(player.getOpenedPlants());
        for (int i = 0; i < seedPacketCount; i++) {
            player.getSeedPackets().add(pool.get(random.nextInt(pool.size())));
        }
        return seedPacketCount + " seed packets added to your inventory";
    }

    @Override
    public String describe() {
        return seedPacketCount + " Seed Packets";
    }
}
