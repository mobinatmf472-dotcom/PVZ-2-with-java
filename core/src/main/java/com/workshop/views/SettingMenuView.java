package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.controllers.menues.SettingsMenuController;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.ui.PauseMenu;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی تنظیمات: پاپ‌آپی روی همان صفحه‌ای که از آن باز شده، با همان زبانِ گرافیکیِ‬
 * ‫منوی توقف: قابِ blank_card، سردرِ windowtopper، ردیف‌هایی روی inset_bkgd و‬
 * ‫تیک‌باکس‌های checkbox_enabled/disabled.‬
 *
 * ‫افزوده‌شده: تنظیمِ موسیقی (بلندیِ موسیقی، بلندیِ افکت‌ها و روشن/خاموشِ موسیقی).‬
 */
public class SettingMenuView {

    /** ‫اطلسِ منوی توقف (قاب و سردر).‬ */
    private static final String PAUSE = "ui_pausemenu";
    /** ‫اطلسِ منوی اصلی (تیک‌باکس، قابِ ردیف، جداکننده، آیکونِ تنظیمات).‬ */
    private static final String MM = UiAssets.MAINMENU;

    public static void open(final Stage stage) {
        final Skin skin = Uimanager.getSkin();
        final SettingsMenuController controller = new SettingsMenuController();

        final Table dim = new Table();
        dim.setFillParent(true);
        dim.setBackground(Uimanager.dim());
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

        // ------------------------------------------------------- قابِ اصلی
        Table panel = new Table();
        Drawable frame = UiAssets.isEnabled() ? UiAssets.ninePatch(PAUSE, "blank_card", 20, 20, 20, 20) : null;
        if (frame == null) frame = skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
        if (frame != null) panel.setBackground(frame);
        panel.pad(26f);
        panel.padTop(58f);

        Label title = new Label("SETTINGS", skin, "big_outline");
        panel.add(title).padBottom(16f).row();

        // ------------------------------------------------- بخشِ صدا و موسیقی
        Table audioGroup = section(skin, "AUDIO");
        audioGroup.add(PauseMenu.volumeRow(skin, "Music", true)).padBottom(8f).row();
        audioGroup.add(PauseMenu.volumeRow(skin, "Sound FX", false)).padBottom(8f).row();
        audioGroup.add(toggleRow(skin, "Music playing", !AudioManager.isMusicMuted(), new BoolSetter() {
            @Override
            public void set(boolean on) {
                // ‫روشن/خاموشِ موسیقی؛ خاموش که شود قطعه مکس و پوز می‌شود.‬
                AudioManager.setMusicMuted(!on);
                if (on) {
                    AudioManager.resumeMusic();
                } else {
                    AudioManager.pauseMusic();
                }
            }
        })).row();
        panel.add(audioGroup).width(520f).padBottom(14f).row();

        Actor divider = dividerStrip();
        if (divider != null) panel.add(divider).width(500f).height(12f).padBottom(14f).row();

        // ------------------------------------------------------ بخشِ گیم‌پلی
        Table gameGroup = section(skin, "GAMEPLAY");

        final Label difficultyLabel = new Label("Difficulty (" + controller.getCurrentDifficulty() + ")", skin, "medium_outline");
        difficultyLabel.setFontScale(UiFonts.scale(0.32f));
        difficultyLabel.setAlignment(Align.right);
        final Slider difficultySlider = new Slider(1, 5, 1, false, skin);
        difficultySlider.setValue(controller.getCurrentDifficulty());
        difficultySlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int value = Math.round(difficultySlider.getValue());
                controller.changeDifficulty(String.valueOf(value));
                difficultyLabel.setText("Difficulty (" + controller.getCurrentDifficulty() + ")");
            }
        });
        Table difficultyRow = new Table();
        difficultyRow.add(difficultyLabel).width(220f).right().padRight(12f);
        difficultyRow.add(difficultySlider).width(230f);
        gameGroup.add(difficultyRow).padBottom(8f).row();

        final Label speedLabel = new Label("Game Speed (" + controller.getGameSpeed() + ")", skin, "medium_outline");
        speedLabel.setFontScale(UiFonts.scale(0.32f));
        speedLabel.setAlignment(Align.right);
        final Slider speedSlider = new Slider(1, 3, 1, false, skin);
        speedSlider.setValue(controller.getGameSpeed());
        speedSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int value = Math.round(speedSlider.getValue());
                controller.changeGameSpeed(value);
                speedLabel.setText("Game Speed (" + controller.getGameSpeed() + ")");
            }
        });
        Table speedRow = new Table();
        speedRow.add(speedLabel).width(220f).right().padRight(12f);
        speedRow.add(speedSlider).width(230f);
        gameGroup.add(speedRow).padBottom(8f).row();

        gameGroup.add(toggleRow(skin, "Lawn grid lines", controller.isShowGrid(), new BoolSetter() {
            @Override
            public void set(boolean on) {
                controller.setShowGrid(on);
            }
        })).padBottom(8f).row();

        gameGroup.add(toggleRow(skin, "Debug mode (cheats)", controller.isDebugMode(), new BoolSetter() {
            @Override
            public void set(boolean on) {
                controller.setDebugMode(on);
            }
        })).row();

        panel.add(gameGroup).width(520f).padBottom(20f).row();

        // ---------------------------------------------------------- دکمه‌ی بستن
        TextButton doneBtn = new TextButton("DONE", skin, "green");
        doneBtn.getLabel().setFontScale(UiFonts.scale(0.9f));
        doneBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                close.run();
            }
        });
        panel.add(doneBtn).width(180f).height(50f);

        // -------------------------------------------- سردرِ چمنی + چرخ‌دنده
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

        Image gear = uiImage(MM, "MM_settings");
        if (gear != null) {
            gear.setScaling(Scaling.fit);
            gear.setTouchable(Touchable.disabled);
            Table gearHolder = new Table();
            gearHolder.add(gear).size(96f, 88f).expand().top().padTop(-84f);
            panelStack.add(gearHolder);
        }

        wrapper.add(panelStack).width(600f).padTop(60f);
    }

    // ------------------------------------------------------------------ اجزا

    /** ‫یک جعبه‌ی عنوان‌دار روی قابِ inset_bkgd.‬ */
    private static Table section(Skin skin, String caption) {
        Table group = new Table();
        Drawable bg = UiAssets.isEnabled() ? UiAssets.ninePatch(MM, "inset_bkgd", 18, 18, 18, 18) : null;
        if (bg != null) group.setBackground(bg);
        group.pad(14f);

        Label label = new Label(caption, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.3f));
        group.add(label).left().padLeft(6f).padBottom(10f).row();
        return group;
    }

    /** ‫جداکننده‌ی سه‌تکه‌ی منوی اصلی.‬ */
    private static Actor dividerStrip() {
        Image left = uiImage(MM, "MM_divider_left");
        Image mid = uiImage(MM, "MM_divider_middle");
        Image right = uiImage(MM, "MM_divider_right");
        if (left == null || mid == null || right == null) return null;
        left.setScaling(Scaling.stretch);
        mid.setScaling(Scaling.stretch);
        right.setScaling(Scaling.stretch);
        Table strip = new Table();
        strip.add(left).width(60f).growY();
        strip.add(mid).grow();
        strip.add(right).width(60f).growY();
        strip.setTouchable(Touchable.disabled);
        return strip;
    }

    /** ‫ردیفِ روشن/خاموش با تیک‌باکسِ خودِ بازی.‬ */
    private static Table toggleRow(Skin skin, String caption, boolean initial, final BoolSetter setter) {
        Table row = new Table();
        Label label = new Label(caption, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.32f));
        label.setAlignment(Align.right);
        row.add(label).width(220f).right().padRight(12f);
        row.add(checkbox(skin, caption, initial, setter)).size(230f, 40f).left();
        return row;
    }

    /**
     * ‫تیک‌باکس: دو تصویرِ checkbox_enabled/checkbox_disabled روی هم و تعویضِ دیده‌شدن.‬
     * ‫اگر استِ تیک‌باکس نبود، همان دکمه‌ی دوحالته‌ی اسکین برگردانده می‌شود.‬
     */
    private static Actor checkbox(Skin skin, String caption, boolean initial, final BoolSetter setter) {
        final Image on = uiImage(MM, "checkbox_enabled");
        final Image off = uiImage(MM, "checkbox_disabled");
        if (on == null || off == null) {
            return Uimanager.toggleButton(caption, initial, new java.util.function.Consumer<Boolean>() {
                @Override
                public void accept(Boolean value) {
                    setter.set(value);
                }
            });
        }

        on.setScaling(Scaling.fit);
        off.setScaling(Scaling.fit);

        final boolean[] state = {initial};
        final Label stateLabel = new Label(state[0] ? "ON" : "OFF", skin, "medium_outline");
        stateLabel.setFontScale(UiFonts.scale(0.3f));

        Stack box = new Stack();
        box.add(off);
        box.add(on);
        on.setVisible(state[0]);
        off.setVisible(!state[0]);

        Table holder = new Table();
        holder.add(box).size(40f, 40f).left().padRight(10f);
        holder.add(stateLabel).left();
        holder.add().expandX();
        holder.setTouchable(Touchable.enabled);
        holder.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                state[0] = !state[0];
                on.setVisible(state[0]);
                off.setVisible(!state[0]);
                stateLabel.setText(state[0] ? "ON" : "OFF");
                setter.set(state[0]);
            }
        });
        return holder;
    }

    // ---------------------------------------------------------------- کمکی‌ها

    /** ‫کارکردِ ساده‌ی بولین (جایگزینِ Consumer برای خوانایی).‬ */
    private interface BoolSetter {
        void set(boolean on);
    }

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
}
