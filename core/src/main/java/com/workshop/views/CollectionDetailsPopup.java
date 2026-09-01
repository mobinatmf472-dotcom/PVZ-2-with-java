package com.workshop.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiFonts;

import java.util.List;

/**
 * ‫پاپ‌آپِ جزئیاتِ گیاه و زامبی در منوی کلکسیون.‬
 * ‫از CollectionMenuView جدا شده تا هر دو کلاس زیرِ محدودیتِ لینتر بمانند؛ رفتار تغییر نکرده.‬
 */
final class CollectionDetailsPopup {

    private final Stage stage;
    private final Skin skin;
    private final CollectionMenuController controller;
    private final Runnable onChanged;

    CollectionDetailsPopup(Stage stage, Skin skin, CollectionMenuController controller, Runnable onChanged) {
        this.stage = stage;
        this.skin = skin;
        this.controller = controller;
        this.onChanged = onChanged;
    }

    // ------------------------------------------------------------------ plants

    void showPlantDetails(PlantType plant, final boolean owned, final int level) {
        final List<PlantType> allPlants = controller.getAllGamePlants();
        final int index = allPlants.indexOf(plant);
        final PlantType target = plant;

        Uimanager.showOverlay(stage, plant.getPlantName(), 440, (content, close) -> {
            addPlantArt(content, target, owned);
            addPlantLevel(content, owned, level);
            content.add(buildPlantStats(target)).colspan(2).padBottom(14).row();
            addPlantAction(content, close, target, owned, level);
            addPlantNav(content, close, allPlants, index);
        });
    }

    private void addPlantArt(Table content, PlantType plant, boolean owned) {
        CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
        if (PamAssets.isEnabled() && ref != null && owned) {
            content.add(new PamActor(ref)).size(150, 150).padBottom(8).colspan(2).row();
        }
    }

    private void addPlantLevel(Table content, boolean owned, int level) {
        if (owned) {
            content.add(new Label("Level " + level + " / 4", skin, "medium"))
                    .colspan(2).padBottom(14).row();
            return;
        }
        Label notUnlocked = new Label("Not unlocked yet", skin, "default");
        notUnlocked.setColor(Color.SCARLET);
        content.add(notUnlocked).colspan(2).padBottom(14).row();
    }

    private Table buildPlantStats(PlantType plant) {
        Table statsGrid = new Table();
        addStatCell(statsGrid, "SUN COST", String.valueOf(plant.getSunCost()));
        addStatCell(statsGrid, "RECHARGE", plant.getRechargeSeconds() + "s");
        statsGrid.row();
        addStatCell(statsGrid, "TOUGHNESS", String.valueOf(plant.getFirstHp()));
        addStatCell(statsGrid, "FAMILY", plant.getFamily().name());
        statsGrid.row();
        return statsGrid;
    }

    private void addPlantAction(Table content, final Runnable close, final PlantType plant,
                                boolean owned, int level) {
        if (owned && level < 4) {
            TextButton upgradeBtn = new TextButton("Upgrade", skin, "green");
            upgradeBtn.addListener(CollectionUiKit.clickHandler(() ->
                    finishPlantAction(close, controller.upgradePlant(plant.getPlantName()))));
            content.add(upgradeBtn).colspan(2).padTop(4).width(200).height(45).row();
            return;
        }
        if (!owned) {
            TextButton buyBtn = new TextButton("Purchase (2000 coins)", skin, "green");
            buyBtn.addListener(CollectionUiKit.clickHandler(() ->
                    finishPlantAction(close, controller.purchasePlant(plant.getPlantName()))));
            content.add(buyBtn).colspan(2).padTop(4).width(260).height(45).row();
        }
    }

    private void finishPlantAction(Runnable close, String result) {
        close.run();
        Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
        onChanged.run();
    }

