package com.workshop.views;

import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.models.enums.commands.GameChapterMenuCommands;
import com.workshop.models.enums.messages.GameChapterMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class GameChapterMenuView implements MenuView {

    private final GameChaptersMenuController controller = new GameChaptersMenuController();

    @Override
    public void show() {
        System.out.println(GameChapterMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (GameChapterMenuCommands.SHOW_CHAPTERS.matches(input)) {
            System.out.println(controller.showChapters());
        }
        else if (GameChapterMenuCommands.ENTER_CHAPTER.matches(input)) {
            System.out.println(controller.enterChapter(input));
        }
        else if (GameChapterMenuCommands.ENTER_SCORE_GAME.matches(input)) {
            System.out.println(controller.enterScoreGame());
        }
        else if (GameChapterMenuCommands.COIN_WALLET.matches(input)) {
            System.out.println(controller.showCoinWallet());
        }
        else if (GameChapterMenuCommands.GEM_WALLET.matches(input)) {
            System.out.println(controller.showGemWallet());
        }
        else if (GameChapterMenuCommands.CHEAT_ADD_CURRENCY.matches(input)) {
            int amount = Integer.parseInt(GameChapterMenuCommands.CHEAT_ADD_CURRENCY.getGroup(input, "amount"));
            String type = GameChapterMenuCommands.CHEAT_ADD_CURRENCY.getGroup(input, "type");
            System.out.println(controller.cheatAddCurrency(type, amount));
        }
        else if (GameChapterMenuCommands.SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (GameChapterMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (GameChapterMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
