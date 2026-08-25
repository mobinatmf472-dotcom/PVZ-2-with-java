package com.workshop.views.minigameViews;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.BeghouledController;
import com.workshop.models.gameModels.BeghouledUpgrade;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.miniGames.Beghouled;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.Map;
import com.workshop.views.ui.UiFonts;

/**
 * نسخه‌ی گرافیکی مینی‌گیم Beghouled: زمین بازی زنده با آپدیت‌های GameEngine،
 * مکانیزم دو کلیک برای Swap گیاهان مجاور، و جدول ارتقای گیاهان با هزینه‌ی Sun.
 */
public class BeghouledView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final BeghouledController controller = new BeghouledController();
    private final GameController gameController = new GameController();

    private Label statsLabel;
    private Table upgradesTable;
    private Table gridTable;

    // متغیرهای ذخیره مختصات کلیک اول برای جابجایی
    private Integer selectedX = null;
    private Integer selectedY = null;

    private String lastEngineMessage = "";
    private float refreshTimer = 0f;
    private static final float REFRESH_INTERVAL = 0.4f;

    public BeghouledView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        // مقداردهی اولیه به لاجیک بازی در کنترلر
        controller.initGameForView();

        rebuild();
    }

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        // --- نوار بالا (هدر) ---
        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            System.out.println(gameController.exitGameMenu());
            Uimanager.setScreen(new com.workshop.views.GameChapterMenuView()); // بازگشت به منوی مینی‌گیم‌ها
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("BEGHOULED", skin, "big_outline")).padTop(4).padBottom(10).row();

        // --- اطلاعات بازی (تعداد خورشید و مچ‌ها) ---
        statsLabel = new Label("", skin, "default");
        root.add(statsLabel).padBottom(10).row();

        // جدول شامل پنل ارتقا و زمین بازی
        Table contentTable = new Table();
        root.add(contentTable).expand().fill().pad(10).row();

        // --- پنل ارتقا (سمت چپ) ---
        upgradesTable = new Table();
        contentTable.add(upgradesTable).width(250).align(Align.top).padRight(20);

        // --- زمین اصلی (Grid) ---
        gridTable = new Table();
        contentTable.add(gridTable).align(Align.top);

        Label hint = new Label("Tap two adjacent plants to swap them. Match 3 to earn suns!",
            skin, "secondary");
        hint.setWrap(true);
        hint.setAlignment(Align.center);
        root.add(hint).width(650).padTop(10).row();

        refresh();
    }

    private void refresh() {
        Beghouled strategy = controller.getStrategyGame();
        if (strategy == null) return;

        // ---- آپدیت اطلاعات بالا ----
        statsLabel.setText("Beghouled Suns: " + strategy.getBeghouledSuns() + "  |  Matches: "
            + strategy.getMatchesMade() + " / " + strategy.getTargetMatches());

        // ---- آپدیت پنل ارتقا ----
        upgradesTable.clearChildren();
        upgradesTable.add(new Label("Upgrades", skin, "medium")).padBottom(10).row();

        for (Map.Entry<PlantType, BeghouledUpgrade> entry : strategy.getUpgradeTable().entrySet()) {
            BeghouledUpgrade upgrade = entry.getValue();
            String btnText = upgrade.getFrom().name() + " -> " + upgrade.getTo().name() + "\nCost: " + upgrade.getSunCost();
            TextButton upgradeBtn = new TextButton(btnText, skin);

            // در صورت کمبود خورشید دکمه قرمز می‌شود
            if (strategy.getBeghouledSuns() < upgrade.getSunCost()) {
                upgradeBtn.setColor(Color.RED);
            } else {
                upgradeBtn.setColor(Color.WHITE);
            }

            upgradeBtn.addListener(clickHandler(() -> {
                boolean success = controller.performUIGuiUpgrade(upgrade.getFrom());
                if (!success) {
                    Uimanager.showToast(stage, "Not enough suns or invalid upgrade!", true);
                } else {
                    Uimanager.showToast(stage, "Upgraded successfully!", false);
                    refresh();
                }
            }));
            upgradesTable.add(upgradeBtn).fillX().pad(5).row();
        }

        // ---- آپدیت زمین بازی ----
        gridTable.clearChildren();
        Tile[][] grid = controller.getGrid();
        if (grid == null) return;

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                gridTable.add(buildTileActor(grid[row][col], row, col, strategy)).size(58, 58).pad(1);
            }
            gridTable.row();
        }
    }

    private Table buildTileActor(Tile tile, int row, int col, Beghouled strategy) {
        Table cell = new Table();

        // بسیار مهم برای دریافت رویداد کلیک
        cell.setTouchable(Touchable.enabled);

        // بک‌گراند کاشی
        cell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));

        if (tile == null) return cell;

        // تغییر رنگ (Highlight) برای سلول انتخاب شده
        if (selectedX != null && selectedY != null && selectedX == col && selectedY == row) {
            cell.setColor(Color.GREEN);
        } else if (strategy.getBoardService().hasCrater(row, col)) {
            cell.setColor(Color.DARK_GRAY);
        } else {
            cell.setColor(Color.WHITE);
        }

        // نمایش گیاه (از طریق PamActor یا Label جایگزین)
        Plant plant = tile.getPlant();
        if (plant != null) {
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant.getPlantType());
            if (PamAssets.isEnabled() && ref != null) {
                cell.add(new PamActor(ref.path, ref.clip)).grow();
            } else {
                Label l = new Label(plant.getPlantType().getPlantName(), skin, "default");
                l.setFontScale(UiFonts.scale(0.5f));
                cell.add(l).grow();
            }
        }

        // رویداد کلیک روی سلول برای جابجایی
        cell.addListener(clickHandler(() -> {
            handleGridClick(col, row);
        }));

        return cell;
    }

    private void handleGridClick(int x, int y) {
        if (selectedX == null && selectedY == null) {
            // کلیک اول
            selectedX = x;
            selectedY = y;
        } else {
            // کلیک دوم
            if (selectedX == x && selectedY == y) {
                // لغو انتخاب در صورت کلیک مجدد روی همان سلول
                selectedX = null;
                selectedY = null;
            } else {
                // بررسی مجاورت
                boolean isAdjacent = (Math.abs(selectedX - x) + Math.abs(selectedY - y) == 1);
                if (isAdjacent) {
                    boolean success = controller.performUIGuiSwap(selectedY, selectedX, y, x);
                    if (!success) {
                        Uimanager.showToast(stage, "Invalid swap or swap pending!", true);
                    }
                } else {
                    Uimanager.showToast(stage, "Plants must be adjacent to swap!", true);
                }

                // پاک کردن انتخاب بعد از اعمال
                selectedX = null;
                selectedY = null;
            }
        }
        refresh(); // رفرش فوری برای نمایش/حذف رنگ سبز
    }

    private InputListener clickHandler(Runnable action) {
        return new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                action.run();
                return true;
            }
        };
    }

    @Override
    public void render(float delta) {
        PamAssets.update();

        // تیک خوردن متور بازی برای اجرای منطق
        GameEngine engine = controller.getGameEngine();
        if (engine != null) {
            String message = engine.update(Math.min(delta, 1 / 20f));
            if (message != null && !message.isEmpty() && !message.equals(lastEngineMessage)) {
                lastEngineMessage = message;
                Uimanager.showToast(stage, message, false);
            }
        } else {
            // ----- اضافه شده -----
            // اگر انجین نال است، حداقل استراتژی مینی‌گیم را دستی آپدیت کنیم
            // تا Swap ها گیر نکنند!
            Beghouled strategy = controller.getStrategyGame();
            if (strategy != null) {
                strategy.onTick(Math.min(delta, 1 / 20f));
            }
        }

        // رفرش منظم برای همگام‌سازی بازی و انیمیشن‌ها
        refreshTimer += delta;
        if (refreshTimer >= REFRESH_INTERVAL) {
            refreshTimer = 0f;
            refresh();
        }

        Gdx.gl.glClearColor(0.08f, 0.08f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
