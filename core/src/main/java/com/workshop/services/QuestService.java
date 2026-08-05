package com.workshop.services;

import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.Game;
import com.workshop.models.enums.QuestEvent;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.quests.Quest;
import com.workshop.models.quests.QuestManager;

public final class QuestService {

    private QuestService() {}

   //dispatch for all quest events
    private static <T> String dispatch(QuestEvent event, T payload) {
        StringBuilder sb = new StringBuilder();
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            sb.append(quest.onEvent(event, payload));
        }
        return sb.toString();
    }

    public static String onSunCollected(int amount) {
        if (amount <= 0) return "";
        return dispatch(QuestEvent.SUN_COLLECTED, amount);
    }

    public static String onZombieKilled(Zombie zombie) {
        Chapter chapter = currentChapter();
        if (chapter != null) chapter.increaseKilledZombies(); // each chapter killing stat
        return dispatch(QuestEvent.ZOMBIE_KILLED, zombie);
    }

    // killed by lawn mover
    public static String onLawnMowerKill() {
        return dispatch(QuestEvent.LAWN_MOWER_KILL, null);
    }

    public static void onLevelLost() {
        dispatch(QuestEvent.LEVEL_LOST, null);
    }

    public static String onLevelWon(Game game) {
        return dispatch(QuestEvent.LEVEL_WON, game);
    }

    private static Chapter currentChapter() {
        try {
            return AdventureManager.getInstance().getCurrentChapter();
        } catch (Exception exception) {
            return null;
        }
    }
}
