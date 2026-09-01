package com.workshop.views.pam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.ui.CardFrameDrawable;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

public class PlantCardActor extends Table {

    public PlantCardActor(Skin skin, PlantType plant, boolean unlocked,
                          String topBadge, String caption, boolean highlighted) {
        if (UiAssets.isEnabled()) {
            com.badlogic.gdx.scenes.scene2d.utils.Drawable frame = !unlocked
                ? CardFrameDrawable.locked()
                : (highlighted ? CardFrameDrawable.plantSelected() : CardFrameDrawable.plant());
            if (frame != null) setBackground(frame);
        }
        pad(4f, 5f, 4f, 5f);

        if (highlighted) {
            setColor(new Color(0.75f, 1f, 0.75f, 1f));
        }

        if (topBadge != null) {
            Label badge = new Label(topBadge, skin, "medium_outline");
            badge.setFontScale(UiFonts.scale(0.6f));
            badge.setColor(1f, 0.87f, 0.38f, 1f);
            add(badge).top().right().expandX().row();
        }

        if (!unlocked) {
            Image lock = UiAssets.image(UiAssets.UNCOMPRESSED, "lock_medium");
            if (lock != null) {
                add(lock).size(38f, 51f).expand().center().row();
            } else {
                Label locked = new Label("LOCKED", skin, "secondary");
                locked.setFontScale(UiFonts.scale(0.7f));
                locked.setColor(Color.SCARLET);
                add(locked).expand().center().row();
            }
            if (caption != null) {
                add(nameLabel(skin, caption)).growX().padBottom(2f);
            }
            return;
        }

        CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
        if (PamAssets.isEnabled() && ref != null) {
            add(new PamActor(ref)).grow().center().row();
        } else {
            add(nameLabel(skin, plant.getPlantName())).grow().row();
        }

        if (caption != null) {
            add(nameLabel(skin, caption)).growX().padBottom(2f);
        }
    }

    private Label nameLabel(Skin skin, String text) {
        Label label = new Label(text, skin, "secondary");
        label.setWrap(true);
        label.setFontScale(UiFonts.scale(0.55f));
        label.setAlignment(Align.center);
        label.setColor(0.92f, 0.94f, 0.98f, 1f);
        return label;
    }
}
