package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.SpecialLevelType;

public class GameHudMessages {

    private static final float MESSAGE_WIDTH = 600f;
    private static final float MESSAGE_HEIGHT = 130f;
    private static final float MESSAGE_FONT_SCALE = 0.7f;
    private static final float MESSAGE_Y = 140f;
    private static final float MESSAGE_DURATION = 2.5f;

    private static final float READY_SET_PLANT_WIDTH = 600f;
    private static final float READY_SET_PLANT_HEIGHT = 90f;
    private static final String[] READY_SET_PLANT_WORDS = {"Ready", "Set", "Plant!"};
    private static final float READY_SET_PLANT_WORD_SECONDS = 0.5f;
    private static final float READY_SET_PLANT_GAP_SECONDS = 0.1f;

    private static final float ANNOUNCEMENT_WIDTH = 600f;
    private static final float ANNOUNCEMENT_HEIGHT = 130f;
    private static final float ANNOUNCEMENT_Y_FROM_TOP = 40f;
    private static final float ANNOUNCEMENT_DURATION = 2.5f;

    private static final float LOVE_YOUR_PLANTS_LABEL_WIDTH = 600f;
    private static final float LOVE_YOUR_PLANTS_LABEL_HEIGHT = 50f;
    private static final float LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP = 105f;

    private static final float TIMED_WAR_LABEL_WIDTH = 600f;
    private static final float TIMED_WAR_LABEL_HEIGHT = 50f;
    private static final float TIMED_WAR_LABEL_Y_FROM_TOP = 105f;

    private final float worldWidth;
    private final float worldHeight;

    private Label messageLabel;
    private Label announcementLabel;
    private Label loveYourPlantsLabel;
    private Label timedWarLabel;
    private Label readySetPlantLabel;

    private float messageTimer = 0f;
    private float announcementTimer = 0f;

    private int readySetPlantWordIndex = -1;
    private boolean readySetPlantInGap = false;
    private float readySetPlantTimer = 0f;

    public GameHudMessages(Stage stage, Skin skin, float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;

        buildMessageLabel(stage, skin);
        buildAnnouncementLabel(stage, skin);
        buildReadySetPlantLabel(stage, skin);
        buildLoveYourPlantsLabel(stage, skin);
        buildTimedWarLabel(stage, skin);
    }

    private void buildMessageLabel(Stage stage, Skin skin) {
        messageLabel = new Label("", skin, "big_outline");
        messageLabel.setAlignment(Align.center);

        messageLabel.setFontScale(MESSAGE_FONT_SCALE);
        messageLabel.setWrap(true);
        messageLabel.setBounds(worldWidth / 2f - MESSAGE_WIDTH / 2f, MESSAGE_Y, MESSAGE_WIDTH, MESSAGE_HEIGHT);
        messageLabel.setVisible(false);
        stage.addActor(messageLabel);
    }

    private void buildAnnouncementLabel(Stage stage, Skin skin) {
        announcementLabel = new Label("", skin, "big_outline");
        announcementLabel.setAlignment(Align.top | Align.center);
        announcementLabel.setFontScale(MESSAGE_FONT_SCALE);
        announcementLabel.setWrap(true);
        announcementLabel.setBounds(worldWidth / 2f - ANNOUNCEMENT_WIDTH / 2f,
            worldHeight - ANNOUNCEMENT_Y_FROM_TOP - ANNOUNCEMENT_HEIGHT,
            ANNOUNCEMENT_WIDTH, ANNOUNCEMENT_HEIGHT);
        announcementLabel.setVisible(false);
        stage.addActor(announcementLabel);
    }

    private void buildReadySetPlantLabel(Stage stage, Skin skin) {
        readySetPlantLabel = new Label("", skin, "big_outline");
        readySetPlantLabel.setAlignment(Align.center);
        readySetPlantLabel.setColor(Color.RED);
        readySetPlantLabel.setBounds(worldWidth / 2f - READY_SET_PLANT_WIDTH / 2f,
            worldHeight / 2f - READY_SET_PLANT_HEIGHT / 2f,
            READY_SET_PLANT_WIDTH, READY_SET_PLANT_HEIGHT);
        readySetPlantLabel.setVisible(false);
        stage.addActor(readySetPlantLabel);
    }

    private void buildLoveYourPlantsLabel(Stage stage, Skin skin) {
        loveYourPlantsLabel = new Label("", skin, "big_outline");
        loveYourPlantsLabel.setAlignment(Align.center);
        loveYourPlantsLabel.setBounds(worldWidth / 2f - LOVE_YOUR_PLANTS_LABEL_WIDTH / 2f,
            worldHeight - LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP - LOVE_YOUR_PLANTS_LABEL_HEIGHT,
            LOVE_YOUR_PLANTS_LABEL_WIDTH, LOVE_YOUR_PLANTS_LABEL_HEIGHT);
        loveYourPlantsLabel.setVisible(false);
        stage.addActor(loveYourPlantsLabel);
    }

