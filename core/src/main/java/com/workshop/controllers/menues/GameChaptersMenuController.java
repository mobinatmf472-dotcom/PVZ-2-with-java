package com.workshop.controllers.menues;

import com.workshop.models.enums.MenuMode;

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

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
