package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.gameChapters.Chapter;

public abstract class MiniGameChapter extends Chapter {

    protected MiniGameChapter(String chapterName, int chapterNumber, boolean unlocked) {
        super(chapterName, chapterNumber, unlocked);
    }
}
