package com.workshop.services;

import com.workshop.ObjectDTO.ChapterProgressDTO;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;

public class AdventureProgressService {

    public void saveAdventureProgressToPlayer() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return;

        AdventureManager manager = AdventureManager.getInstance();
        for (Chapter chapter : manager.getChapters()) {
            ChapterProgressDTO dto = new ChapterProgressDTO();
            dto.chapterName = chapter.getChapterName();
            dto.completedLevels = chapter.getCompletedLevels();
            dto.unlocked = chapter.isUnlocked();
            dto.killedZombies = chapter.getKilledZombies();
            player.getChapterProgress().put(chapter.getChapterName(), dto);
        }
    }

    public void loadAdventureProgressFromPlayer() {
        Player player = GeneralApp.getCurrentPlayer();

        // 🌟 باگ‌فیکس سیو: AdventureManager سینگلتون است؛ اگر قبل از لود ریست نشود،
        // چپترهای بازشده‌ی بازیکنِ قبلی به حساب بازیکنِ بعدی سیو می‌شود.
        resetAdventureProgress();

        if (player == null || player.getChapterProgress() == null || player.getChapterProgress().isEmpty()) return;

        AdventureManager manager = AdventureManager.getInstance();
        for (Chapter chapter : manager.getChapters()) {
            ChapterProgressDTO dto = player.getChapterProgress().get(chapter.getChapterName());
            if (dto == null) continue;

            chapter.setCompletedLevels(dto.completedLevels);
            chapter.setUnlocked(dto.unlocked);
            chapter.setKilledZombies(dto.killedZombies);
            chapter.setCurrentLevel(Math.min(Chapter.IMPLEMENTED_LEVELS, dto.completedLevels + 1));
        }
    }

    /** برگرداندن چپترها به حالت پیش‌فرض (فقط چپتر اول باز است). */
    public void resetAdventureProgress() {
        AdventureManager manager = AdventureManager.getInstance();
        for (Chapter chapter : manager.getChapters()) {
            chapter.setCompletedLevels(0);
            chapter.setCurrentLevel(1);
            chapter.setKilledZombies(0);
            chapter.setUnlocked(chapter.getChapterNumber() <= 1);
        }
    }
}
