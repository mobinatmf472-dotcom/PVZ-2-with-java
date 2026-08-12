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
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.PlantCardActor;

import java.util.List;

/**
 * ‫منوی کلکسیون (فاز دو): طبق تصاویر مرجع - فهرست گیاهان/زامبی‌ها به‌صورت گرید کارت،‬
 * ‫نماد قفل روی مواردی که هنوز به‌دست نیامده‌اند، سطح (Level) و نوار پیشرفت روی کارت‌های باز،‬
 * ‫و با کلیک روی هر کارت یک پاپ‌آپ جزئیات (آمار گیاه/زامبی) باز می‌شود.‬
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
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("COLLECTION", skin, "big_outline")).padTop(6).padBottom(10).row();

        Table tabs = new Table();
        tabs.add(tabButton("Plants", Tab.PLANTS)).pad(4);
        tabs.add(tabButton("Zombies", Tab.ZOMBIES)).pad(4);
        root.add(tabs).row();

        countLabel = new Label("", skin, "secondary");
        root.add(countLabel).padTop(6).padBottom(10).row();

        gridTable = new Table();
        gridTable.top();
        ScrollPane scrollPane = new ScrollPane(gridTable, skin);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(760).height(430).row();

        refreshGrid();
    }

    private TextButton tabButton(String text, Tab tab) {
        TextButton button = new TextButton(text, skin, activeTab == tab ? "green" : "brown");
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
                gridTable.add(buildPlantCard(plant, isOwned, level)).width(112).height(122).pad(6);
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
                gridTable.add(buildZombieCard(zombie, isSeen)).width(112).height(122).pad(6);
                count++;
                if (count % columns == 0) gridTable.row();
            }
        }
    }

    private Table buildPlantCard(PlantType plant, boolean owned, int level) {
        PlantCardActor card = new PlantCardActor(skin, plant, owned,
                owned ? "Lv " + level : null, owned ? null : plant.getPlantName(), false);

        if (owned) {
            ProgressBar progressBar = new ProgressBar(0, 4, 1, false, skin, "xp_green");
            progressBar.setValue(level);
            progressBar.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
            card.add(progressBar).width(90).padBottom(6);
        }

        card.addListener(clickHandler(() -> showPlantDetails(plant, owned, level)));
        return card;
    }

    private Table buildZombieCard(ZombieType zombie, boolean seen) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable("image_ui_almanac_plant_card_10"));

        if (!seen) {
            Label lock = new Label("???", skin, "secondary");
            lock.setColor(Color.SCARLET);
            card.add(lock).expand().center().row();
            card.addListener(clickHandler(() -> showZombieDetails(zombie, false)));
            return card;
        }

        CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
        if (PamAssets.isEnabled() && ref != null) {
            PamActor actor = new PamActor(ref.path, ref.clip);
            card.add(actor).size(84, 84).expand().padTop(6).row();
        } else {
            Label nameLabel = new Label(zombie.getZombieName(), skin, "default");
            nameLabel.setWrap(true);
            nameLabel.setFontScale(0.7f);
            nameLabel.setAlignment(Align.center);
            card.add(nameLabel).expand().width(100).pad(6).row();
        }

        Label caption = new Label(zombie.getZombieName(), skin, "secondary");
        caption.setWrap(true);
        caption.setFontScale(0.6f);
        caption.setAlignment(Align.center);
        card.add(caption).width(100).padBottom(4);

        card.addListener(clickHandler(() -> showZombieDetails(zombie, true)));
        return card;
    }

    // ---------------- پاپ‌آپ جزئیات گیاه (شبیه تصویر مرجع Kernel-pult) ----------------
    private void showPlantDetails(PlantType plant, boolean owned, int level) {
        List<PlantType> allPlants = controller.getAllGamePlants();
        int index = allPlants.indexOf(plant);

        Uimanager.showOverlay(stage, plant.getPlantName(), 440, (content, close) -> {
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
            if (PamAssets.isEnabled() && ref != null && owned) {
                content.add(new PamActor(ref.path, ref.clip)).size(150, 150).padBottom(8).colspan(2).row();
            }

            if (owned) {
                content.add(new Label("Level " + level + " / 4", skin, "medium")).colspan(2).padBottom(14).row();
            } else {
                Label notUnlocked = new Label("Not unlocked yet", skin, "default");
                notUnlocked.setColor(Color.SCARLET);
                content.add(notUnlocked).colspan(2).padBottom(14).row();
            }

            // ---- شبکه‌ی دوستونه‌ی آمار (مثل تصویر مرجع: Sun Cost | Recharge, Toughness | Family) ----
            Table statsGrid = new Table();
            addStatCell(statsGrid, "SUN COST", String.valueOf(plant.getSunCost()));
            addStatCell(statsGrid, "RECHARGE", plant.getRechargeSeconds() + "s");
            statsGrid.row();
            addStatCell(statsGrid, "TOUGHNESS", String.valueOf(plant.getFirstHp()));
            addStatCell(statsGrid, "FAMILY", plant.getFamily().name());
            statsGrid.row();
            content.add(statsGrid).colspan(2).padBottom(14).row();

            if (owned && level < 4) {
                TextButton upgradeBtn = new TextButton("Upgrade", skin, "green");
                upgradeBtn.addListener(clickHandler(() -> {
                    String result = controller.upgradePlant(plant.getPlantName());
                    close.run();
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                    refreshGrid();
                }));
                content.add(upgradeBtn).colspan(2).padTop(4).width(200).height(45).row();
            } else if (!owned) {
                TextButton buyBtn = new TextButton("Purchase (2000 coins)", skin, "green");
                buyBtn.addListener(clickHandler(() -> {
                    String result = controller.purchasePlant(plant.getPlantName());
                    close.run();
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                    refreshGrid();
                }));
                content.add(buyBtn).colspan(2).padTop(4).width(260).height(45).row();
            }

            // ---- پیکان قبلی/بعدی (مثل تصویر مرجع، پایین چپ/راست کارت) ----
            if (!allPlants.isEmpty()) {
                Table navRow = new Table();
                ImageButton prevBtn = new ImageButton(skin, "previous");
                ImageButton nextBtn = new ImageButton(skin, "next");
                prevBtn.addListener(clickHandler(() -> {
                    close.run();
                    int prevIndex = (index - 1 + allPlants.size()) % allPlants.size();
                    PlantType prevPlant = allPlants.get(prevIndex);
                    boolean prevOwned = controller.getOwnedPlants().contains(prevPlant);
                    Player p = GeneralApp.getCurrentPlayer();
                    int prevLevel = (p != null && prevOwned) ? Math.max(1, p.getPlantLevel(prevPlant)) : 0;
                    showPlantDetails(prevPlant, prevOwned, prevLevel);
                }));
                nextBtn.addListener(clickHandler(() -> {
                    close.run();
                    int nextIndex = (index + 1) % allPlants.size();
                    PlantType nextPlant = allPlants.get(nextIndex);
                    boolean nextOwned = controller.getOwnedPlants().contains(nextPlant);
                    Player p = GeneralApp.getCurrentPlayer();
                    int nextLevel = (p != null && nextOwned) ? Math.max(1, p.getPlantLevel(nextPlant)) : 0;
                    showPlantDetails(nextPlant, nextOwned, nextLevel);
                }));
                navRow.add(prevBtn).size(40).expandX().left();
                navRow.add(nextBtn).size(40).right();
                content.add(navRow).colspan(2).fillX().padTop(10).row();
            }
        });
    }

    // ---------------- پاپ‌آپ جزئیات زامبی (شبیه تصویر مرجع Conehead Zombie) ----------------
    private void showZombieDetails(ZombieType zombie, boolean seen) {
        List<ZombieType> allZombies = controller.getAllGameZombies();
        int index = allZombies.indexOf(zombie);

        if (!seen) {
            Uimanager.showOverlay(stage, "???", 380, (content, close) ->
                    content.add(new Label("You haven't encountered this zombie yet.", skin, "default"))
                            .width(320).padTop(8).row());
            return;
        }

        Uimanager.showOverlay(stage, zombie.getZombieName(), 440, (content, close) -> {
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
            if (PamAssets.isEnabled() && ref != null) {
                content.add(new PamActor(ref.path, ref.clip)).size(150, 150).padBottom(10).colspan(2).row();
            }

            Table statsGrid = new Table();
            addStatCell(statsGrid, "TOUGHNESS", String.valueOf(zombie.getFirstHp()));
            addStatCell(statsGrid, "EAT DPS", String.valueOf(zombie.getEatDps()));
            statsGrid.row();
            addStatCell(statsGrid, "WAVE COST", String.valueOf(zombie.getWaveCost()));
            statsGrid.row();
            content.add(statsGrid).colspan(2).padBottom(14).row();

            if (!allZombies.isEmpty()) {
                Table navRow = new Table();
                ImageButton prevBtn = new ImageButton(skin, "previous");
                ImageButton nextBtn = new ImageButton(skin, "next");
                prevBtn.addListener(clickHandler(() -> {
                    close.run();
                    int prevIndex = (index - 1 + allZombies.size()) % allZombies.size();
                    ZombieType prevZombie = allZombies.get(prevIndex);
                    showZombieDetails(prevZombie, controller.getSeenZombies().contains(prevZombie));
                }));
                nextBtn.addListener(clickHandler(() -> {
                    close.run();
                    int nextIndex = (index + 1) % allZombies.size();
                    ZombieType nextZombie = allZombies.get(nextIndex);
                    showZombieDetails(nextZombie, controller.getSeenZombies().contains(nextZombie));
                }));
                navRow.add(prevBtn).size(40).expandX().left();
                navRow.add(nextBtn).size(40).right();
                content.add(navRow).colspan(2).fillX().padTop(6).row();
            }
        });
    }

    /** یک خانه‌ی آمار تو شبکه‌ی دوستونه (اسم کوچیک بالا + مقدار درشت‌تر پایین)، مثل کارت‌های مرجع. */
    private void addStatCell(Table grid, String label, String value) {
        Table cell = new Table();
        Label labelWidget = new Label(label, skin, "secondary");
        labelWidget.setFontScale(0.8f);
        Label valueWidget = new Label(value, skin, "medium");
        cell.add(labelWidget).row();
        cell.add(valueWidget).row();
        grid.add(cell).width(190).pad(6);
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
