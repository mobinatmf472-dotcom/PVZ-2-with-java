package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.inputHandlers.GameInputHandler;


public class SeedPacketWidget extends Button {


    private static final String PACKET_BG_DRAWABLE = "image_ui_generic_guaranteed_bg_10";

    private static final float PADDING = 6f;
    private static final float COST_LABEL_HEIGHT = 24f;
    private static final float BOOST_LABEL_SIZE = 24f;


    private static final float PACKET_ICON_SCALE = 0.55f;


    private static final float ICON_TARGET_PADDING = 8f;
    private static final float MAX_ICON_SCALE = 1f;

    private final PlantType type;
    private final PlantType iconType;
    private final boolean grayscaleIcon;
    private final GameHud hud;
    private final PlantAnimator plantAnimator;
    private final boolean usePamIcon;
    private final float iconScale;
    private float iconAnimTime = 0f;
    private final Label costLabel;
    private final Label cooldownLabel;
    private final Label boostLabel;

    public SeedPacketWidget(final PlantType type, final GameHud hud) {


        super(buildStyle(hud.getSkin(), hud.getPacketBackgroundFallback()));
        this.type = type;
        this.hud = hud;
        this.iconType = resolveIconType(type);
        this.grayscaleIcon = (type == PlantType.IMITATER && this.iconType != type);
        float size = GameHud.SEED_PACKET_SIZE;
        Skin skin = hud.getSkin();


        plantAnimator = hud.getPlantAnimator();
        usePamIcon = plantAnimator != null && plantAnimator.hasAnimationFor(iconType);
        iconScale = computeIconScale(size);
        if (usePamIcon) {
            PamIconActor iconActor = new PamIconActor();
            iconActor.setBounds(0, 0, size, size);
            addActor(iconActor);
        } else {
            Label nameLabel = new Label(iconType.getPlantName(), skin, "secondary");
            nameLabel.setAlignment(Align.center);
            nameLabel.setWrap(true);
            nameLabel.setBounds(2f, COST_LABEL_HEIGHT, size - 4f, size - COST_LABEL_HEIGHT - BOOST_LABEL_SIZE - 2f);
            addActor(nameLabel);
        }


        costLabel = new Label(String.valueOf(iconType.getSunCost()), skin);
        costLabel.setAlignment(Align.center);
        costLabel.setBounds(0, 0, size, COST_LABEL_HEIGHT);
        addActor(costLabel);


        cooldownLabel = new Label("", skin, "medium_outline");
        cooldownLabel.setAlignment(Align.center);
        cooldownLabel.setBounds(0, size / 2f - 16f, size, 32f);
        addActor(cooldownLabel);


        boostLabel = new Label("B", skin, "medium_outline");
        boostLabel.setAlignment(Align.center);
        boostLabel.setBounds(size - BOOST_LABEL_SIZE - 2f, size - BOOST_LABEL_SIZE - 2f,
            BOOST_LABEL_SIZE, BOOST_LABEL_SIZE);
        addActor(boostLabel);

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hud.notifySeedPacketClicked(type);
            }
        });
    }

    private static PlantType resolveIconType(PlantType type) {
        if (type != PlantType.IMITATER) return type;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null && gameData.getImitaterCopiedType() != null) {
            return gameData.getImitaterCopiedType();
        }
        return type;
    }


    private float computeIconScale(float size) {
        if (plantAnimator == null) return PACKET_ICON_SCALE;

        Rectangle bounds = plantAnimator.getPlantBounds(iconType);
        if (bounds == null || bounds.width <= 0 || bounds.height <= 0) return PACKET_ICON_SCALE;

        float targetWidth = size - ICON_TARGET_PADDING * 2f;
        float targetHeight = size - COST_LABEL_HEIGHT - ICON_TARGET_PADDING;

        float fitScale = Math.min(targetWidth / bounds.width, targetHeight / bounds.height);
        return Math.min(fitScale, MAX_ICON_SCALE);
    }


    private static ButtonStyle buildStyle(Skin skin, Drawable fallbackBackground) {
        ButtonStyle style = new ButtonStyle();
        Drawable background = skin.has(PACKET_BG_DRAWABLE, Drawable.class)
            ? skin.get(PACKET_BG_DRAWABLE, Drawable.class)
            : fallbackBackground;
        style.up = background;
        style.down = background;
        return style;
    }


    @Override
    public void draw(Batch batch, float parentAlpha) {
        GameInputHandler inputHandler = hud.getInputHandler();
        boolean selected = inputHandler != null
            && inputHandler.getMode() == GameInputHandler.Mode.PLANT
            && inputHandler.getSelectedPlantType() == type;

        setColor(selected ? GameHud.SELECTED_TINT : Color.WHITE);

        super.draw(batch, parentAlpha);
    }


    private class PamIconActor extends Actor {
        @Override
        public void draw(Batch batch, float parentAlpha) {
            Color c = SeedPacketWidget.this.getColor();
            batch.setColor(c.r, c.g, c.b, c.a * parentAlpha);
            plantAnimator.drawPlant(batch, iconType, "idle", iconAnimTime,
                getX() + getWidth() / 2f, getY() + getHeight() * 0.58f, iconScale, grayscaleIcon);
            batch.setColor(Color.WHITE);
        }
    }


    @Override
    public void act(float delta) {
        super.act(delta);
        iconAnimTime += delta;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        costLabel.setText(String.valueOf(iconType.getSunCost()));
        float remaining = hud.remainingCooldownSeconds(type, gameData);
        cooldownLabel.setText(remaining > 0.05f ? String.format("%.1f", remaining) : "");

        boolean boosted = gameData.getBoostedPlantTypes() != null
            && gameData.getBoostedPlantTypes().contains(type);
        boostLabel.setVisible(boosted);
    }
}
