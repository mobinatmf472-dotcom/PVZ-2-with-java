package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.miniGamesController.BeghouledController;
import com.workshop.models.gameModels.BeghouledUpgrade;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameStrategies.miniGames.Beghouled;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;

public class BeghouledScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private BeghouledController controller;
    private GameEngine gameEngine;
    private GameView gameView;

    private int[] selectedTile = null;
    private Table upgradeRow;
    private Label progressLabel;
    private float hudRefreshTimer = 0f;
    private static final float HUD_REFRESH_INTERVAL = 0.4f;

    // --- متغیرهای مربوط به Pause ---
    private boolean isPaused = false;
    private Table pauseOverlay;

    public BeghouledScreen(Main main) {
        mainGame = main;
    }

    @Override
    public void show() {
        controller = new BeghouledController();
        controller.initGameForView();
        gameData = CurrentGameData.getCurrentGameData();
        gameView = new GameView();
        gameEngine = controller.getGameEngine();

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(new BoardTapHandler());
        Gdx.input.setInputProcessor(multiplexer);

        addTopBar();
        addUpgradeRow();
        addPauseButton();

        // ساخت منوی Pause به عنوان لایه‌ی بالایی
        createPauseMenu();
    }

    // ---------------- کنترل ورودی بازی ----------------
    private class BoardTapHandler extends InputAdapter {
        private int startRow = -1;
        private int startCol = -1;

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            // اگر بازی متوقف است، هیچ واکنشی به کلیک روی زمین نشان نده
            if (isPaused) return false;

            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);

            if (tile == null || tile[1] >= com.workshop.models.Game.PLAYABLE_COLS) {
                selectedTile = null;
                return false;
            }

            int row = tile[0], col = tile[1];

            if (selectedTile != null && (selectedTile[0] != row || selectedTile[1] != col)) {
                boolean ok = controller.performUIGuiSwap(selectedTile[0], selectedTile[1], row, col);
                if (!ok) {
                    gameView.showMessage("Can't swap those tiles.");
                }
                selectedTile = null;
                startRow = -1;
                return true;
            }

            if (selectedTile != null && selectedTile[0] == row && selectedTile[1] == col) {
                selectedTile = null;
                startRow = -1;
                return true;
            }

            selectedTile = new int[]{row, col};
            startRow = row;
            startCol = col;
            return true;
        }

        @Override
        public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            if (isPaused || startRow == -1) return false;

            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);

            if (tile != null && tile[1] < com.workshop.models.Game.PLAYABLE_COLS) {
                int endRow = tile[0], endCol = tile[1];

                if (endRow != startRow || endCol != startCol) {
                    boolean ok = controller.performUIGuiSwap(startRow, startCol, endRow, endCol);
                    if (!ok) {
                        gameView.showMessage("Can't swap those tiles.");
                    }
                    selectedTile = null;
                }
            } else {
                selectedTile = null;
            }

            startRow = -1;
            startCol = -1;
            return true;
        }
    }

    // ---------------- نوار بالا ----------------
    private void addTopBar() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        Table column = new Table();
        column.add(new Label("BEGHOULED", skin, "big_outline")).padTop(16).row();
        progressLabel = new Label("", skin, "medium");
        column.add(progressLabel).padTop(6);
        wrapper.add(column);
        gameView.getStage().addActor(wrapper);
        refreshProgress();
    }

    private void refreshProgress() {
        Beghouled strategy = controller.getStrategyGame();
        if (strategy == null || progressLabel == null) return;
        progressLabel.setText("Matches: " + strategy.getMatchesMade() + " / " + strategy.getTargetMatches()
            + "   Suns: " + strategy.getBeghouledSuns());
    }

    // ---------------- نوار پایین (ارتقا) ----------------
    private void addUpgradeRow() {
        upgradeRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(upgradeRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshUpgradeRow();
    }

    private void refreshUpgradeRow() {
        Beghouled strategy = controller.getStrategyGame();
        if (strategy == null) return;
        upgradeRow.clearChildren();
        Skin skin = Uimanager.getSkin();

        for (BeghouledUpgrade upgrade : strategy.getUpgradeTable().values()) {
            boolean affordable = strategy.getBeghouledSuns() >= upgrade.getSunCost();
            TextButton btn = new TextButton(
                upgrade.getFrom().getPlantName() + " -> " + upgrade.getTo().getPlantName()
                    + " (" + upgrade.getSunCost() + ")",
                skin, affordable ? "green" : "brown");
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (isPaused) return; // در زمان توقف کار نکند
                    boolean ok = controller.performUIGuiUpgrade(upgrade.getFrom());
                    gameView.showMessage(ok ? "Upgraded!" : "Not enough suns or nothing to upgrade.");
                    refreshUpgradeRow();
                }
            });
            upgradeRow.add(btn).height(40).pad(3).row();
        }
    }

    // ---------------- دکمه و منوی Pause ----------------
    private void addPauseButton() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top().right(); // دکمه Pause در بالا سمت راست

        TextButton pauseBtn = new TextButton("Pause", skin, "brown");
        pauseBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePause();
            }
        });
        wrapper.add(pauseBtn).pad(16);
        gameView.getStage().addActor(wrapper);
    }

    private void createPauseMenu() {
        Skin skin = Uimanager.getSkin();
        pauseOverlay = new Table();
        pauseOverlay.setFillParent(true);
        pauseOverlay.setVisible(false); // در ابتدا مخفی است

        Table window = new Table();

        Label title = new Label("GAME PAUSED", skin, "big_outline");

        TextButton resumeBtn = new TextButton("Resume", skin, "green");
        resumeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePause();
            }
        });

        TextButton exitBtn = new TextButton("Exit to Menu", skin, "brown");
        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
            }
        });

        window.add(title).padBottom(30).row();
        window.add(resumeBtn).width(200).height(50).padBottom(15).row();
        window.add(exitBtn).width(200).height(50).padBottom(15).row();

        pauseOverlay.add(window);
        gameView.getStage().addActor(pauseOverlay);
    }

    private void togglePause() {
        isPaused = !isPaused;
        pauseOverlay.setVisible(isPaused);
    }

    // ---------------- رندر اصلی ----------------
    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        // آپدیت‌های منطقی فقط وقتی انجام می‌شوند که بازی Pause نباشد
        if (!isPaused) {
            if (gameEngine != null) {
                String frameMessages = gameEngine.update(clampedDelta);
                if (frameMessages != null && !frameMessages.isEmpty()) {
                    gameView.showMessage(frameMessages.trim());
                }
            }

            hudRefreshTimer += clampedDelta;
            if (hudRefreshTimer >= HUD_REFRESH_INTERVAL) {
                hudRefreshTimer = 0f;
                refreshProgress();
                refreshUpgradeRow();
            }
        }

        // رندر گرافیک همواره انجام می‌شود تا تغییرات فریم‌ها/منوی پاز نمایش داده شود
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
