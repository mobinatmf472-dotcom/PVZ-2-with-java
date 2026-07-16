package models.gameChapters.mminiGameChapters;

import models.gameChapters.Chapter;

public abstract class miniGameChapter extends Chapter {

    // به مینی‌گیم‌ها شماره‌های بالاتری می‌دهیم (مثل ۱۰۱، ۱۰۲) تا با فصل‌های داستانی تداخل نداشته باشند
    protected miniGameChapter(String chapterName, int chapterNumber, boolean unlocked) {
        super(chapterName, chapterNumber, unlocked);
    }
}