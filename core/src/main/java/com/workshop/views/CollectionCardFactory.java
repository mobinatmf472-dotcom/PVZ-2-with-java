package com.workshop.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.CardFrameDrawable;
import com.workshop.views.ui.ProgressStrip;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

import java.util.List;

/**
 * ‫سازنده‌ی کارتِ گیاه و کارتِ زامبی در گریدِ منوی کلکسیون.‬
 * ‫از CollectionMenuView جدا شده تا طولِ کلاس‌ها زیرِ سقفِ لینتر بماند؛ رفتار و اندازه‌ها عینا قبلی.‬
 */
final class CollectionCardFactory {

    /** ‫تعداد بذری که برای رفتن از هر سطح به سطح بعد لازم است (معادل نوار ۵۸/۲۰۰ در تصویر).‬ */
    private static final int[] SEEDS_FOR_LEVEL = {50, 200, 500, 0};

    private final Skin skin;
    private final List<Texture> ownedTextures;
    private final CollectionDetailsPopup details;

    CollectionCardFactory(Skin skin, List<Texture> ownedTextures, CollectionDetailsPopup details) {
        this.skin = skin;
        this.ownedTextures = ownedTextures;
        this.details = details;
    }

    /**
     * ‫کارتِ گیاه دقیقا مطابق تصویر مرجع: قاب plant_card، آیکون خانواده، LVL n، انیمیشن گیاه،‬
     * ‫و در پایین نوارِ پیشرفتِ بذر با سکه و متن "تعداد/لازم".‬
     */
    Actor buildPlantCard(final PlantType plant, final boolean owned, final int level) {
        Table card = new Table();
        card.setBackground(CollectionUiKit.orElse(
                owned ? CardFrameDrawable.plant() : CardFrameDrawable.locked(),
                solid(0.15f, 0.23f, 0.36f, 1f)));
        card.pad(4f, 5f, 4f, 5f);

        card.add(plantCardHeader(owned, level)).growX().row();
        card.add(creatureActor(plant, owned)).grow().center().row();

        if (owned) {
            card.add(seedProgress(plant, level)).growX().height(15f);
        } else {
            card.add().height(15f);
        }

        Stack stack = new Stack();
        stack.add(card);
        if (!owned) {
            stack.add(plantLockOverlay());
        }
        stack.addListener(CollectionUiKit.clickHandler(
                () -> details.showPlantDetails(plant, owned, level)));
        return stack;
    }