    private void buildTimedWarLabel(Stage stage, Skin skin) {
        timedWarLabel = new Label("", skin, "big_outline");
        timedWarLabel.setAlignment(Align.center);
        timedWarLabel.setBounds(worldWidth / 2f - TIMED_WAR_LABEL_WIDTH / 2f,
            worldHeight - TIMED_WAR_LABEL_Y_FROM_TOP - TIMED_WAR_LABEL_HEIGHT,
            TIMED_WAR_LABEL_WIDTH, TIMED_WAR_LABEL_HEIGHT);
        timedWarLabel.setVisible(false);
        stage.addActor(timedWarLabel);
    }

    public void update(CurrentGameData gameData, float delta) {
        if (messageTimer > 0f) {
            messageTimer -= delta;
            if (messageTimer <= 0f) {
                messageLabel.setVisible(false);
            }
        }

        if (announcementTimer > 0f) {
            announcementTimer -= delta;
            if (announcementTimer <= 0f) {
                announcementLabel.setVisible(false);
            }
        }

        updateReadySetPlant(delta);
        updateLoveYourPlantsLabel(gameData);
        updateTimedWarLabel(gameData);
    }

    private void updateReadySetPlant(float delta) {
        if (readySetPlantWordIndex < 0) return;

        readySetPlantTimer -= delta;
        if (readySetPlantTimer > 0f) return;

        if (readySetPlantInGap) {
            readySetPlantWordIndex++;
            if (readySetPlantWordIndex >= READY_SET_PLANT_WORDS.length) {
                readySetPlantWordIndex = -1;
                readySetPlantLabel.setVisible(false);
                return;
            }
            readySetPlantInGap = false;
            readySetPlantLabel.setText(READY_SET_PLANT_WORDS[readySetPlantWordIndex]);
            readySetPlantLabel.setVisible(true);
            readySetPlantTimer = READY_SET_PLANT_WORD_SECONDS;
        } else {
            readySetPlantInGap = true;
            readySetPlantLabel.setVisible(false);
            readySetPlantTimer = READY_SET_PLANT_GAP_SECONDS;
        }
    }

    private void updateLoveYourPlantsLabel(CurrentGameData gameData) {
        Game currentGame = gameData.getCurrGame();
        if (currentGame == null || currentGame.getSpecialLevelType() != SpecialLevelType.LOVE_YOUR_PLANTS) {
            loveYourPlantsLabel.setVisible(false);
            return;
        }

        int remaining = Math.max(0, currentGame.getMaxPlantLosses() - gameData.getPlantsLostCount());
        loveYourPlantsLabel.setText("Plants you can still lose: " + remaining);
        loveYourPlantsLabel.setVisible(true);
    }

    private void updateTimedWarLabel(CurrentGameData gameData) {
        Game currentGame = gameData.getCurrGame();
        if (currentGame == null || currentGame.getSpecialLevelType() != SpecialLevelType.TIMED_WAR) {
            timedWarLabel.setVisible(false);
            return;
        }

        int target = currentGame.getTimedWarTargetKills();
        boolean missionCompleted = gameData.isTimedWarMissionCompleted();
        int recentKills = missionCompleted
            ? target
            : Math.min(target, gameData.getZombiesKilledInLastSeconds(currentGame.getTimedWarDurationSeconds()));
        int remaining = target - recentKills;

        timedWarLabel.setText(recentKills + "/" + target + " (you need to kill " + remaining + " zombies)");
        timedWarLabel.setColor(missionCompleted ? GameHud.SELECTED_TINT : Color.WHITE);
        timedWarLabel.setVisible(true);
    }

    public void showMessage(String text) {
        showMessage(text, Color.WHITE);
    }

    public void showMessage(String text, Color color) {
        if (text == null || text.isEmpty()) return;
        messageTimer = MESSAGE_DURATION;
        messageLabel.setText(text);
        messageLabel.setColor(color);
        messageLabel.setVisible(true);
    }

    public void showAnnouncement(String text) {
        if (text == null || text.isEmpty()) return;
        announcementTimer = ANNOUNCEMENT_DURATION;
        announcementLabel.setText(text);
        announcementLabel.setVisible(true);
    }

    public void showReadySetPlant() {
        readySetPlantWordIndex = 0;
        readySetPlantInGap = false;
        readySetPlantTimer = READY_SET_PLANT_WORD_SECONDS;
        readySetPlantLabel.setText(READY_SET_PLANT_WORDS[0]);
        readySetPlantLabel.setVisible(true);
    }
}