    private void addPlantNav(Table content, final Runnable close,
                             final List<PlantType> allPlants, final int index) {
        if (allPlants.isEmpty()) return;
        Table navRow = new Table();
        ImageButton prevBtn = new ImageButton(skin, "previous");
        ImageButton nextBtn = new ImageButton(skin, "next");
        prevBtn.addListener(CollectionUiKit.clickHandler(() ->
                openPlantAt(close, allPlants, (index - 1 + allPlants.size()) % allPlants.size())));
        nextBtn.addListener(CollectionUiKit.clickHandler(() ->
                openPlantAt(close, allPlants, (index + 1) % allPlants.size())));
        navRow.add(prevBtn).size(40).expandX().left();
        navRow.add(nextBtn).size(40).right();
        content.add(navRow).colspan(2).fillX().padTop(10).row();
    }

    private void openPlantAt(Runnable close, List<PlantType> allPlants, int target) {
        close.run();
        PlantType plant = allPlants.get(target);
        boolean owned = controller.getOwnedPlants().contains(plant);
        Player player = GeneralApp.getCurrentPlayer();
        int level = (player != null && owned) ? Math.max(1, player.getPlantLevel(plant)) : 0;
        showPlantDetails(plant, owned, level);
    }

    // ----------------------------------------------------------------- zombies

    void showZombieDetails(ZombieType zombie, boolean seen) {
        final List<ZombieType> allZombies = controller.getAllGameZombies();
        final int index = allZombies.indexOf(zombie);
        final ZombieType target = zombie;

        if (!seen) {
            Uimanager.showOverlay(stage, "???", 380, (content, close) ->
                    content.add(new Label("You haven't encountered this zombie yet.", skin, "default"))
                            .width(320).padTop(8).row());
            return;
        }

        Uimanager.showOverlay(stage, zombie.getZombieName(), 440, (content, close) -> {
            addZombieArt(content, target);
            content.add(buildZombieStats(target)).colspan(2).padBottom(14).row();
            addZombieNav(content, close, allZombies, index);
        });
    }

    private void addZombieArt(Table content, ZombieType zombie) {
        CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
        if (PamAssets.isEnabled() && ref != null) {
            content.add(new PamActor(ref)).size(150, 150).padBottom(10).colspan(2).row();
        }
    }

    private Table buildZombieStats(ZombieType zombie) {
        Table statsGrid = new Table();
        addStatCell(statsGrid, "TOUGHNESS", String.valueOf(zombie.getFirstHp()));
        addStatCell(statsGrid, "EAT DPS", String.valueOf(zombie.getEatDps()));
        statsGrid.row();
        addStatCell(statsGrid, "WAVE COST", String.valueOf(zombie.getWaveCost()));
        statsGrid.row();
        return statsGrid;
    }

    private void addZombieNav(Table content, final Runnable close,
                              final List<ZombieType> allZombies, final int index) {
        if (allZombies.isEmpty()) return;
        Table navRow = new Table();
        ImageButton prevBtn = new ImageButton(skin, "previous");
        ImageButton nextBtn = new ImageButton(skin, "next");
        prevBtn.addListener(CollectionUiKit.clickHandler(() ->
                openZombieAt(close, allZombies, (index - 1 + allZombies.size()) % allZombies.size())));
        nextBtn.addListener(CollectionUiKit.clickHandler(() ->
                openZombieAt(close, allZombies, (index + 1) % allZombies.size())));
        navRow.add(prevBtn).size(40).expandX().left();
        navRow.add(nextBtn).size(40).right();
        content.add(navRow).colspan(2).fillX().padTop(6).row();
    }

    private void openZombieAt(Runnable close, List<ZombieType> allZombies, int target) {
        close.run();
        ZombieType zombie = allZombies.get(target);
        showZombieDetails(zombie, controller.getSeenZombies().contains(zombie));
    }

    /** ‫یک خانه‌ی آمار تو شبکه‌ی دوستونه (اسم کوچیک بالا + مقدار درشت‌تر پایین).‬ */
    private void addStatCell(Table grid, String label, String value) {
        Table cell = new Table();
        Label labelWidget = new Label(label, skin, "secondary");
        labelWidget.setFontScale(UiFonts.scale(0.8f));
        Label valueWidget = new Label(value, skin, "medium");
        cell.add(labelWidget).row();
        cell.add(valueWidget).row();
        grid.add(cell).width(190).pad(6);
    }
}
