package com.workshop.services;

import com.workshop.ObjectDTO.QuestProgressDTO;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.QuestCategory;
import com.workshop.models.quests.Quest;
import com.workshop.models.quests.QuestManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class QuestProgressService {

    public void saveQuestProgressToPlayer() {
        saveQuestProgressToPlayer(GeneralApp.getCurrentPlayer());
    }

    public void saveQuestProgressToPlayer(Player player) {
        if (player == null) return;
        List<QuestProgressDTO> snapshots = new ArrayList<>();
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (quest == null || quest.getQuestName() == null) continue;
            QuestProgressDTO dto = new QuestProgressDTO();
            dto.questName = quest.getQuestName();
            dto.category = quest.getCategory() != null ? quest.getCategory().name() : null;
            dto.progress = quest.getProgress();
            dto.targetAmount = quest.getTargetAmount();
            dto.completed = quest.isCompleted();
            dto.rewardApplied = quest.isRewardApplied();
            snapshots.add(dto);
        }
        player.setQuestProgress(snapshots);
        LocalDate dailyDate = QuestManager.getInstance().getLastDailyDate();
        player.setQuestDailyDate(dailyDate != null ? dailyDate.toString() : LocalDate.now().toString());
    }

    public void loadQuestProgressFromPlayer() {
        loadQuestProgressFromPlayer(GeneralApp.getCurrentPlayer());
    }

    public void loadQuestProgressFromPlayer(Player player) {
        QuestManager manager = QuestManager.getInstance();
        List<Quest> quests = manager.getQuests();


        for (Quest quest : quests) quest.reset();

        if (player == null || player.getQuestProgress() == null || player.getQuestProgress().isEmpty()) return;

        boolean sameDay = isToday(player.getQuestDailyDate());
        for (QuestProgressDTO dto : player.getQuestProgress()) {
            if (dto == null || dto.questName == null) continue;
            Quest quest = manager.findQuest(dto.questName);
            if (quest == null) continue;

            if (!sameDay && quest.getCategory() == QuestCategory.DAILY) continue;
            quest.restoreState(dto.progress, dto.completed, dto.rewardApplied);
        }

        if (sameDay) {
            try {
                manager.setLastDailyDate(LocalDate.parse(player.getQuestDailyDate()));
            } catch (Exception ignored) {
                // broken date -> today stays the reference date
            }
        }
    }

    private boolean isToday(String savedDate) {
        if (savedDate == null || savedDate.isBlank()) return false;
        try {
            return LocalDate.parse(savedDate).equals(LocalDate.now());
        } catch (Exception exception) {
            return false;
        }
    }
}
