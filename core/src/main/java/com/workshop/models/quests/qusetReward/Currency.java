package com.workshop.models.quests.qusetReward;

import com.workshop.models.Player;

public class Currency implements Reward {
    private final int increasingCoins;
    private final int increasingGems;

    public Currency(int increasingCoins, int increasingGems) {
        this.increasingCoins = increasingCoins;
        this.increasingGems = increasingGems;
    }

    @Override
    public String applyReward(Player player) {
        if (player == null) return "";
        if (increasingCoins > 0) player.setCoin(player.getCoin() + increasingCoins);
        if (increasingGems > 0) player.setGem(player.getGem() + increasingGems);
        return describe() + " added to your profile";
    }

    @Override
    public String describe() {
        StringBuilder sb = new StringBuilder();
        if (increasingCoins > 0) sb.append(increasingCoins).append(" Coins");
        if (increasingGems > 0) {
            if (sb.length() > 0) sb.append(" + ");
            sb.append(increasingGems).append(" Gems");
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }
}
