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
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.VaseBreakerController;
import com.workshop.models.Game;
import com.workshop.models.Vase;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.VaseAssets;

import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * ‫نسخه‌ی گرافیکی مینی‌گیم Vase Breaker: زمین بازی زنده (با تیک واقعی GameEngine هر فریم)، کوزه‌های‬
 * ‫واقعی بازی که با کلیک می‌شکنن، و دست گیاهانی که از کوزه به‌دست اومدن و می‌شه کاشتشون.‬
 */
public class VaseBreakerView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final VaseBreakerController controller = new VaseBreakerController();
    private final GameController gameController = new GameController();

    private Table handRow;
    private Table gridTable;
    private PlantType selectedHandPlant = null;
    private String lastEngineMessage = "";
    private float refreshTimer = 0f;
    private static final float REFRESH_INTERVAL = 0.4f; // تا انیمیشن‌های PamActor هر فریم ری‌ست نشن

    public VaseBreakerView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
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

        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            System.out.println(gameController.exitGameMenu());
            Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("VASE BREAKER", skin, "big_outline")).padTop(4).padBottom(10).row();

        // ---------------- دست گیاهان (از شکستن کوزه‌های سبز به‌دست میان) ----------------
        handRow = new Table();
        root.add(handRow).padBottom(10).row();

        // ---------------- زمین بازی ----------------
        gridTable = new Table();
        root.add(gridTable).padBottom(10).row();

        Label hint = new Label("Tap a vase to break it. Pick a plant from your hand, then tap an empty tile to plant it.",
                skin, "secondary");
        hint.setWrap(true);
        hint.setAlignment(Align.center);
        root.add(hint).width(650).row();

        refresh();
    }

    private void refresh() {
        CurrentGameData data = controller.getCurrentGameData();
        if (data == null) return;

        // ---- دست گیاهان ----
        handRow.clearChildren();
        List<PlantType> hand = controller.getHandList();
        for (PlantType plant : hand) {
            boolean isSelected = plant == selectedHandPlant;
            Table card = new Table();
            card.setBackground(skin.getDrawable(isSelected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, ref.clip)).size(50, 50);
            } else {
                Label l = new Label(plant.getPlantName(), skin, "default");
                l.setFontScale(UiFonts.scale(0.6f));
                card.add(l).width(60);
            }
            card.addListener(clickHandler(() -> {
                selectedHandPlant = isSelected ? null : plant;
                refresh();
            }));
            handRow.add(card).size(64, 64).pad(4);
        }
        if (hand.isEmpty()) {
            handRow.add(new Label("(no plants in hand yet - break a green vase!)", skin, "secondary"));
        }

        // ---- زمین بازی ----
        gridTable.clearChildren();
        Tile[][] grid = data.getGamePlay();
        if (grid == null) return;

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                gridTable.add(buildTileActor(grid[row][col], row, col)).size(58, 58).pad(1);
            }
            gridTable.row();
        }
    }

    private Table buildTileActor(Tile tile, int row, int col) {
        Table cell = new Table();

        // === این خط بسیار مهم است: فعال کردن کلیک برای خانه‌های خالی ===
        cell.setTouchable(Touchable.enabled);

        boolean playable = col < Game.PLAYABLE_COLS;
        cell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));
        if (tile == null) return cell;

        Vase vase = tile.getVase();
        if (vase != null) {
            if (PamAssets.isEnabled()) {
                cell.add(new PamActor(VaseAssets.pathFor(vase.getType()), "idle")).grow();
            } else {
                Label l = new Label("VASE", skin, "secondary");
                l.setFontScale(UiFonts.scale(0.5f));
                cell.add(l).grow();
            }
            cell.addListener(clickHandler(() -> {
                String result = controller.breakVase(col, row);
                Uimanager.showToast(stage, result, result.toLowerCase().contains("error")
                    || result.toLowerCase().contains("no vase"));
                refresh(); // رفرش آنی بعد از شکستن کوزه
            }));
            return cell;
        }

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

        if (playable && plant == null && (tile.getZombies() == null || tile.getZombies().isEmpty())) {
            cell.addListener(clickHandler(() -> {
                if (selectedHandPlant == null) {
                    // اگر می‌خواهید وقتی گیاهی در دست نیست و روی زمین خالی کلیک می‌کند ارور ندهد،
                    // می‌توانید خط زیر را کامنت کنید تا فقط هیچ اتفاقی نیفتد.
                    Uimanager.showToast(stage, "Select a plant from your hand first.", true);
                    return;
                }
                String result = controller.plantPlant(selectedHandPlant.getPlantName(), col, row);
                boolean isError = result.toLowerCase().contains("error") || result.toLowerCase().contains("occupied")
                    || result.toLowerCase().contains("not in hand");

                Uimanager.showToast(stage, result, isError);

                if (!isError) {
                    selectedHandPlant = null; // خالی کردن دست
                    refresh(); // رفرش آنی برای اینکه گیاه بلافاصله روی زمین دیده شود
                }
            }));
        }

        return cell;
    }

    private InputListener clickHandler(Runnable action) {
        return new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                action.run();
                return true; // ثبت موفقیت‌آمیز کلیک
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
