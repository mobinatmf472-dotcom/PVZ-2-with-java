package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.views.Uimanager;
import com.workshop.views.audio.AudioManager;

/**
 * ‫منوی توقفِ مشترکِ بازیِ اصلی و مینی‌گیم‌ها، ساخته‌شده با است‌هایِ‬
 * ‫ATLASIMAGE_ATLAS_UI_PAUSEMENU_768_00: قابِ blank_card، سردرِ چمنیِ windowtopper با‬
 * ‫sunflower_topper، کارتِ هدف (objective_card_left/mid/right) و لغزنده‌هایِ صدا با slider_bolt.‬
 *
 * ‫منطقِ دکمه‌ها درونِ همان اسکرین‌ها می‌ماند؛ این کلاس فقط ظاهر را می‌سازد.‬
 */
public final class PauseMenu {

    /** ‫اطلسِ منوی توقف.‬ */
    private static final String PAUSE = "ui_pausemenu";

    private static Texture pixel;

    private PauseMenu() {
    }

    /**
     * ‫نمایشِ منوی توقف.‬
     *
     * @param stage     ‫استیجِ بازی.‬
     * @param objective ‫متنِ هدفِ مرحله (می‌تواند null باشد).‬
     * @param onResume  ‫ادامه‌ی بازی.‬
     * @param onRestart ‫شروعِ دوباره؛ اگر null باشد دکمه‌اش نمایش داده نمی‌شود.‬
     * @param exitLabel ‫متنِ دکمه‌ی خروج (مانند SAVE AND EXIT).‬
     * @param onExit    ‫خروج؛ اگر null باشد دکمه‌اش نمایش داده نمی‌شود.‬
     */
    public static void show(final Stage stage, String objective, final Runnable onResume,
                            final Runnable onRestart, String exitLabel, final Runnable onExit) {
        final Skin skin = Uimanager.getSkin();

        // ‫لایه‌ی تاریکِ پشت؛ کلیک رویِ آن منو را نمی‌بندد تا بازی قفل نشود.‬
        final Table dim = new Table();
        dim.setFillParent(true);
        dim.setBackground(solid(new Color(0f, 0f, 0f, 0.6f)));
        dim.setTouchable(Touchable.enabled);
        stage.addActor(dim);

        final Table wrapper = new Table();
        wrapper.setFillParent(true);
        stage.addActor(wrapper);

        final Runnable close = new Runnable() {
            @Override
            public void run() {
                dim.remove();
                wrapper.remove();
            }
        };

        // ---------------------------------------------------------- قابِ اصلی
        Table panel = new Table();
        Drawable frame = UiAssets.isEnabled() ? UiAssets.ninePatch(PAUSE, "blank_card", 20, 20, 20, 20) : null;
        if (frame == null) frame = skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
        if (frame != null) panel.setBackground(frame);
        panel.pad(26f);
        panel.padTop(58f);

        Label title = new Label("GAME PAUSED", skin, "big_outline");
        panel.add(title).padBottom(14f).row();

        if (objective != null && !objective.isEmpty()) {
            panel.add(objectiveCard(skin, objective)).width(520f).height(112f).padBottom(16f).row();
        }

        // ---------------------------------------------------------- لغزنده‌های صدا
        panel.add(volumeRow(skin, "Music", true)).padBottom(8f).row();
        panel.add(volumeRow(skin, "Sound FX", false)).padBottom(20f).row();

        // ---------------------------------------------------------- دکمه‌ها
        Table buttons = new Table();
        if (onExit != null) {
            buttons.add(button(skin, exitLabel == null ? "SAVE AND EXIT" : exitLabel, "purple", close, onExit))
                    .width(190f).height(50f).padRight(10f);
        }
        if (onRestart != null) {
            buttons.add(button(skin, "RESTART", "brown", close, onRestart))
                    .width(160f).height(50f).padRight(10f);
        }
        buttons.add(button(skin, "RESUME", "green", close, onResume)).width(160f).height(50f);
        panel.add(buttons);

        // ------------------------------------------- سردرِ چمنی + آفتابگردان
        Stack panelStack = new Stack();
        panelStack.add(panel);

        Image topper = uiImage(PAUSE, "windowtopper");
        if (topper != null) {
            topper.setScaling(Scaling.stretch);
            topper.setTouchable(Touchable.disabled);
            Table topperHolder = new Table();
            topperHolder.add(topper).width(560f).height(104f).expand().top().padTop(-46f);
            panelStack.add(topperHolder);
        }

        Image flower = uiImage(PAUSE, "sunflower_topper");
        if (flower == null) flower = uiImage(PAUSE, "sunflower");
        if (flower != null) {
            flower.setScaling(Scaling.fit);
            flower.setTouchable(Touchable.disabled);
            Table flowerHolder = new Table();
            flowerHolder.add(flower).size(124f, 103f).expand().top().padTop(-92f);
            panelStack.add(flowerHolder);
        }

        wrapper.add(panelStack).width(600f).padTop(60f);
    }

    /** ‫نمایشِ منوی توقف با سه دکمه‌ی استانداردِ بازیِ اصلی.‬ */
    public static void show(Stage stage, String objective, Runnable onResume,
                           Runnable onRestart, Runnable onSaveExit) {
        show(stage, objective, onResume, onRestart, "SAVE AND EXIT", onSaveExit);
    }

