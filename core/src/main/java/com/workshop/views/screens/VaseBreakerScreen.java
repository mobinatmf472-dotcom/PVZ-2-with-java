package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.List;

/**
 * ‫نسخه‌ی «Vase Breaker» از صفحه‌ی گیم‌پلی اصلی — دقیقاً همون GameScreen/GameView/GameHud/‬
 * ‫GameInputHandler تیمی (زمین بازی، دوربین، پس‌زمینه‌ی Tiled واقعی، گیاه/زامبی) به‌علاوه‌ی یک‬
 * ‫نوار اضافه («دست کوزه») چون این مینی‌گیم به‌جای پاکت‌های همیشگی، گیاه‌هاش رو موقتاً و رایگان‬
 * ‫از شکستن کوزه به‌دست میاره (که با نوار پاکت‌های ثابت GameHud قابل‌نمایش نبود).‬
 * ‫شکستن خودِ کوزه‌ها مستقیم داخل GameInputHandler اضافه شده (کلیک روی خونه‌ی کوزه‌دار، فارغ از‬
 * ‫حالت فعلی، همیشه اول کوزه رو می‌شکنه) - نیازی به هندلر جدا نبود.‬
 *
 * ‫برای باز کردن این صفحه، هر جایی که می‌خوای مینی‌گیم شروع بشه:‬
 * ‫  new MiniGamePageController().startVaseBreakerMiniGame(level);‬
 * ‫  Uimanager.setScreen(new VaseBreakerScreen(Uimanager.getMain()));‬
 */
public class VaseBreakerScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table vaseHandRow;
    private float handRefreshTimer = 0f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    public VaseBreakerScreen(Main main) {
        mainGame = main;
    }

    @Override
    public void show() {
        gameData = CurrentGameData.getCurrentGameData();
        gameView = new GameView();
        gameController = new GameController();

        inputHandler = new GameInputHandler(gameController, gameView);
        gameView.setInputHandler(inputHandler);

        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gameController.setGameEngine(gameEngine);
        }

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);

        addVaseHandRow();
        addExitButton();
    }

    // ---------------- نوار «دست کوزه» (پایین صفحه) ----------------
    private void addVaseHandRow() {
        vaseHandRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(vaseHandRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshVaseHandRow();
    }

    private void refreshVaseHandRow() {
        if (gameData == null) return;
        vaseHandRow.clearChildren();
        Skin skin = Uimanager.getSkin();
        List<PlantType> hand = gameData.getVaseHand();
        if (hand.isEmpty()) {
            Label emptyLabel = new Label("Break a green vase to find a plant!", skin, "secondary");
            vaseHandRow.add(emptyLabel);
            return;
        }
        for (PlantType plant : hand) {
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.VASE_HAND
                    && inputHandler.getSelectedPlantType() == plant;
            Table card = new Table();
            card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, ref.clip)).size(48, 48);
            } else {
                Label l = new Label(plant.getPlantName(), skin, "default");
                l.setFontScale(0.55f);
                card.add(l).width(60);
            }
            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    inputHandler.selectVaseHandPlant(plant);
                }
            });
            vaseHandRow.add(card).size(60, 60).pad(4);
        }
    }

    // ---------------- دکمه‌ی خروج + عنوان بازی ----------------
    private void addExitButton() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println(gameController.exitGameMenu());
                Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
            }
        });
        Table headerRow = new Table();
        headerRow.add(exitButton).size(56).left().pad(16);
        headerRow.add(new Label("VASE BREAKER", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32); // برای بالانس عنوان وسط، هم‌عرض دکمه‌ی خروج
        wrapper.add(headerRow).fillX();
        gameView.getStage().addActor(wrapper);
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        if (gameEngine != null) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.isEmpty()) {
                gameView.showMessage(frameMessages.trim());
            }
        }

        handRefreshTimer += delta;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshVaseHandRow();
        }

        gameView.render(gameData, clampedDelta);
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) gameView.dispose();
    }
}
