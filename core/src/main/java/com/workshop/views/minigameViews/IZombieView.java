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
import com.workshop.controllers.menues.miniGamesController.IZombieController;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiFonts;

/**
 * گرافیک مینی‌گیم I, Zombie
 * امکان انتخاب زامبی با توجه به مقدار خورشید، کاشت در خطوط مجاز (از ستون 5 به بعد) و مشاهده وضعیت مغزها.
 */
public class IZombieView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final IZombieController controller = new IZombieController();
    private final GameController gameController = new GameController();

    private Table handRow;
    private Table gridTable;
    private ZombieType selectedZombieType = null;
    private String lastEngineMessage = "";
    private float refreshTimer = 0f;
    private static final float REFRESH_INTERVAL = 0.4f;

    public IZombieView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());

        // مقداردهی اولیه موتور بازی و دیتا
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

        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            System.out.println(gameController.exitGameMenu());
            Uimanager.setScreen(new com.workshop.views.GameChapterMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        // تولبار خورشید شما را هم رندر می‌کند
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("I, ZOMBIE", skin, "big_outline")).padTop(4).padBottom(10).row();

        // ---------------- لیست زامبی‌های قابل خرید ----------------
        handRow = new Table();
        root.add(handRow).padBottom(10).row();

        // ---------------- زمین بازی ----------------
        gridTable = new Table();
        root.add(gridTable).padBottom(10).row();

        Label hint = new Label("Select a zombie, then tap a tile on the RIGHT side (col 5+) to spawn. Eat all brains!",
            skin, "secondary");
        hint.setWrap(true);
        hint.setAlignment(Align.center);
        root.add(hint).width(650).row();

        refresh();
    }

    private void refresh() {
        CurrentGameData data = controller.getCurrentGameData();
        if (data == null) return;

        // ---- منوی خرید زامبی‌ها ----
        handRow.clearChildren();
        ZombieType[] availableZombies = {
            ZombieType.DEFAULT, ZombieType.BUCKET_HEAD,
            ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO
        };

        for (ZombieType zombieType : availableZombies) {
            boolean isSelected = zombieType == selectedZombieType;
            int price = IZombie.getZombiePrice(zombieType);
            boolean canAfford = data.getSunAmount() >= price;

            Table card = new Table();
            card.setTouchable(Touchable.enabled);
            // اگر خورشید کافی ندارد تیره شود
            card.setBackground(skin.getDrawable(isSelected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));
            card.setColor(canAfford ? Color.WHITE : Color.DARK_GRAY);

            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombieType);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, "idle")).size(50, 50).row();
            } else {
                Label l = new Label(zombieType.name().replace("_", " "), skin, "default");
                l.setFontScale(UiFonts.scale(0.4f));
                card.add(l).width(60).row();
            }

            // نمایش قیمت
            Label priceLbl = new Label(price + " Sun", skin, "default");
            priceLbl.setFontScale(UiFonts.scale(0.45f));
            priceLbl.setColor(canAfford ? Color.YELLOW : Color.RED);
            card.add(priceLbl);

            card.addListener(clickHandler(() -> {
                if (canAfford) {
                    selectedZombieType = isSelected ? null : zombieType;
                    refresh();
                } else {
                    Uimanager.showToast(stage, "Not enough sun!", true);
                }
            }));
            handRow.add(card).size(68, 75).pad(4);
        }

        // ---- زمین بازی ----
        gridTable.clearChildren();
        Tile[][] grid = data.getGamePlay();
        if (grid == null) return;

        IZombie strategy = (IZombie) data.getCurrGame().getGameStrategy();
        boolean[] brains = strategy.getBrainsEaten();

        for (int row = 0; row < grid.length; row++) {
            // ساخت سلول مغز (سمت چپ‌ترین قسمت نقشه)
            Table brainCell = new Table();
            brainCell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));
            boolean isEaten = (brains != null && brains.length > row) && brains[row];
            if (isEaten) {
                Label xLbl = new Label("X", skin, "big_outline");
                xLbl.setColor(Color.RED);
                brainCell.add(xLbl).grow();
            } else {
                Label brainLbl = new Label("BRAIN", skin, "secondary");
                brainLbl.setFontScale(UiFonts.scale(0.5f));
                brainLbl.setColor(Color.PINK);
                brainCell.add(brainLbl).grow();
            }
            gridTable.add(brainCell).size(58, 58).pad(1);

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

        // رنگ سلول: خطوطی که نمیشه زامبی کاشت قرمز روشن بشن
        boolean isSpawnZone = col >= 5 && col < Game.PLAYABLE_COLS;
        cell.setBackground(skin.getDrawable("image_ui_cards_store_promo_ribbon_10"));
        if (!isSpawnZone) {
            cell.setColor(new Color(1f, 0.7f, 0.7f, 1f)); // خط قرمز
        }

        if (tile == null) return cell;

        // رسم قبرها (Grave)
        if (tile.hasGrave()) {
            Label l = new Label("GRAVE", skin, "secondary");
            l.setFontScale(UiFonts.scale(0.4f));
            l.setColor(Color.LIGHT_GRAY);
            cell.add(l).grow();
        }

        // رسم گیاهان
        Plant plant = tile.getPlant();
        if (plant != null) {
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant.getPlantType());
            if (PamAssets.isEnabled() && ref != null) {
                cell.add(new PamActor(ref.path, ref.clip)).grow();
            } else {
                Label l = new Label(plant.getPlantType().getPlantName(), skin, "default");
                l.setFontScale(UiFonts.scale(0.5f));
                l.setColor(Color.GREEN);
                cell.add(l).grow();
            }
        }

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

        // هندل کردن کلیک برای ساخت زامبی
        if (isSpawnZone) {
            cell.addListener(clickHandler(() -> {
                if (selectedZombieType == null) {
                    Uimanager.showToast(stage, "Select a zombie first.", true);
                    return;
                }

                String result = controller.plantFromZombieHand(selectedZombieType, row, col);
                boolean isError = result.toLowerCase().contains("error")
                    || result.toLowerCase().contains("limit")
                    || result.toLowerCase().contains("not enough");

                Uimanager.showToast(stage, result, isError);

                if (!isError) {
                    selectedZombieType = null;
                    refresh();
                }
            }));
        } else {
            // کلیک در منطقه غیرمجاز
            cell.addListener(clickHandler(() -> {
                if (selectedZombieType != null) {
                    Uimanager.showToast(stage, "Can only spawn zombies in col 5 or beyond!", true);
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
