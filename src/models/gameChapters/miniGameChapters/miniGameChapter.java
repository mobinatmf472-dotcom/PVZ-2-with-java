package models.gameChapters.miniGameChapters;

import models.gameChapters.Chapter;

public abstract class miniGameChapter extends Chapter {

    protected miniGameChapter(String chapterName, int chapterNumber, boolean unlocked) {
        super(chapterName, chapterNumber, unlocked);
    }
}