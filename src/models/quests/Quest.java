package models.quests;

import models.GeneralApp;
import models.Player;
import models.enums.QuestCategory;
import models.enums.QuestCondition;
import models.enums.QuestEvent;
import models.enums.QuestPriority;
import models.quests.qusetReward.Reward;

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

    /** توضیح شرط تکمیلی با مقادیر متغیرها */
    public String getDescription() { return condition.describe(variable); }

    /**
     * هندل رویداد به صورت polymorphic توسط خود اینام شرط (بدون switch-case).
     * خروجی: پیام کامل شدن کوئست یا رشته خالی.
     */
    public <T> String onEvent(QuestEvent event, T payload) {
        return condition == null ? "" : condition.onEvent(this, event, payload);
    }

    /** پیشرفت تدریجی (مثل کشتن زامبی، جمع خورشید)؛ در صورت رسیدن به هدف، پاداش اعمال می‌شود */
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

    /** sync progress to a computed value (mid-game quests like Pro Plant Player / Only Cactus) */
    public String syncProgress(int value) {
        if (completed) return "";
        progress = Math.max(progress, Math.min(targetAmount, Math.max(0, value)));
        if (progress >= targetAmount) {
            completed = true;
            return checkCompleted();
        }
        return "";
    }

    /** برای کوئست‌های شرطی (مثل بردن مرحله با شرایط خاص) */
    public String markCompleted() {
        if (completed) return "";
        progress = targetAmount;
        completed = true;
        return checkCompleted();
    }

    /** اگر کوئست کامل شده باشد، پاداش را (فقط یک بار) اعمال می‌کند */
    private String checkCompleted() {
        if (!completed || rewardApplied) return "";
        rewardApplied = true;
        Player player = GeneralApp.getCurrentPlayer();

        // 🌟 شمارش کوئست‌های انجام‌شده برای لیدربرد (روزانه و غیرروزانه جدا — طبق داک)
        if (player != null) {
            if (category == QuestCategory.DAILY) player.increaseDailyQuestsDone();
            else player.increaseOtherQuestsDone();
        }
        String rewardMsg = (player != null && reward != null) ? reward.applyReward(player) : "";
        return "Quest '" + questName + "' completed! Reward: "
                + (reward != null ? reward.describe() : "-")
                + (rewardMsg.isEmpty() ? "" : " (" + rewardMsg + ")") + "\n";
    }

    /** ریست برای کوئست‌های روزانه/تکرارپذیر */
    public void reset() {
        progress = 0;
        completed = false;
        rewardApplied = false;
    }

    /** یک خط وضعیت برای نمایش در travel log */
    public String statusLine() {
        String box = completed ? "[DONE]" : "[" + progress + "/" + targetAmount + "]";
        return box + " (" + priority.getDisplayName() + ") " + questName
                + " -> " + getDescription()
                + " | Reward: " + (reward != null ? reward.describe() : "-");
    }
}
