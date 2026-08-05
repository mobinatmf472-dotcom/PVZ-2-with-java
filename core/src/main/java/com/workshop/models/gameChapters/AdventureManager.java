package com.workshop.models.gameChapters;

import com.workshop.models.*;

import java.util.ArrayList;
import java.util.List;

public class AdventureManager {

    private static AdventureManager instance;

    private final List<Chapter> chapters = new ArrayList<>();
    private Chapter currentChapter;
    private Game currentGame;

    private AdventureManager() {
        Chapter ancientEgypt = new AncientEgyptChapter();
        Chapter frozenCaves = new FrozenCavesChapter();
        Chapter bigWaveBeach = new BigWaveBeachChapter();
        Chapter darkAges = new DarkAgesChapter();

        ancientEgypt.setNextChapter(frozenCaves);
        frozenCaves.setNextChapter(bigWaveBeach);
        bigWaveBeach.setNextChapter(darkAges);

        chapters.add(ancientEgypt);
        chapters.add(frozenCaves);
        chapters.add(bigWaveBeach);
        chapters.add(darkAges);

        currentChapter = ancientEgypt;
    }

    public static AdventureManager getInstance() {
        if (instance == null) instance = new AdventureManager();
        return instance;
    }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public Chapter getCurrentChapter() {
        return currentChapter;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public Chapter findChapter(String name) {
        if (name == null) return null;
        for (Chapter chapter : chapters) {
            if (chapter.getChapterName().equalsIgnoreCase(name.trim())) return chapter;
        }
        return null;
    }

    public String enterChapter(String name) {
        Chapter chapter = findChapter(name);
        if (chapter == null) return "No chapter found with name: " + name;
        if (!chapter.isUnlocked())
            return "Chapter \"" + chapter.getChapterName() + "\" is locked! Finish the previous chapter first.";

        currentChapter = chapter;
        return enterLevel(chapter.getCurrentLevel());
    }

    public String enterChapter(String name, int level) {
        Chapter chapter = findChapter(name);
        if (chapter == null) return "No chapter found with name: " + name;
        if (!chapter.isUnlocked())
            return "Chapter \"" + chapter.getChapterName() + "\" is locked! Finish the previous chapter first.";

        currentChapter = chapter;
        return enterLevel(level);
    }

    public String enterLevel(int level) {
        if (currentChapter == null) return "No chapter selected!";
        if (level < 1 || level > Chapter.LEVELS_PER_CHAPTER)
            return "Level must be between 1 and " + Chapter.LEVELS_PER_CHAPTER;
        if (!currentChapter.isLevelUnlocked(level))
            return "Level " + level + " of " + currentChapter.getChapterName() + " is locked!";

        try {
            currentChapter.setCurrentLevel(level);
            currentGame = currentChapter.buildLevel(level);
        } catch (UnsupportedOperationException exception) {
            return exception.getMessage();
        }
        return "Entered " + currentChapter.getChapterName() + " - Level " + level;
    }

    public String completeCurrentLevel() {
        if (currentChapter == null) return "No chapter selected!";
        boolean finishedLastImplemented = currentChapter.getCurrentLevel() >= Chapter.IMPLEMENTED_LEVELS;
        currentChapter.completeCurrentLevel();

        if (finishedLastImplemented) {
            Chapter next = currentChapter.getNextChapter();
            if (next != null) {
                currentChapter = next;
                String enterMessage = enterLevel(1);
                return "Level 4 of this chapter does not exist yet!\n"
                        + "Chapter completed! " + next.getChapterName() + " Unlocked!\n"
                        + enterMessage;
            }
            return "Level 4 of this chapter does not exist yet!\n"
                    + "Congratulations! You finished all implemented adventure chapters!";
        }
        return "Level completed! You can now enter level " + currentChapter.getCurrentLevel()
                + " of " + currentChapter.getChapterName();
    }

    public String showChapters() {
        StringBuilder result = new StringBuilder("Adventure chapters:\n");
        for (Chapter chapter : chapters) {
            result.append(String.format("%d. %s [%s] - current level: %d, completed levels: %d%n",
                    chapter.getChapterNumber(),
                    chapter.getChapterName(),
                    chapter.isUnlocked() ? "UNLOCKED" : "LOCKED",
                    chapter.getCurrentLevel(),
                    chapter.getCompletedLevels()));
        }
        return result.toString();
    }
}
