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
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

/**
 * نسخه‌ی «I, Zombie» از صفحه‌ی گیم‌پلی اصلی.
 * در این مینی‌گیم، بازیکن به‌جای گیاهان، زامبی‌ها را با استفاده از خورشید در زمین قرار می‌دهد.
 * نوار پایین صفحه لیستی از زامبی‌های مجاز این مرحله را به عنوان "دست زامبی" نمایش می‌دهد.
 */
public class IZombieScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table zombieHandRow;
    private float handRefreshTimer = 0f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    public IZombieScreen(Main main) {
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

        addZombieHandRow();
        addExitButton();
    }

    // ---------------- نوار «کارت‌های زامبی» (پایین صفحه) ----------------
    private void addZombieHandRow() {
        zombieHandRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(zombieHandRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshZombieHandRow();
    }

    private void refreshZombieHandRow() {
        if (gameData == null) return;
        zombieHandRow.clearChildren();
        Skin skin = Uimanager.getSkin();

        // نکته‌ی مهم: قبلاً اینجا از gameData.getZombieHand() خونده می‌شد که هیچ‌جای کد پر نمی‌شه
        // (نه GameController نه IZombieController چیزی بهش اضافه می‌کنن) پس همیشه خالی بود و
        // بازی غیرقابل‌بازی می‌موند. منطق واقعی IZombieController.plantFromZombieHand در واقع بر پایه‌ی
        // قیمت/خورشیده (شبیه فروشگاه)، نه یک «دست» که پر بشه؛ پس همیشه ۵ نوع زامبیِ مجاز رو با
        // قیمتشون نشون می‌دیم (خاکستری اگه خورشید کافی نباشه).
        ZombieType[] availableZombies = {
                ZombieType.DEFAULT, ZombieType.BUCKET_HEAD, ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO
        };

        for (ZombieType zombie : availableZombies) {
            int price = com.workshop.models.gameStrategies.miniGames.IZombie.getZombiePrice(zombie);
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.ZOMBIE_HAND
                && inputHandler.getSelectedZombieType() == zombie;
            boolean affordable = gameData.getSunAmount() >= price;

            Table card = new Table();
            card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
            if (!affordable) card.setColor(new com.badlogic.gdx.graphics.Color(0.5f, 0.5f, 0.5f, 1f));

            // رندر انیمیشن زامبی یا نمایش اسم آن
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, ref.clip)).size(48, 48).row();
            } else {
                Label l = new Label(zombie.name(), skin, "default");
                l.setFontScale(0.55f);
                card.add(l).width(60).row();
            }
            Label priceLabel = new Label(String.valueOf(price), skin, "secondary");
            card.add(priceLabel);

            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    inputHandler.selectZombieHandZombie(zombie);
                }
            });
            zombieHandRow.add(card).size(64, 76).pad(4);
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
        headerRow.add(new Label("I, ZOMBIE", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32);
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
            refreshZombieHandRow();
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
