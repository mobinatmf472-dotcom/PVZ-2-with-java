package models.quests.qusetReward;

import models.Player;

public interface Reward {
    String applyReward(Player player);

    String describe();
}
