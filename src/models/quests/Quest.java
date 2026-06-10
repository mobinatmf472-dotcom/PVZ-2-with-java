package models.quests;
import models.enums.QuestCategory;
import models.enums.QuestCondition;
import models.quests.qusetReward.Reward;

public class Quest {
    private String questName;
    private int thick;
    private int priority;
    private QuestCategory category;
    private Reward reward;
    private QuestCondition condition;
    private QuestVariable variable;

    private void checkCompleted(){
        //checkWithSwitchCase
        reward.applyReward();
    }

    public void update() {}

}
