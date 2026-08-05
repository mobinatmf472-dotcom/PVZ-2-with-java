package com.workshop.models.quests.qusetReward;

import com.workshop.models.Player;

public interface Reward {
    String applyReward(Player player);

    String describe();
}
