package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.services.GameMechanismServices;
import com.workshop.services.SettingsService;
import com.workshop.views.Uimanager;
import com.workshop.views.animators.CollectibleAnimator;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.ui.UiFonts;

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

public class GameHud {

    public static final float SEED_PACKET_SIZE = 104f;
    public static final Color SELECTED_TINT = new Color(1f, 0.85f, 0.25f, 1f);

    private static final float SEED_PACKET_GAP = 8f;
    private static final float SEED_BAR_X = 25f;
    private static final float SEED_BAR_TOP_MARGIN = 140f;
    private static final float SHOVEL_X_MARGIN = 145f;
    private static final float SHOVEL_Y = 25f;
    private static final float SHOVEL_SIZE = 110f;
    private static final float PLANT_FOOD_X = 25f;
    private static final float PLANT_FOOD_Y = 25f;
    private static final float PLANT_FOOD_SIZE = 110f;

    private static final float PAUSE_SIZE = 56f;
    private static final float PAUSE_PAD = 16f;
    private static final float MESSAGE_WIDTH = 600f;

    private static final float MESSAGE_HEIGHT = 130f;
    private static final float MESSAGE_FONT_SCALE = 0.7f;
    private static final float MESSAGE_Y = 140f;
    private static final float MESSAGE_DURATION = 2.5f;

    private static final float READY_SET_PLANT_WIDTH = 600f;
    private static final float READY_SET_PLANT_HEIGHT = 90f;
    private static final String[] READY_SET_PLANT_WORDS = {"Ready", "Set", "Plant!"};
    private static final float READY_SET_PLANT_WORD_SECONDS = 0.9f;
    private static final float READY_SET_PLANT_GAP_SECONDS = 0.25f;

    private static final float ANNOUNCEMENT_WIDTH = 600f;
    private static final float ANNOUNCEMENT_HEIGHT = 60f;
    private static final float ANNOUNCEMENT_Y_FROM_TOP = 40f;
    private static final float ANNOUNCEMENT_DURATION = 2.5f;

    private static final float LOVE_YOUR_PLANTS_LABEL_WIDTH = 600f;
    private static final float LOVE_YOUR_PLANTS_LABEL_HEIGHT = 50f;
    private static final float LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP = 105f;

    private static final float TIMED_WAR_LABEL_WIDTH = 600f;
    private static final float TIMED_WAR_LABEL_HEIGHT = 50f;
    private static final float TIMED_WAR_LABEL_Y_FROM_TOP = 105f;
    private static final float SEED_BAR_BOTTOM_MARGIN = 150f;
    private static final float SEED_BAR_SCROLLBAR_WIDTH = 14f;

    private static final float SUN_ICON_SIZE = 72f;
    private static final float SUN_ICON_Y_FROM_TOP = 112f;
    private static final float SUN_COUNT_Y_FROM_TOP = 136f;

    private static final float SUN_ICON_SCALE = 0.6f;

    private static final int SUN_CHEAT_AMOUNT = 25;
    private static final int FOOD_CHEAT_AMOUNT = 1;
    private static final float CHEAT_BUTTON_SIZE = 44f;

    private final Stage stage;
    private final Skin skin;
    private final PlantAnimator plantAnimator;
    private final CollectibleAnimator collectibleAnimator;
    private final Texture whitePixel;
    private final Drawable packetBackgroundFallback;
    private final float worldWidth;
    private final float worldHeight;

    private final GameMechanismServices service = new GameMechanismServices();

    private final SettingsService settingsService = new SettingsService();

    private boolean toolButtonsVisible = true;

    private final List<com.workshop.views.hud.SeedPacketWidget> seedPacketWidgets = new ArrayList<>();
    private List<PlantType> builtSeedBarTypes = new ArrayList<>();

    private Table seedPacketTable;
    private ScrollPane seedPacketScrollPane;

    private ImageButton shovelButton;
    private ImageButton plantFoodButton;
    private ImageButton pauseButton;
    private Runnable onPauseClicked;
    private Label plantFoodCountLabel;
    private Label messageLabel;
    private Label announcementLabel;
    private Label loveYourPlantsLabel;
    private Label timedWarLabel;
    private Label sunCountLabel;
    private SunIconActor sunIconActor;
    private float sunIconAnimTime = 0f;
    private TextButton sunCheatButton;
    private TextButton plantFoodCheatButton;

