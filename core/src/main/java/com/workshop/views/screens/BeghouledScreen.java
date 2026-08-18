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
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.miniGames.Beghouled;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;

/**
 * ‫نسخه‌ی «Beghouled» از صفحه‌ی گیم‌پلی اصلی. برخلاف بازی اصلی/Vase Breaker/I,Zombie (که مکانیزم‬
 * ‫«کلیک یه خونه = یه اقدام» دارن)، اینجا مکانیزم بازی «تخته‌ی سه‌تایی» (Match-3) هست: کاربر یه‬
 * ‫گیاه رو انتخاب می‌کنه، بعد گیاه مجاور رو - این دوتا جابه‌جا می‌شن. چون این مکانیزم با Mode های‬
 * ‫موجود GameInputHandler (کاشت/بیل/غذا) سازگار نیست، اینجا از GameView فقط برای رندر (زمین/گیاه/‬
 * ‫زامبی، همون‌طور که هست) استفاده شده و ورودی خودش (تپ-تپ-جابه‌جایی) جداگانه پیاده شده - نیازی‬
 * ‫به تغییر GameInputHandler/GameView تیمی نبود.‬
 */
public class BeghouledScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private BeghouledController controller;
    private GameEngine gameEngine;
    private GameView gameView;

    private int[] selectedTile = null; // [row, col] یا null
    private Table upgradeRow;
    private Label progressLabel;
    private float hudRefreshTimer = 0f;
    private static final float HUD_REFRESH_INTERVAL = 0.4f;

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
        addExitButton();
    }

    // ---------------- کلیک روی زمین: انتخاب/جابه‌جایی خونه‌ها (تپ-تپ) ----------------
    // ---------------- کنترل ورودی بازی: کلیک-کلیک (Tap) و کشیدن-رها کردن (Drag & Drop) ----------------
    private class BoardTapHandler extends InputAdapter {
        private int startRow = -1;
        private int startCol = -1;

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);

            // اگر کلیک بیرون از نقشه یا در ستون اسپاون زامبی‌ها بود
            if (tile == null || tile[1] >= com.workshop.models.Game.PLAYABLE_COLS) {
                selectedTile = null;
                return false;
            }

            int row = tile[0], col = tile[1];

            // ۱. حالت Tap-Tap: اگر از قبل گیاهی انتخاب شده بود و الان روی گیاه مجاور کلیک کرد
            if (selectedTile != null && (selectedTile[0] != row || selectedTile[1] != col)) {
                boolean ok = controller.performUIGuiSwap(selectedTile[0], selectedTile[1], row, col);
                if (!ok) {
                    gameView.showMessage("Can't swap those tiles.");
                }
                selectedTile = null; // ریست انتخاب
                startRow = -1;       // جلوگیری از اجرای Drag در touchUp
                return true;
            }

            // ۲. لغو انتخاب: اگر روی همان گیاه قبلی دوباره کلیک کرد
            if (selectedTile != null && selectedTile[0] == row && selectedTile[1] == col) {
                selectedTile = null;
                startRow = -1;
                return true;
            }

            // ۳. شروع انتخاب / شروع Drag: مشخصات گیاه مبدا را ذخیره می‌کنیم
            selectedTile = new int[]{row, col};
            startRow = row;
            startCol = col;
            return true;
        }

        @Override
        public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            // اگر تاچ با Tap-Tap خنثی شده بود یا از جای نامعتبری شروع شده بود
            if (startRow == -1) return false;

            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);

            if (tile != null && tile[1] < com.workshop.models.Game.PLAYABLE_COLS) {
                int endRow = tile[0], endCol = tile[1];

                // حالت Drag & Drop: اگر گیاه را گرفت و روی یک خانه دیگر رها کرد
                if (endRow != startRow || endCol != startCol) {
                    boolean ok = controller.performUIGuiSwap(startRow, startCol, endRow, endCol);
                    if (!ok) {
                        gameView.showMessage("Can't swap those tiles.");
                    }
                    // درگ تمام شد، انتخاب را برمی‌داریم
                    selectedTile = null;
                }
                // اگر روی همان خانه رها کرد، selectedTile دست‌نخورده می‌ماند
                // تا اگر خواست بعداً روی خانه دوم کلیک کند (حالت Tap-Tap کار کند)
            } else {
                // اگر انگشت را بیرون از صفحه یا منطقه غیرمجاز رها کرد
                selectedTile = null;
            }

            // پاک کردن اطلاعات مبدا Drag برای کلیک‌های بعدی
            startRow = -1;
            startCol = -1;
            return true;
        }
    }


    // ---------------- نوار بالا: عنوان + پیشرفت مسابقه ----------------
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

    // ---------------- نوار پایین: جدول ارتقا (تپ روی هرکدوم = ارتقای همه‌ی گیاهان اون نوع) ----------------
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
                    boolean ok = controller.performUIGuiUpgrade(upgrade.getFrom());
                    gameView.showMessage(ok ? "Upgraded!" : "Not enough suns or nothing to upgrade.");
                    refreshUpgradeRow();
                }
            });
            upgradeRow.add(btn).height(40).pad(3).row();
        }
    }

    // ---------------- دکمه‌ی خروج ----------------
    private void addExitButton() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top().left();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
            }
        });
        wrapper.add(exitButton).size(56).pad(16);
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

        hudRefreshTimer += delta;
        if (hudRefreshTimer >= HUD_REFRESH_INTERVAL) {
            hudRefreshTimer = 0f;
            refreshProgress();
            refreshUpgradeRow();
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
