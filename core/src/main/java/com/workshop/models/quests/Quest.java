package com.workshop.models.quests;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.QuestCategory;
import com.workshop.models.enums.QuestCondition;
import com.workshop.models.enums.QuestEvent;
import com.workshop.models.enums.QuestPriority;
import com.workshop.models.quests.qusetReward.Reward;
import com.workshop.services.NewsService;

public class Quest {
    private final String questName;
    private final QuestCategory category;
    private final QuestPriority priority;
    private final QuestCondition condition;
    private final QuestVariable variable;
    private final Reward reward;
    private final int targetAmount;

    private int progress = 0;
    private boolean completed = false;
    private boolean rewardApplied = false;

    public Quest(String questName, QuestCategory category, QuestPriority priority,
                 QuestCondition condition, QuestVariable variable, Reward reward, int targetAmount) {
        this.questName = questName;
        this.category = category;
        this.priority = priority;
        this.condition = condition;
        this.variable = variable;
        this.reward = reward;
        this.targetAmount = Math.max(1, targetAmount);
    }

    public String getQuestName() { return questName; }
    public QuestCategory getCategory() { return category; }
    public QuestPriority getPriority() { return priority; }
    public QuestCondition getCondition() { return condition; }
    public QuestVariable getVariable() { return variable; }
    public Reward getReward() { return reward; }
    public int getTargetAmount() { return targetAmount; }
    public int getProgress() { return progress; }
    public boolean isCompleted() { return completed; }
    public boolean isRewardApplied() { return rewardApplied; }

    /**
     * برگرداندن وضعیتِ سیوشده‌ی کوئست هنگام لودِ پیشرفت بازیکن.
     * پاداش دوباره اعمال نمی‌شود، چون قبلا در همان لحظه‌ی کامل‌شدن به بازیکن داده شده است.
     */
    public void restoreState(int savedProgress, boolean savedCompleted, boolean savedRewardApplied) {
        this.progress = Math.max(0, Math.min(targetAmount, savedProgress));
        this.completed = savedCompleted || this.progress >= targetAmount;
        this.rewardApplied = savedRewardApplied || this.completed;
    }

    public String getDescription() { return condition.describe(variable); }

    public <T> String onEvent(QuestEvent event, T payload) {
        return condition == null ? "" : condition.onEvent(this, event, payload);
    }

    public String addProgress(int amount) {
        if (completed || amount <= 0) return "";
        progress += amount;
        if (progress >= targetAmount) {
            progress = targetAmount;
            completed = true;
            return checkCompleted();
        }
        return "";
    }

    public String syncProgress(int value) {
        if (completed) return "";
        progress = Math.max(progress, Math.min(targetAmount, Math.max(0, value)));
        if (progress >= targetAmount) {
            completed = true;
            return checkCompleted();
        }
        return "";
    }

    public String markCompleted() {
        if (completed) return "";
        progress = targetAmount;
        completed = true;
        return checkCompleted();
    }

    private String checkCompleted() {
        if (!completed || rewardApplied) return "";
        rewardApplied = true;
        Player player = GeneralApp.getCurrentPlayer();

        if (player != null) {
            if (category == QuestCategory.DAILY) player.increaseDailyQuestsDone();
            else player.increaseOtherQuestsDone();
        }
        String rewardMsg = (player != null && reward != null) ? reward.applyReward(player) : "";
        String completionMsg = "Quest '" + questName + "' completed! Reward: "
                + (reward != null ? reward.describe() : "-")
                + (rewardMsg.isEmpty() ? "" : " (" + rewardMsg + ")");
        NewsService.addNews("Quest Completed!", completionMsg);
        return completionMsg + "\n";
    }

    public void reset() {
        progress = 0;
        completed = false;
        rewardApplied = false;
    }

    public String statusLine() {
        String box = completed ? "[DONE]" : "[" + progress + "/" + targetAmount + "]";
        return box + " (" + priority.getDisplayName() + ") " + questName
                + " -> " + getDescription()
                + " | Reward: " + (reward != null ? reward.describe() : "-");
    }
}