    /** ‫سرِ کارت: آیکون خانواده گوشه‌ی بالا-چپ و برچسب LVL n بالا-راست.‬ */
    private Table plantCardHeader(boolean owned, int level) {
        Table header = new Table();
        Image family = UiAssets.image(UiAssets.ALMANAC_STATICONS, "almanac_stat_icon_family");
        if (family != null) {
            header.add(family).size(16f).left();
        } else {
            header.add().size(16f).left();
        }

        Label levelLabel = new Label(owned ? "LVL " + level : "", skin, "medium_outline");
        levelLabel.setFontScale(UiFonts.scale(0.45f));
        levelLabel.setColor(1f, 0.87f, 0.38f, 1f);
        header.add(levelLabel).expandX().right();

        if (owned && level >= 4) {
            Image star = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "star-icon");
            if (star != null) header.add(star).size(14f).padLeft(2f);
        }
        return header;
    }

    /** ‫قفلِ فلزی (lock_medium) روی کارت‌های بازنشده.‬ */
    private Table plantLockOverlay() {
        Table overlay = new Table();
        Image lock = UiAssets.image(UiAssets.UNCOMPRESSED, "lock_medium");
        if (lock == null) lock = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "lock_small");
        if (lock != null) {
            overlay.add(lock).size(38f, 51f);
        } else {
            Label locked = new Label("LOCKED", skin, "secondary");
            locked.setFontScale(UiFonts.scale(0.6f));
            locked.setColor(Color.SCARLET);
            overlay.add(locked);
        }
        return overlay;
    }

    /** ‫نوار بذر زیر هر کارت: زمینه + پرشدگی سبز + سکه و عدد روی آن.‬ */
    private Actor seedProgress(PlantType plant, int level) {
        Player player = GeneralApp.getCurrentPlayer();
        int seeds = player == null ? 0 : player.countSeedPackets(plant);
        int needed = SEEDS_FOR_LEVEL[Math.max(0, Math.min(SEEDS_FOR_LEVEL.length - 1, level - 1))];

        boolean maxed = needed <= 0;
        float value = maxed ? 1f : Math.min(1f, seeds / (float) needed);

        ProgressStrip strip = new ProgressStrip(
                CollectionUiKit.orElse(UiAssets.ninePatch(UiAssets.ALMANAC, "plant_fuelbar", 5, 5, 4, 4),
                        solid(0.12f, 0.16f, 0.24f, 1f)),
                CollectionUiKit.orElse(UiAssets.ninePatch(UiAssets.ALMANAC, "fuelbar_fill", 5, 5, 4, 4),
                        solid(1f, 0.82f, 0.24f, 1f)),
                value);
        strip.setPadding(2f, 2f);
        strip.setTouchable(Touchable.disabled);

        Stack stack = new Stack();
        stack.add(strip);
        stack.add(seedProgressFront(maxed, seeds, needed));
        return stack;
    }

    private Table seedProgressFront(boolean maxed, int seeds, int needed) {
        Table front = new Table();
        Image coin = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "coin_icon_small");
        if (coin == null) coin = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "coin");
        if (coin != null) front.add(coin).size(13f).padLeft(2f);

        Label text = new Label(maxed ? "MAX" : seeds + "/" + needed, skin, "secondary");
        text.setFontScale(UiFonts.scale(0.5f));
        text.setColor(1f, 1f, 1f, 1f);
        text.setAlignment(Align.center);
        front.add(text).expandX().center().padRight(4f);
        front.setTouchable(Touchable.disabled);
        return front;
    }

    /** ‫کارتِ زامبی: دیده‌شده‌ها تصویر دارند، بقیه دقیقا مانند تصویر مرجع کاملا خالی‌اند.‬ */
    Actor buildZombieCard(final ZombieType zombie, final boolean seen) {
        Table card = new Table();
        card.setBackground(CollectionUiKit.orElse(
                seen ? CardFrameDrawable.zombie() : CardFrameDrawable.locked(),
                solid(0.36f, 0.42f, 0.51f, 1f)));
        card.pad(4f);

        if (seen) {
            card.add(zombieArt(zombie)).grow().row();
        } else {
            card.add().grow().row();
        }

        card.addListener(CollectionUiKit.clickHandler(() -> details.showZombieDetails(zombie, seen)));
        return card;
    }

    private Actor zombieArt(ZombieType zombie) {
        CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
        if (PamAssets.isEnabled() && ref != null) {
            return new PamActor(ref);
        }
        Label nameLabel = new Label(zombie.getZombieName(), skin, "secondary");
        nameLabel.setWrap(true);
        nameLabel.setFontScale(UiFonts.scale(0.6f));
        nameLabel.setAlignment(Align.center);
        nameLabel.setColor(0.92f, 0.94f, 0.98f, 1f);
        return nameLabel;
    }

    private Actor creatureActor(PlantType plant, boolean owned) {
        CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
        if (owned && PamAssets.isEnabled() && ref != null) {
            return new PamActor(ref);
        }
        Label nameLabel = new Label(plant.getPlantName(), skin, "secondary");
        nameLabel.setWrap(true);
        nameLabel.setFontScale(UiFonts.scale(0.55f));
        nameLabel.setAlignment(Align.center);
        nameLabel.setColor(0.92f, 0.94f, 0.98f, 1f);
        return nameLabel;
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable solid(float r, float g, float b, float a) {
        return CollectionUiKit.solid(ownedTextures, r, g, b, a);
    }
}
