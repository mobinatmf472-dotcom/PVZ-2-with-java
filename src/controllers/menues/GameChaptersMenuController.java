package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.enums.messages.GameChapterMenuMessages;

public class GameChaptersMenuController extends Menu {

    public String showChapters() {
        return new GameController().showChapters();
    }

    /** ورود به چپتر/مرحله — منطق اصلی در GameController است */
    public String enterChapter(String command) {
        return new GameController().enterChapter(command);
    }

    /** Score Game (MioPoint) - the real logic lives in GameController */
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
            // gem و diamond هر دو به جم اضافه می‌شوند
            player.setGem(player.getGem() + amount);
        }
        return GameChapterMenuMessages.CHEAT_APPLIED.getFormatted(amount, type);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}
