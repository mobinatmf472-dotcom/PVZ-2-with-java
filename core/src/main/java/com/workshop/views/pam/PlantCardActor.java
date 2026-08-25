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

/**
 * ‫سند فاز دو: «چون گیاهان کلکسیون و لیست گیاهان انتخاب‌شده حین بازی شباهت زیادی دارند، انتطار می‌رود‬
 * ‫از یک Actor قابل‌استفاده‌ی مجدد استفاده شود.» این کلاس دقیقا همون Actor مشترکه.‬
 * <p>
 * ‫حالا قابِ کارت هم از اسپرایتِ واقعیِ بازی گرفته می‌شود (plant_card / chooser_plant_card در پوشه‌ی‬
 * ‫Exports)، نه drawable های حدسیِ اسکین. اگر UiAssets لود نشده باشد، کارت بدون قاب ولی سالم رسم می‌شود.‬
 */
public class PlantCardActor extends Table {

    /**
     * @param skin        اسکین مشترک اپ.
     * @param plant       نوع گیاه.
     * @param unlocked    آیا این گیاه در دسترس/باز شده است.
     * @param topBadge    برچسب کوچیک گوشه‌ی بالا (مثلا "Lv 3" یا هزینه‌ی خورشید). می‌تونه null باشه.
     * @param caption     زیرنویس پایین کارت (مثلا اسم گیاه). می‌تونه null باشه.
     * @param highlighted آیا این کارت باید مشخص بشه (مثلا «انتخاب‌شده» تو منوی انتخاب گیاه).
     */
    public PlantCardActor(Skin skin, PlantType plant, boolean unlocked, String topBadge, String caption, boolean highlighted) {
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
            add(new PamActor(ref.path, ref.clip)).grow().center().row();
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
