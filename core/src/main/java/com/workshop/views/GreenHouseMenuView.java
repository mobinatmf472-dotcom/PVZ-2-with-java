package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.GreenHouseController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Pot;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

/**
 * ‫منوی گلخانه (فاز دو): طبق تصویر مرجع - گرید گلدان‌ها با وضعیت (خالی/در حال رشد/آماده/قفل)‬
 * ‫و زمان باقی‌مانده تا رشد کامل، همراه با گزینه‌ی تسریع رشد با الماس.‬
 */
public class GreenHouseMenuView implements Screen {

    private final Stage stage;
    private final Skin skin;

    public GreenHouseMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        if (GeneralApp.getCurrentPlayer().getPots() == 0) {
            new GreenHouseController();
        }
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
        backButton.addListener(clickHandler(() -> Uimanager.setScreen(new MainMenuView())));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("GREEN HOUSE", skin, "big_outline")).padTop(6).padBottom(6).row();

        TextButton shopButton = new TextButton("Go to Shop", skin, "brown");
        shopButton.addListener(clickHandler(() -> Uimanager.setScreen(new ShopMenuView())));
        root.add(shopButton).width(180).height(40).padBottom(16).row();

        Table gridTable = new Table();
        // کنترلر شما y از ۱ تا ۴ و x از ۱ تا ۵ است
        for (int y = 1; y <= 4; y++) {
            for (int x = 1; x <= 5; x++) {
                gridTable.add(new PotWidget(x, y, skin)).width(140).height(130).pad(6);
            }
            gridTable.row();
        }
        ScrollPane scrollPane = new ScrollPane(gridTable, skin);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(780).height(420).row();
    }

    private ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    /**
     * ‫ویجت هر گلدان که وضعیت خودش را هر فریم به‌روزرسانی می‌کند (تایمر رشد).‬
     */
    private class PotWidget extends Table {
        private final int xPos, yPos;
        private final Label statusLabel;
        private final TextButton actionBtn;
        private final Table plantSlot;
        private String currentPlantShown = null;

        public PotWidget(int x, int y, Skin skin) {
            this.xPos = x;
            this.yPos = y;
//            setBackground(skin.getDrawable("image_ui_almanac_plant_card_10"));

            Label coordsLabel = new Label("Pot (" + x + "," + y + ")", skin, "secondary");
            coordsLabel.setColor(Color.LIGHT_GRAY);
            coordsLabel.setFontScale(0.8f);

            plantSlot = new Table();

            statusLabel = new Label("Checking...", skin, "default");
            statusLabel.setAlignment(Align.center);
            statusLabel.setWrap(true);
            statusLabel.setFontScale(0.75f);

            actionBtn = new TextButton("Action", skin, "green");
            actionBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleAction();
                }
            });

            add(coordsLabel).padTop(6).row();
            add(plantSlot).size(60, 60).row();
            add(statusLabel).expand().fill().width(120).pad(4).row();
            add(actionBtn).width(110).height(36).padBottom(6).row();
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            updatePotUI();
        }

        private void updatePotUI() {
            int index = (yPos - 1) * 5 + (xPos - 1);
            if (index >= GreenHouseController.pots.size()) return;
            Pot pot = GreenHouseController.pots.get(index);

            if (!pot.isActive()) {
                statusLabel.setText("LOCKED");
                statusLabel.setColor(Color.SALMON);
                actionBtn.setVisible(false);
                updatePlantSlot(null);
            } else if (pot.getPlantName() == null) {
                statusLabel.setText("EMPTY");
                statusLabel.setColor(Color.WHITE);
                actionBtn.setVisible(true);
                actionBtn.setText("Plant");
                updatePlantSlot(null);
            } else {
                updatePlantSlot(pot.getPlantName());
                long currentTimeSeconds = System.currentTimeMillis() / 1000;
                long totalPeriod = pot.getPlantName().equalsIgnoreCase("Marigold") ? 7200 : 28800;
                long secondsLeft = totalPeriod - (currentTimeSeconds - pot.getLastTakeIn());

                if (secondsLeft <= 0) {
                    statusLabel.setText(pot.getPlantName() + "\nREADY!");
                    statusLabel.setColor(Color.GOLD);
                    actionBtn.setVisible(true);
                    actionBtn.setText("Collect");
                } else {
                    long h = secondsLeft / 3600;
                    long m = (secondsLeft % 3600) / 60;
                    long s = secondsLeft % 60;
                    statusLabel.setText(pot.getPlantName() + "\n" + String.format("%02d:%02d:%02d", h, m, s));
                    statusLabel.setColor(Color.SKY);
                    actionBtn.setVisible(true);
                    actionBtn.setText("Grow (Gem)");
                }
            }
        }

        private void updatePlantSlot(String plantName) {
            if (java.util.Objects.equals(plantName, currentPlantShown)) return;
            currentPlantShown = plantName;
            plantSlot.clearChildren();
            if (plantName == null || !PamAssets.isEnabled()) return;

            PlantType type = PlantType.fromString(plantName);
            if (type == null) return;
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(type);
            if (ref != null) {
                plantSlot.add(new PamActor(ref.path, ref.clip)).size(56, 56);
            }
        }

        private void handleAction() {
            String btnText = actionBtn.getText().toString();
            String resultMessage = "";

            if (btnText.equals("Plant")) {
                resultMessage = GreenHouseController.doThePlant(xPos, yPos);
            } else if (btnText.equals("Collect")) {
                resultMessage = GreenHouseController.collect(xPos, yPos);
            } else if (btnText.equals("Grow (Gem)")) {
                resultMessage = GreenHouseController.grow(xPos, yPos);
            }

            Uimanager.showToast(stage, resultMessage, resultMessage.toLowerCase().contains("error"));
        }
    }

    @Override
    public void render(float delta) {
        PamAssets.update();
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