    private GameInputHandler inputHandler;

    private float messageTimer = 0f;
    private float announcementTimer = 0f;

    private Label readySetPlantLabel;
    private int readySetPlantWordIndex = -1;
    private boolean readySetPlantInGap = false;
    private float readySetPlantTimer = 0f;

    public GameHud(Viewport viewport, SpriteBatch batch, float worldWidth, float worldHeight,
                   PlantAnimator plantAnimator, CollectibleAnimator collectibleAnimator) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.plantAnimator = plantAnimator;
        this.collectibleAnimator = collectibleAnimator;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
        packetBackgroundFallback = new TextureRegionDrawable(new TextureRegion(whitePixel))
            .tint(new Color(0.15f, 0.15f, 0.15f, 0.85f));

        skin = Uimanager.getSkin();

        stage = new Stage(viewport, batch);
        buildShovelButton();
        buildPlantFoodButton();
        buildPauseButton();
        buildMessageLabel();
        buildAnnouncementLabel();
        buildReadySetPlantLabel();
        buildLoveYourPlantsLabel();
        buildTimedWarLabel();
        buildSeedBar();
        buildSunCounter();
        buildCheatButtons();
    }

    private void buildSeedBar() {
        seedPacketTable = new Table();
        seedPacketTable.top();

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        TextureRegionDrawable trackDrawable = new TextureRegionDrawable(new TextureRegion(whitePixel));
        trackDrawable.setMinWidth(SEED_BAR_SCROLLBAR_WIDTH - 4f);
        scrollStyle.vScroll = trackDrawable.tint(new Color(0f, 0f, 0f, 0.45f));
        TextureRegionDrawable knobDrawable = new TextureRegionDrawable(new TextureRegion(whitePixel));
        knobDrawable.setMinWidth(SEED_BAR_SCROLLBAR_WIDTH - 4f);
        knobDrawable.setMinHeight(36f);
        scrollStyle.vScrollKnob = knobDrawable.tint(new Color(1f, 1f, 1f, 0.75f));

        seedPacketScrollPane = new ScrollPane(seedPacketTable, scrollStyle);
        seedPacketScrollPane.setScrollingDisabled(true, false);
        seedPacketScrollPane.setFadeScrollBars(false);
        seedPacketScrollPane.setScrollbarsVisible(true);
        seedPacketScrollPane.setForceScroll(false, true);
        seedPacketScrollPane.setOverscroll(false, false);
        seedPacketScrollPane.setScrollBarPositions(false, true);

        float barWidth = SEED_PACKET_SIZE + SEED_BAR_SCROLLBAR_WIDTH + 8f;
        float barHeight = worldHeight - SEED_BAR_TOP_MARGIN - SEED_BAR_BOTTOM_MARGIN;
        seedPacketScrollPane.setBounds(SEED_BAR_X, worldHeight - SEED_BAR_TOP_MARGIN - barHeight,
            barWidth, barHeight);
        stage.addActor(seedPacketScrollPane);
    }

    private void buildSunCounter() {
        sunIconActor = new SunIconActor();
        sunIconActor.setBounds(SEED_BAR_X, worldHeight - SUN_ICON_Y_FROM_TOP, SUN_ICON_SIZE, SUN_ICON_SIZE);
        stage.addActor(sunIconActor);

        sunCountLabel = new Label("0", skin, "medium_outline");
        sunCountLabel.setAlignment(Align.center);
        sunCountLabel.setBounds(SEED_BAR_X - 14f, worldHeight - SUN_COUNT_Y_FROM_TOP,
            SUN_ICON_SIZE + 28f, 24f);
        stage.addActor(sunCountLabel);
    }

    private class SunIconActor extends Actor {
        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (collectibleAnimator == null) return;
            collectibleAnimator.drawSunIcon(batch, sunIconAnimTime,
                getX() + getWidth() / 2f, getY() + getHeight() / 2f, SUN_ICON_SCALE);
        }
    }

    private void buildCheatButtons() {
        Label.LabelStyle labelStyle = skin.get("medium_outline", Label.LabelStyle.class);

        TextButton.TextButtonStyle sunStyle = new TextButton.TextButtonStyle();
        sunStyle.font = labelStyle.font;
        sunStyle.fontColor = new Color(1f, 0.85f, 0.2f, 1f);
        sunStyle.overFontColor = Color.WHITE;
        sunStyle.downFontColor = new Color(1f, 0.6f, 0.1f, 1f);

        sunCheatButton = new TextButton("+", sunStyle);
        sunCheatButton.getLabel().setFontScale(UiFonts.scale(1.8f));
        sunCheatButton.setBounds(SEED_BAR_X + SUN_ICON_SIZE + 5.0f,
            worldHeight - SUN_ICON_Y_FROM_TOP + 14f, CHEAT_BUTTON_SIZE, CHEAT_BUTTON_SIZE);
        sunCheatButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                CurrentGameData gameData = CurrentGameData.getCurrentGameData();
                if (gameData != null) {
                    gameData.setSunAmount(gameData.getSunAmount() + SUN_CHEAT_AMOUNT);
                }
            }
        });
        stage.addActor(sunCheatButton);

        TextButton.TextButtonStyle foodStyle = new TextButton.TextButtonStyle();
        foodStyle.font = labelStyle.font;
        foodStyle.fontColor = new Color(0.4f, 1f, 0.4f, 1f);
        foodStyle.overFontColor = Color.WHITE;
        foodStyle.downFontColor = new Color(0.2f, 0.8f, 0.2f, 1f);

        plantFoodCheatButton = new TextButton("+", foodStyle);
        plantFoodCheatButton.getLabel().setFontScale(UiFonts.scale(1.8f));
        plantFoodCheatButton.setBounds(PLANT_FOOD_X + PLANT_FOOD_SIZE + 8f,
            PLANT_FOOD_Y + 26f, CHEAT_BUTTON_SIZE, CHEAT_BUTTON_SIZE);
        plantFoodCheatButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                CurrentGameData gameData = CurrentGameData.getCurrentGameData();
                if (gameData != null) {
                    gameData.setPlantFoodCount(gameData.getPlantFoodCount() + FOOD_CHEAT_AMOUNT);
                }
            }
        });
        stage.addActor(plantFoodCheatButton);

        applyCheatButtonVisibility();
    }

    private void applyCheatButtonVisibility() {
        boolean debugMode = settingsService.isDebugMode();
        sunCheatButton.setVisible(debugMode);
        sunCheatButton.setTouchable(debugMode ?
            com.badlogic.gdx.scenes.scene2d.Touchable.enabled :
            com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        boolean showPlantFoodCheat = debugMode && toolButtonsVisible;
        plantFoodCheatButton.setVisible(showPlantFoodCheat);
        plantFoodCheatButton.setTouchable(showPlantFoodCheat ?
            com.badlogic.gdx.scenes.scene2d.Touchable.enabled :
            com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
    }

    private void buildShovelButton() {
        shovelButton = new ImageButton(skin, "ingame_shovel");
        shovelButton.setPosition(worldWidth - SHOVEL_X_MARGIN, SHOVEL_Y);
        shovelButton.setSize(SHOVEL_SIZE, SHOVEL_SIZE);
        shovelButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (inputHandler != null) inputHandler.toggleShovel();
            }
        });
        stage.addActor(shovelButton);
    }

    private void buildPlantFoodButton() {
        plantFoodButton = new ImageButton(skin, "plantfood");
        plantFoodButton.setPosition(PLANT_FOOD_X, PLANT_FOOD_Y);
        plantFoodButton.setSize(PLANT_FOOD_SIZE, PLANT_FOOD_SIZE);
        plantFoodButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (inputHandler != null) inputHandler.togglePlantFood();
            }
        });
        stage.addActor(plantFoodButton);

        plantFoodCountLabel = new Label("x0", skin, "medium_outline");
        plantFoodCountLabel.setPosition(PLANT_FOOD_X + PLANT_FOOD_SIZE - 42f, PLANT_FOOD_Y + 4f);
        stage.addActor(plantFoodCountLabel);
    }

    private void buildPauseButton() {
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top().right();
        pauseButton = new ImageButton(skin, "ingame_pause");
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onPauseClicked != null) onPauseClicked.run();
            }
        });
        wrapper.add(pauseButton).size(PAUSE_SIZE).pad(PAUSE_PAD);
        stage.addActor(wrapper);
    }

    private void buildMessageLabel() {
        messageLabel = new Label("", skin, "big_outline");
        messageLabel.setAlignment(Align.center);


        messageLabel.setFontScale(MESSAGE_FONT_SCALE);
        messageLabel.setWrap(true);
        messageLabel.setBounds(worldWidth / 2f - MESSAGE_WIDTH / 2f, MESSAGE_Y, MESSAGE_WIDTH, MESSAGE_HEIGHT);
        messageLabel.setVisible(false);
        stage.addActor(messageLabel);
    }

    private void buildReadySetPlantLabel() {
        readySetPlantLabel = new Label("", skin, "big_outline");
        readySetPlantLabel.setAlignment(Align.center);
        readySetPlantLabel.setColor(Color.RED);
        readySetPlantLabel.setBounds(worldWidth / 2f - READY_SET_PLANT_WIDTH / 2f,
            worldHeight / 2f - READY_SET_PLANT_HEIGHT / 2f,
            READY_SET_PLANT_WIDTH, READY_SET_PLANT_HEIGHT);
        readySetPlantLabel.setVisible(false);
        stage.addActor(readySetPlantLabel);
    }

    public void showReadySetPlant() {
        readySetPlantWordIndex = 0;
        readySetPlantInGap = false;
        readySetPlantTimer = READY_SET_PLANT_WORD_SECONDS;
        readySetPlantLabel.setText(READY_SET_PLANT_WORDS[0]);
        readySetPlantLabel.setVisible(true);
    }

    private void buildAnnouncementLabel() {
        announcementLabel = new Label("", skin, "big_outline");
        announcementLabel.setAlignment(Align.center);
        announcementLabel.setBounds(worldWidth / 2f - ANNOUNCEMENT_WIDTH / 2f,
            worldHeight - ANNOUNCEMENT_Y_FROM_TOP - ANNOUNCEMENT_HEIGHT,
            ANNOUNCEMENT_WIDTH, ANNOUNCEMENT_HEIGHT);
        announcementLabel.setVisible(false);
        stage.addActor(announcementLabel);
    }

    private void buildLoveYourPlantsLabel() {
        loveYourPlantsLabel = new Label("", skin, "big_outline");
        loveYourPlantsLabel.setAlignment(Align.center);
        loveYourPlantsLabel.setBounds(worldWidth / 2f - LOVE_YOUR_PLANTS_LABEL_WIDTH / 2f,
            worldHeight - LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP - LOVE_YOUR_PLANTS_LABEL_HEIGHT,
            LOVE_YOUR_PLANTS_LABEL_WIDTH, LOVE_YOUR_PLANTS_LABEL_HEIGHT);
        loveYourPlantsLabel.setVisible(false);
        stage.addActor(loveYourPlantsLabel);
    }


    private void buildTimedWarLabel() {
        timedWarLabel = new Label("", skin, "big_outline");
        timedWarLabel.setAlignment(Align.center);
        timedWarLabel.setBounds(worldWidth / 2f - TIMED_WAR_LABEL_WIDTH / 2f,
            worldHeight - TIMED_WAR_LABEL_Y_FROM_TOP - TIMED_WAR_LABEL_HEIGHT,
            TIMED_WAR_LABEL_WIDTH, TIMED_WAR_LABEL_HEIGHT);
        timedWarLabel.setVisible(false);
        stage.addActor(timedWarLabel);
    }

    private void ensureSeedBarBuilt(CurrentGameData gameData) {
        List<PlantType> chosen = gameData.getChosenPlants();
        if (chosen == null) chosen = new ArrayList<>();
        if (chosen.equals(builtSeedBarTypes)) return;

        seedPacketTable.clear();
        seedPacketWidgets.clear();
        builtSeedBarTypes = new ArrayList<>(chosen);

        for (int i = 0; i < chosen.size(); i++) {
            SeedPacketWidget widget = new SeedPacketWidget(chosen.get(i), this);
            seedPacketWidgets.add(widget);
            seedPacketTable.add(widget)
                .size(SEED_PACKET_SIZE, SEED_PACKET_SIZE)
                .padBottom(SEED_PACKET_GAP)
                .row();
        }
        seedPacketScrollPane.setScrollY(0);
    }

    public void update(CurrentGameData gameData, float delta) {
        ensureSeedBarBuilt(gameData);

        GameInputHandler.Mode mode = inputHandler != null ? inputHandler.getMode() : GameInputHandler.Mode.NONE;

        shovelButton.setColor(mode == GameInputHandler.Mode.SHOVEL ? SELECTED_TINT : Color.WHITE);
        plantFoodButton.setColor(mode == GameInputHandler.Mode.PLANT_FOOD ? SELECTED_TINT : Color.WHITE);

        shovelButton.setChecked(mode == GameInputHandler.Mode.SHOVEL);
        plantFoodButton.setChecked(mode == GameInputHandler.Mode.PLANT_FOOD);

        plantFoodCountLabel.setText("x" + gameData.getPlantFoodCount());

        applyCheatButtonVisibility();

        sunIconAnimTime += delta;
        sunCountLabel.setText(String.valueOf(gameData.getSunAmount()));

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
        timedWarLabel.setColor(missionCompleted ? SELECTED_TINT : Color.WHITE);
        timedWarLabel.setVisible(true);
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();

        stage.getBatch().setColor(Color.WHITE);
    }

    public Stage getStage() {
        return stage;
    }

    public Skin getSkin() {
        return skin;
    }

    public PlantAnimator getPlantAnimator() {
        return plantAnimator;
    }

    public Drawable getPacketBackgroundFallback() {
        return packetBackgroundFallback;
    }

    public GameInputHandler getInputHandler() {
        return inputHandler;
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

    public void setPauseClickListener(Runnable onPauseClicked) {
        this.onPauseClicked = onPauseClicked;
    }

    /**
     * ‏نمایش/مخفی‌کردنِ ابزارهایِ باغبانی (بیل و غذای گیاه + شمارنده‌اش و دکمه‌ی چیتِ غذا).
     *
     * در مینی‌گیم‌هایی مثل I, Zombie و Wall-nut Bowling اصلاً گیاهی کاشته نمی‌شود که بخواهیم با بیل
     * بکنیم یا بهش غذای گیاه بدهیم، پس این دو دکمه فقط جا می‌گرفتند و گمراه‌کننده بودند.
     */
    public void setSunCounterVisible(boolean visible) {
        if (sunIconActor   != null) sunIconActor.setVisible(visible);
        if (sunCountLabel  != null) sunCountLabel.setVisible(visible);
        if (sunCheatButton != null) sunCheatButton.setVisible(visible);
    }

    public void setToolButtonsVisible(boolean visible) {
        if (shovelButton != null) shovelButton.setVisible(visible);
        if (plantFoodButton != null) plantFoodButton.setVisible(visible);
        if (plantFoodCountLabel != null) plantFoodCountLabel.setVisible(visible);
        this.toolButtonsVisible = visible;

        applyCheatButtonVisibility();
    }

    public void notifySeedPacketClicked(PlantType type) {
        if (inputHandler != null) inputHandler.selectPlant(type);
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

    public boolean hasEnoughSunFor(PlantType type, CurrentGameData gameData) {
        return service.hasEnoughSun(gameData.getSunAmount(), seedPacketSunCost(type, gameData));
    }

    public float remainingCooldownSeconds(PlantType type, CurrentGameData gameData) {
        float lastPlanted = gameData.getLastPlantingTimes().getOrDefault(type.getPlantName(), -100000f);
        PlantType rechargeType = seedPacketDisplayType(type, gameData);
        return service.getRemainingCooldownSeconds(gameData.getElapsedTime(), lastPlanted,
            service.effectiveRechargeSeconds(rechargeType, gameData));
    }

    public PlantType seedPacketDisplayType(PlantType type, CurrentGameData gameData) {
        if (type == PlantType.IMITATER && gameData != null && gameData.getImitaterCopiedType() != null) {
            return gameData.getImitaterCopiedType();
        }
        return type;
    }

    public int seedPacketSunCost(PlantType type, CurrentGameData gameData) {
        return seedPacketDisplayType(type, gameData).getSunCost();
    }

    public boolean isPlantableNow(PlantType type, CurrentGameData gameData) {
        return hasEnoughSunFor(type, gameData) && remainingCooldownSeconds(type, gameData) <= 0f;
    }

    public void dispose() {
        stage.dispose();

        whitePixel.dispose();
        seedPacketWidgets.clear();
    }
}
