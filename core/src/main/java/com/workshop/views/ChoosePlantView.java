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
import com.workshop.controllers.menues.ChoosePlantController;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.pam.PlantCardActor;

import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی انتخاب گیاهان (فاز دو): طبق تصویر مرجع - فهرست گیاهان قابل‌دسترس (باز شده و مجاز در این‬
 * ‫مرحله)، هزینه‌ی خورشیدی، امکان تقویت (Boost) با الماس، و دکمه‌ی شروع بازی. کارت هر گیاه دقیقاً‬
 * ‫همون Actor مشترکیه که تو منوی کلکسیون هم استفاده می‌شه (PlantCardActor) - طبق تأکید سند برای‬
 * ‫جلوگیری از کد تکراری.‬
 */
public class ChoosePlantView implements Screen {

    private final Chapter chapter;
    private final Stage stage;
    private final Skin skin;
    private final ChoosePlantController controller = new ChoosePlantController();

    private Table slotsRow;
    private Table gridTable;
    private Label slotsLabel;

    public ChoosePlantView(Chapter chapter) {
        this.chapter = chapter;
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
            controller.exit();
            Uimanager.setScreen(chapter != null ? new ChapterLevelMapView(chapter) : new GameChapterMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("CHOOSE YOUR PLANTS", skin, "big_outline")).padTop(4).padBottom(10).row();

        // ---------------- ردیف گیاهان انتخاب‌شده (شبیه نوار بذر بالای صفحه‌ی مرجع) ----------------
        slotsRow = new Table();
        root.add(slotsRow).padBottom(6).row();

        slotsLabel = new Label("", skin, "secondary");
        root.add(slotsLabel).padBottom(14).row();

        // ---------------- گرید گیاهان قابل‌دسترس ----------------
        gridTable = new Table();
        gridTable.top();
        ScrollPane scrollPane = new ScrollPane(gridTable, skin);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(780).height(340).row();

        // ---------------- دکمه‌ی شروع بازی ----------------
        TextButton startButton = new TextButton("LET'S ROCK!", skin, "green");
        startButton.getLabel().setFontScale(UiFonts.scale(1.2f));
        startButton.addListener(clickHandler(this::handleStartGame));
        root.add(startButton).width(240).height(60).padTop(16).row();

        refreshAll();
    }

    private void refreshAll() {
        refreshSlotsRow();
        refreshGrid();
    }

    private void refreshSlotsRow() {
        slotsRow.clearChildren();
        List<PlantType> selected = controller.getSelectedPlants();
        for (PlantType plant : selected) {
            PlantCardActor slot = new PlantCardActor(skin, plant, true, null, null, true);
            slot.addListener(clickHandler(() -> {
                controller.removePlant(plant.getPlantName());
                refreshAll();
            }));
            slotsRow.add(slot).size(64, 64).pad(4);
        }
        int emptySlots = controller.getMaxSlots() - selected.size();
        for (int i = 0; i < emptySlots; i++) {
            Table empty = new Table();
            empty.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
            slotsRow.add(empty).size(64, 64).pad(4);
        }
        slotsLabel.setText("Selected: " + selected.size() + " / " + controller.getMaxSlots());
    }

    private void refreshGrid() {
        gridTable.clearChildren();
        List<PlantType> available = controller.getAvailablePlants();
        List<PlantType> selected = controller.getSelectedPlants();
        List<PlantType> boosted = controller.getBoostedPlants();

        if (available.isEmpty()) {
            gridTable.add(new Label("No plants available for this level.", skin, "default")).pad(20);
            return;
        }

        int columns = 6;
        int count = 0;
        for (PlantType plant : available) {
            boolean isSelected = selected.contains(plant);
            String caption = plant.getPlantName() + (boosted.contains(plant) ? " (Boosted)" : "");
            PlantCardActor card = new PlantCardActor(skin, plant, true,
                    "Sun: " + plant.getSunCost(), caption, isSelected);

            PlantType locker = controller.getFamilyLocker(plant);
            if (locker != null && !isSelected) {
                Label lockedInfo = new Label("Family taken by\n" + locker.getPlantName(), skin, "secondary");
                lockedInfo.setColor(Color.SCARLET);
                lockedInfo.setFontScale(UiFonts.scale(0.6f));
                lockedInfo.setAlignment(Align.center);
                card.add(lockedInfo).padTop(2);
            }

            card.addListener(clickHandler(() -> togglePlant(plant)));

            Stack stack = new Stack();
            stack.add(card);
            if (!isSelected && !boosted.contains(plant)) {
                Table boostCorner = new Table();
                boostCorner.bottom().right();
                TextButton boostBtn = new TextButton("Boost", skin, "purple");
                boostBtn.getLabel().setFontScale(UiFonts.scale(0.6f));
                boostBtn.addListener(clickHandler(() -> {
                    String result = controller.boostPlant(plant.getPlantName());
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error")
                            || result.toLowerCase().contains("need"));
                    refreshGrid();
                }));
                boostCorner.add(boostBtn).size(50, 24).pad(2);
                stack.add(boostCorner);
            }

            gridTable.add(stack).width(112).height(122).pad(6);
            count++;
            if (count % columns == 0) gridTable.row();
        }
    }

    private void togglePlant(PlantType plant) {
        List<PlantType> selected = controller.getSelectedPlants();
        String result;
        if (selected.contains(plant)) {
            result = controller.removePlant(plant.getPlantName());
        } else {
            result = controller.addPlant(plant.getPlantName());
        }
        boolean isError = result.toLowerCase().contains("error");
        if (isError) {
            Uimanager.showToast(stage, result, true);
        }
        refreshAll();

        if (controller.isImitaterPendingCopy()) {
            showImitaterCopyPicker();
        }
    }

    /** ‫وقتی Imitater انتخاب می‌شه، باید مشخص کنیم کدوم گیاه‌ دیگه رو کپی کنه. */
    private void showImitaterCopyPicker() {
        List<PlantType> candidates = controller.getSelectedPlants();
        candidates.removeIf(p -> p == PlantType.IMITATER);

        Uimanager.showOverlay(stage, "Imitater: Copy Which Plant?", 420, (content, close) -> {
            for (PlantType candidate : candidates) {
                TextButton pickBtn = new TextButton(candidate.getPlantName(), skin, "brown");
                pickBtn.addListener(clickHandler(() -> {
                    String result = controller.copyImitater(candidate.getPlantName());
                    close.run();
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                    refreshAll();
                }));
                content.add(pickBtn).width(300).height(40).pad(4).row();
            }
        });
    }

    private void handleStartGame() {
        String result = controller.startGame();
        if (result.startsWith("Error:")) {
            Uimanager.showToast(stage, result, true);
            return;
        }

        // ۱. انتقال به اسکرین گرافیکی بازی (GameScreen از فایل زیپ)
        // این اسکرین خودش GameView و GameHud را لود می‌کند
        com.workshop.views.screens.GameScreen gameScreen = new com.workshop.views.screens.GameScreen(Uimanager.getMain());
        Uimanager.setScreen(gameScreen);
    }
    private ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    @Override
    public void render(float delta) {
        com.workshop.views.pam.PamAssets.update();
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
