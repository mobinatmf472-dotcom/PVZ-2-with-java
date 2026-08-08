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
import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.List;

/**
 * ‫منوی کلکسیون (فاز دو): طبق تصاویر مرجع - فهرست گیاهان/زامبی‌ها به‌صورت گرید کارت،‬
 * ‫نماد قفل روی مواردی که هنوز به‌دست نیامده‌اند، سطح (Level) و نوار پیشرفت روی کارت‌های باز،‬
 * ‫و با کلیک روی هر کارت یک صفحه‌ی جزئیات (آمار گیاه/زامبی) باز می‌شود.‬
 */
public class CollectionMenuView implements Screen {

    private enum Tab { PLANTS, ZOMBIES }

    private final Stage stage;
    private final Skin skin;
    private final CollectionMenuController controller = new CollectionMenuController();

    private Tab activeTab = Tab.PLANTS;
    private Table gridTable;
    private Label countLabel;

    public CollectionMenuView() {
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
        root.top();
        stage.addActor(root);

        Table header = new Table();
        TextButton backButton = new TextButton("< Back", skin);
        backButton.addListener(clickHandler(() -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        }));
        header.add(backButton).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("COLLECTION", skin, "title")).padTop(6).padBottom(10).row();

        Table tabs = new Table();
        tabs.add(tabButton("Plants", Tab.PLANTS)).pad(4);
        tabs.add(tabButton("Zombies", Tab.ZOMBIES)).pad(4);
        root.add(tabs).row();

        countLabel = new Label("", skin);
        root.add(countLabel).padTop(6).padBottom(10).row();

        gridTable = new Table();
        gridTable.top();
        ScrollPane scrollPane = new ScrollPane(gridTable, skin);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(760).height(430).row();

        refreshGrid();
    }

    private TextButton tabButton(String text, Tab tab) {
        TextButton button = new TextButton(text, skin, activeTab == tab ? "green-btn" : "default");
        button.addListener(clickHandler(() -> {
            activeTab = tab;
            rebuild();
        }));
        return button;
    }

    private void refreshGrid() {
        gridTable.clearChildren();
        Player player = GeneralApp.getCurrentPlayer();

        if (activeTab == Tab.PLANTS) {
            List<PlantType> allPlants = controller.getAllGamePlants();
            List<PlantType> owned = controller.getOwnedPlants();
            countLabel.setText("Plants Collected: " + owned.size() + " of " + allPlants.size());

            int columns = 6;
            int count = 0;
            for (PlantType plant : allPlants) {
                boolean isOwned = owned.contains(plant);
                int level = (player != null && isOwned) ? Math.max(1, player.getPlantLevel(plant)) : 0;
                gridTable.add(buildPlantCard(plant, isOwned, level)).width(110).height(120).pad(6);
                count++;
                if (count % columns == 0) gridTable.row();
            }
        } else {
            List<ZombieType> allZombies = controller.getAllGameZombies();
            List<ZombieType> seen = controller.getSeenZombies();
            countLabel.setText("Zombies Seen: " + seen.size() + " of " + allZombies.size());

            int columns = 6;
            int count = 0;
            for (ZombieType zombie : allZombies) {
                boolean isSeen = seen.contains(zombie);
                gridTable.add(buildZombieCard(zombie, isSeen)).width(110).height(120).pad(6);
                count++;
                if (count % columns == 0) gridTable.row();
            }
        }
    }

    private Table buildPlantCard(PlantType plant, boolean owned, int level) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable(owned ? "card-bg" : "progress-bg"));

        if (!owned) {
            Label lock = new Label("LOCKED", skin, "error");
            card.add(lock).expand().center().row();
            Label name = new Label(plant.getPlantName(), skin);
            name.setWrap(true);
            name.setFontScale(0.85f);
            name.setAlignment(Align.center);
            card.add(name).width(100).padBottom(6);
            card.addListener(clickHandler(() -> showPlantDetails(plant, false, 0)));
            return card;
        }

        Label levelLabel = new Label("Lv " + level, skin);
        Label nameLabel = new Label(plant.getPlantName(), skin);
        nameLabel.setWrap(true);
        nameLabel.setFontScale(0.85f);
        nameLabel.setAlignment(Align.center);

        ProgressBar progressBar = new ProgressBar(0, 4, 1, false, skin);
        progressBar.setValue(level);
        progressBar.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        card.add(levelLabel).top().left().pad(4).row();
        card.add(nameLabel).expand().width(100).row();
        card.add(progressBar).width(90).padBottom(6);

        card.addListener(clickHandler(() -> showPlantDetails(plant, true, level)));
        return card;
    }

    private Table buildZombieCard(ZombieType zombie, boolean seen) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable(seen ? "card-bg" : "progress-bg"));

        if (!seen) {
            Label lock = new Label("???", skin, "error");
            card.add(lock).expand().center().row();
            card.addListener(clickHandler(() -> showZombieDetails(zombie, false)));
            return card;
        }

        Label nameLabel = new Label(zombie.getZombieName(), skin);
        nameLabel.setWrap(true);
        nameLabel.setFontScale(0.85f);
        nameLabel.setAlignment(Align.center);
        card.add(nameLabel).expand().width(100).pad(6);

        card.addListener(clickHandler(() -> showZombieDetails(zombie, true)));
        return card;
    }

    // ---------------- دیالوگ جزئیات گیاه (شبیه تصویر مرجع Kernel-pult) ----------------
    private void showPlantDetails(PlantType plant, boolean owned, int level) {
        Dialog dialog = new Dialog("", skin);
        Table content = dialog.getContentTable();
        content.pad(20);

        content.add(new Label(plant.getPlantName(), skin, "title")).colspan(2).padBottom(4).row();
        if (owned) {
            content.add(new Label("Level " + level + " / 4", skin)).colspan(2).padBottom(12).row();
        } else {
            content.add(new Label("Not unlocked yet", skin, "error")).colspan(2).padBottom(12).row();
        }

        addStatRow(content, "Sun Cost", String.valueOf(plant.getSunCost()));
        addStatRow(content, "Toughness (HP)", String.valueOf(plant.getFirstHp()));
        addStatRow(content, "Recharge", plant.getRechargeSeconds() + "s");
        addStatRow(content, "Family", plant.getFamily().name());

        if (owned && level < 4) {
            TextButton upgradeBtn = new TextButton("Upgrade", skin, "green-btn");
            upgradeBtn.addListener(clickHandler(() -> {
                String result = controller.upgradePlant(plant.getPlantName());
                dialog.hide();
                Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                refreshGrid();
            }));
            content.add(upgradeBtn).colspan(2).padTop(12).width(200).height(45).row();
        } else if (!owned) {
            TextButton buyBtn = new TextButton("Purchase (2000 coins)", skin, "green-btn");
            buyBtn.addListener(clickHandler(() -> {
                String result = controller.purchasePlant(plant.getPlantName());
                dialog.hide();
                Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                refreshGrid();
            }));
            content.add(buyBtn).colspan(2).padTop(12).width(240).height(45).row();
        }

        dialog.button("Close");
        dialog.show(stage);
    }

    // ---------------- دیالوگ جزئیات زامبی (شبیه تصویر مرجع Conehead Zombie) ----------------
    private void showZombieDetails(ZombieType zombie, boolean seen) {
        Dialog dialog = new Dialog("", skin);
        Table content = dialog.getContentTable();
        content.pad(20);

        if (!seen) {
            content.add(new Label("???", skin, "title")).row();
            content.add(new Label("You haven't encountered this zombie yet.", skin)).padTop(8).row();
            dialog.button("Close");
            dialog.show(stage);
            return;
        }

        content.add(new Label(zombie.getZombieName(), skin, "title")).colspan(2).padBottom(12).row();
        addStatRow(content, "Toughness (HP)", String.valueOf(zombie.getFirstHp()));
        addStatRow(content, "Eat DPS", String.valueOf(zombie.getEatDps()));
        addStatRow(content, "Wave Cost", String.valueOf(zombie.getWaveCost()));

        dialog.button("Close");
        dialog.show(stage);
    }

    private void addStatRow(Table content, String label, String value) {
        Label labelWidget = new Label(label + ":", skin);
        Label valueWidget = new Label(value, skin);
        content.add(labelWidget).left().padRight(20).padBottom(6);
        content.add(valueWidget).left().padBottom(6).row();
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
