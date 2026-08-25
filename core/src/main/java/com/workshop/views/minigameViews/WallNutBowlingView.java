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
import com.workshop.controllers.menues.miniGamesController.WallNutBowlingController;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameStrategies.miniGames.WallNutBowling;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * گرافیک مینی‌گیم Wall-nut Bowling
 * شامل نوار نقاله گردوها، محدودیت کاشت پشت خط قرمز (ستون 0 تا 2) و ماشین‌های چمن‌زنی.
 */
public class WallNutBowlingView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final WallNutBowlingController controller = new WallNutBowlingController();
    private final GameController gameController = new GameController();

    private Table conveyorTable;
    private Table gridTable;
    private Integer selectedNutIndex = null;
    private String lastEngineMessage = "";
    private float refreshTimer = 0f;
    private static final float REFRESH_INTERVAL = 0.4f;

    public WallNutBowlingView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());

        // راه‌اندازی دیتای بازی برای نمایشگر
        controller.initGameForView();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        // Header (دکمه برگشت و نوار بالایی)
        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            System.out.println(gameController.exitGameMenu());
            Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("WALL-NUT BOWLING", skin, "big_outline")).padTop(4).padBottom(10).row();

        // ---------------- نوار نقاله (Conveyor Belt) ----------------
        conveyorTable = new Table();
        root.add(conveyorTable).padBottom(10).height(80).row();

        // ---------------- زمین بازی ----------------
        gridTable = new Table();
        root.add(gridTable).padBottom(10).row();

        Label hint = new Label("Pick a Wall-nut from the conveyor belt and place it behind the RED LINE (cols 0-2).",
            skin, "secondary");
        hint.setWrap(true);
        hint.setAlignment(Align.center);
        root.add(hint).width(650).row();

        refresh();
    }

    private void refresh() {
        CurrentGameData data = controller.getCurrentGameData();
        if (data == null || data.getCurrGame() == null) return;

        // ---- به‌روزرسانی نوار نقاله ----
        conveyorTable.clearChildren();
        if (data.getCurrGame().getGameStrategy() instanceof WallNutBowling) {
            WallNutBowling strategy = (WallNutBowling) data.getCurrGame().getGameStrategy();
            List<BowlingWallNut> belt = strategy.getConveyorBelt();

            if (belt != null) {
                for (int i = 0; i < belt.size(); i++) {
                    int currentIndex = i;
                    BowlingWallNut nut = belt.get(i);
                    boolean isSelected = (selectedNutIndex != null && selectedNutIndex == currentIndex);

                    Table card = new Table();
                    card.setTouchable(Touchable.enabled);
                    card.setBackground(skin.getDrawable(isSelected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));

                    // به دلیل نبود مدل‌های خاص برای انواع گردوی بولینگ، فقط اسمش را می‌نویسیم
                    String nutName = nut.getClass().getSimpleName().replace("BowlingWallNut", "").replace("WallNut", "Nut");
                    if (nutName.isEmpty()) nutName = "WallNut";

                    Label nameLbl = new Label(nutName, skin, "default");
                    nameLbl.setFontScale(UiFonts.scale(0.45f));
                    card.add(nameLbl).pad(5).row();

                    card.addListener(clickHandler(() -> {
                        selectedNutIndex = isSelected ? null : currentIndex;
                        refresh();
                    }));

                    conveyorTable.add(card).size(65, 75).pad(4);
                }
            }
        }

        // ---- به‌روزرسانی زمین بازی ----
        gridTable.clearChildren();
        Tile[][] grid = data.getGamePlay();
        if (grid == null) return;

        List<LawnMover> mowers = data.getLawnMovers();

        for (int row = 0; row < grid.length; row++) {
            // ساخت سلول ماشین چمن‌زنی (Lawnmower) در سمت چپ
            Table mowerCell = new Table();
            mowerCell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));
            boolean hasMower = false;
            if (mowers != null) {
                for (LawnMover m : mowers) {
                    if (m != null && m.getLine() == row && !m.isDestroyed()) {
                        hasMower = true;
                        break;
                    }
                }
            }
            if (hasMower) {
                Label mLbl = new Label("MOWER", skin, "secondary");
                mLbl.setFontScale(UiFonts.scale(0.4f));
                mLbl.setColor(Color.CYAN);
                mowerCell.add(mLbl).grow();
            }
            gridTable.add(mowerCell).size(58, 58).pad(1);

            // رسم سلول‌های بازی
            for (int col = 0; col < grid[row].length; col++) {
                gridTable.add(buildTileActor(grid[row][col], row, col)).size(58, 58).pad(1);
            }
            gridTable.row();
        }
    }

    private Table buildTileActor(Tile tile, int row, int col) {
        Table cell = new Table();
        cell.setTouchable(Touchable.enabled);

        // خط قرمز مجاز (ستون 0 تا 2)
        boolean isPlantZone = col <= 2;
        cell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));
        if (!isPlantZone && col < Game.PLAYABLE_COLS) {
            cell.setColor(new Color(1f, 0.7f, 0.7f, 1f)); // هاله‌ی قرمز برای مناطق غیر مجاز کاشت
        } else if (isPlantZone) {
            cell.setColor(new Color(0.7f, 1f, 0.7f, 1f)); // هاله‌ی سبز برای منطقه مجاز
        }

        if (tile == null) return cell;

        // رسم زامبی‌ها
        if (tile.getZombies() != null && !tile.getZombies().isEmpty()) {
            Zombie zombie = tile.getZombies().get(0);
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie.getType());
            if (PamAssets.isEnabled() && ref != null) {
                cell.add(new PamActor(ref.path, ref.clip)).grow();
            } else {
                Label l = new Label("Z", skin, "medium");
                l.setColor(Color.SCARLET);
                cell.add(l).grow();
            }
        }

        // رسم گردوهای در حال حرکت (Bowling WallNuts)
        if (tile.getBowlingWallNuts() != null && !tile.getBowlingWallNuts().isEmpty()) {
            // نمایش گرافیکی گردو
            Label wLbl = new Label("O", skin, "big_outline");
            wLbl.setColor(Color.BROWN);
            cell.add(wLbl).grow();
        }

        // کلیک روی تایل
        cell.addListener(clickHandler(() -> {
            if (selectedNutIndex == null) {
                if (isPlantZone) Uimanager.showToast(stage, "Select a Wall-nut from the conveyor first.", true);
                return;
            }

            if (!isPlantZone) {
                Uimanager.showToast(stage, "You can only plant behind the red line (columns 0 to 2)!", true);
                return;
            }

            String result = controller.plantBowlings(row, col, selectedNutIndex);
            boolean isError = result.toLowerCase().contains("invalid")
                || result.toLowerCase().contains("only plant");

            Uimanager.showToast(stage, result, isError);

            if (!isError) {
                selectedNutIndex = null;
                refresh();
            }
        }));

        return cell;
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

        GameEngine engine = controller.getGameEngine();
        if (engine != null) {
            String message = engine.update(Math.min(delta, 1 / 20f));
            if (message != null && !message.isEmpty() && !message.equals(lastEngineMessage)) {
                lastEngineMessage = message;
                Uimanager.showToast(stage, message, false);
            }
        }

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