    // --------------------------------------------------------------- اجزا

    /** ‫کارتِ هدفِ مرحله از سه تکه‌ی objective_card.‬ */
    private static Actor objectiveCard(Skin skin, String text) {
        Stack stack = new Stack();

        Image left = uiImage(PAUSE, "objective_card_left");
        Image mid = uiImage(PAUSE, "objective_card_mid");
        Image right = uiImage(PAUSE, "objective_card_right");
        if (left != null && mid != null && right != null) {
            Table strip = new Table();
            left.setScaling(Scaling.stretch);
            mid.setScaling(Scaling.stretch);
            right.setScaling(Scaling.stretch);
            strip.add(left).width(120f).growY();
            strip.add(mid).grow();
            strip.add(right).width(22f).growY();
            stack.add(strip);
        } else {
            Table plain = new Table();
            Drawable bg = skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
            if (bg != null) plain.setBackground(bg);
            stack.add(plain);
        }

        Table content = new Table();
        Image bullet = uiImage(PAUSE, "star-goal-border");
        if (bullet != null) {
            bullet.setScaling(Scaling.fit);
            content.add(bullet).size(24f, 24f).padLeft(24f).padRight(10f);
        }
        Label label = new Label(text, skin, "medium_outline");
        label.setWrap(true);
        label.setFontScale(UiFonts.scale(0.34f));
        label.setAlignment(Align.left);
        content.add(label).width(340f).expandX().left().padRight(24f);
        stack.add(content);
        return stack;
    }

    /** ‫یک ردیفِ تنزیمِ صدا (موسیقی یا افکت).‬ */
    public static Table volumeRow(Skin skin, String caption, boolean music) {
        Table row = new Table();
        Label label = new Label(caption, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.32f));
        label.setAlignment(Align.right);
        row.add(label).width(150f).right().padRight(12f);
        row.add(new VolumeBar(music)).size(230f, 34f);
        return row;
    }

    private static TextButton button(Skin skin, String text, String style,
                                     final Runnable close, final Runnable action) {
        TextButton button = new TextButton(text, skin, style);
        button.getLabel().setFontScale(UiFonts.scale(0.9f));
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                close.run();
                if (action != null) action.run();
            }
        });
        return button;
    }

    /**
     * ‫لغزنده‌ی صدا: نوارِ سبز با دستگیره‌ی slider_bolt. اسکین استایلِ Slider ندارد،‬
     * ‫پس خودمان با یک Group و یک InputListener می‌سازیمش.‬
     */
    public static class VolumeBar extends Group {
        private final boolean music;
        private final Image track;
        private final Image fill;
        private final Image knob;

        public VolumeBar(boolean music) {
            this.music = music;

            track = new Image(solid(new Color(0.12f, 0.09f, 0.06f, 1f)));
            addActor(track);

            fill = new Image(solid(new Color(0.32f, 0.78f, 0.16f, 1f)));
            addActor(fill);

            Image bolt = uiImage(PAUSE, "slider_bolt");
            if (bolt == null) bolt = new Image(solid(new Color(0.85f, 0.85f, 0.85f, 1f)));
            bolt.setScaling(Scaling.fit);
            knob = bolt;
            addActor(knob);

            addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    apply(x);
                    return true;
                }

                @Override
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    apply(x);
                }
            });
        }

        private float value() {
            float v = music ? AudioManager.getMusicVolume() : AudioManager.getSfxVolume();
            if (v < 0f) return 0f;
            if (v > 1f) return 1f;
            return v;
        }

        private void apply(float x) {
            float width = getWidth();
            if (width <= 0f) return;
            float ratio = x / width;
            if (ratio < 0f) ratio = 0f;
            if (ratio > 1f) ratio = 1f;
            if (music) {
                AudioManager.setMusicVolume(ratio);
            } else {
                AudioManager.setSfxVolume(ratio);
            }
            layoutParts();
        }

        private void layoutParts() {
            float width = getWidth();
            float height = getHeight();
            float barHeight = 18f;
            float barY = (height - barHeight) / 2f;
            track.setBounds(0f, barY, width, barHeight);
            fill.setBounds(0f, barY, width * value(), barHeight);
            float knobSize = 30f;
            float knobX = width * value() - knobSize / 2f;
            if (knobX < 0f) knobX = 0f;
            if (knobX > width - knobSize) knobX = width - knobSize;
            knob.setBounds(knobX, (height - knobSize) / 2f, knobSize, knobSize);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            layoutParts();
        }
    }

    // ------------------------------------------------------------ کمکی‌ها

    private static Image uiImage(String atlasHint, String name) {
        if (!UiAssets.isEnabled()) return null;
        try {
            return UiAssets.image(atlasHint, name);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Drawable skinDrawable(Skin skin, String name) {
        try {
            return skin.getDrawable(name);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Drawable solid(Color color) {
        TextureRegionDrawable drawable = new TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(pixel()));
        return drawable.tint(color);
    }

    private static Texture pixel() {
        if (pixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            pixel = new Texture(pixmap);
            pixmap.dispose();
        }
        return pixel;
    }

    /** ‫آزادکردنِ تکسچرِ یک‌پیکسلی در پایانِ بازی.‬ */
    public static void disposeShared() {
        if (pixel != null) {
            pixel.dispose();
            pixel = null;
        }
    }
}
