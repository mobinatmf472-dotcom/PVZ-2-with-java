package com.workshop.controllers.menues;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.messages.GameChapterMenuMessages;

public class GameChaptersMenuController extends Menu {

    public String showChapters() {
        return new GameController().showChapters();
    }

    public String enterChapter(String command) {
        return new GameController().enterChapter(command);
    }

    public String enterScoreGame() {
        return new GameController().enterScoreGame();
    }

    public String showCoinWallet() {
        return GameChapterMenuMessages.COIN_AMOUNT.getFormatted(GeneralApp.getCurrentPlayer().getCoin());
    }

    public String showGemWallet() {
        return GameChapterMenuMessages.GEM_AMOUNT.getFormatted(GeneralApp.getCurrentPlayer().getGem());
    }

    public String cheatAddCurrency(String type, int amount) {
        Player player = GeneralApp.getCurrentPlayer();
        if (type.equalsIgnoreCase("coin")) {
            player.setCoin(player.getCoin() + amount);
        } else {
            player.setGem(player.getGem() + amount);
        }
        return GameChapterMenuMessages.CHEAT_APPLIED.getFormatted(amount, type);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
