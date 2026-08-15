package com.workshop.views.pam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameModels.enums.PlantType;

/**
 * ‫سند فاز دو: «چون گیاهان کلکسیون و لیست گیاهان انتخاب‌شده حین بازی شباهت زیادی دارند، انتظار می‌رود‬
 * ‫از یک Actor قابل‌استفاده‌ی مجدد استفاده شود.» این کلاس دقیقاً همون Actor مشترکه - هم تو منوی‬
 * ‫کلکسیون و هم تو منوی انتخاب گیاه استفاده می‌شه تا کد تکراری نداشته باشیم.‬
 */
public class PlantCardActor extends Table {

    /**
     * @param skin        اسکین مشترک اپ.
     * @param plant       نوع گیاه.
     * @param unlocked    آیا این گیاه در دسترس/باز شده است.
     * @param topBadge    برچسب کوچیک گوشه‌ی بالا-چپ (مثلا "Lv 3" تو کلکسیون، یا هزینه‌ی خورشید تو انتخاب گیاه). می‌تونه null باشه.
     * @param caption     زیرنویس پایین کارت (مثلا اسم گیاه). می‌تونه null باشه.
     * @param highlighted آیا این کارت باید با رنگ متفاوت مشخص بشه (مثلا «انتخاب‌شده» تو منوی انتخاب گیاه).
     */
    public PlantCardActor(Skin skin, PlantType plant, boolean unlocked, String topBadge, String caption, boolean highlighted) {
//        setBackground(skin.getDrawable(unlocked ? "image_ui_almanac_plant_card_10" : "image_ui_dialog_asset_inner_bkgd_10"));
        if (highlighted) {
            setColor(new Color(0.6f, 1f, 0.6f, 1f));
        }

        if (!unlocked) {
            Label lock = new Label("LOCKED", skin, "secondary");
            lock.setColor(Color.SCARLET);
            add(lock).expand().center().row();
            if (caption != null) {
                Label name = new Label(caption, skin, "default");
                name.setWrap(true);
                name.setFontScale(0.7f);
                name.setAlignment(Align.center);
                add(name).width(100).padBottom(6);
            }
            return;
        }

        if (topBadge != null) {
            Label badge = new Label(topBadge, skin, "secondary");
            add(badge).top().left().pad(4).row();
        }

        CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
        if (PamAssets.isEnabled() && ref != null) {
            add(new PamActor(ref.path, ref.clip)).size(70, 70).expand().row();
        } else {
            Label nameLabel = new Label(plant.getPlantName(), skin, "default");
            nameLabel.setWrap(true);
            nameLabel.setFontScale(0.7f);
            nameLabel.setAlignment(Align.center);
            add(nameLabel).expand().width(100).row();
        }

        if (caption != null) {
            Label captionLabel = new Label(caption, skin, "secondary");
            captionLabel.setFontScale(0.7f);
            captionLabel.setAlignment(Align.center);
            add(captionLabel).padBottom(4);
        }
    }
}
