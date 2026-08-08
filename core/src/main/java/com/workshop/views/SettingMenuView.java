package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.workshop.controllers.menues.SettingsMenuController;

/**
 * ‫منوی تنظیمات (فاز دو): طبق تصویر مرجع، دیگر یک صفحه‌ی مستقل نیست بلکه یک «لایه» (Dialog) روی‬
 * ‫همان صفحه‌ای‌ست که از آن باز شده (مثلا روی Main Menu) - دقیقا مثل پنجره‌ی Graphics Settings‬
 * ‫در تصویر مرجع که پشتش صفحه‌ی اصلی هنوز دیده می‌شود.‬
 */
public class SettingMenuView {

    public static void open(Stage stage) {
        Skin skin = Uimanager.getSkin();
        SettingsMenuController controller = new SettingsMenuController();

        // ---------------- پس‌زمینه‌ی تیره (تا صفحه‌ی پشتی کمی محو/تیره دیده شود) ----------------
        Table dim = new Table();
        dim.setFillParent(true);
//        dim.setBackground(skin.getDrawable("dim-bg"));
        stage.addActor(dim);

        // ---------------- پنل مرکزی تنظیمات ----------------
        Table dialogPanel = new Table();
//        dialogPanel.setBackground(skin.getDrawable("panel-bg"));
        dialogPanel.pad(16);

        Runnable[] closeHolder = new Runnable[1];

        Table header = new Table();
        TextButton backBtn = new TextButton("<", skin);
        Label title = new Label("Settings", skin, "title");
        header.add(backBtn).size(40, 40).left();
        header.add(title).expandX().center();
        header.add(new Actor()).width(40); // برای بالانس کردن عنوان در وسط
        dialogPanel.add(header).fillX().padBottom(20).row();

        Table difficultyRow = new Table();
        Label difficultyLabel = new Label("Difficulty (" + controller.getCurrentDifficulty() + ")", skin);
        Slider difficultySlider = new Slider(1, 5, 1, false, skin);
        difficultySlider.setValue(controller.getCurrentDifficulty());
        difficultySlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int value = Math.round(difficultySlider.getValue());
                controller.changeDifficulty(String.valueOf(value));
                difficultyLabel.setText("Difficulty (" + controller.getCurrentDifficulty() + ")");
            }
        });
        difficultyRow.add(difficultyLabel).left().expandX().padLeft(10);
        difficultyRow.add(difficultySlider).width(220).right().padRight(10);
        dialogPanel.add(difficultyRow).fillX().padBottom(14).row();

        Table speedRow = new Table();
        Label speedLabel = new Label("Game Speed (" + controller.getGameSpeed() + ")", skin);
        Slider speedSlider = new Slider(1, 3, 1, false, skin);
        speedSlider.setValue(controller.getGameSpeed());
        speedSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int value = Math.round(speedSlider.getValue());
                controller.changeGameSpeed(value);
                speedLabel.setText("Game Speed (" + controller.getGameSpeed() + ")");
            }
        });
        speedRow.add(speedLabel).left().expandX().padLeft(10);
        speedRow.add(speedSlider).width(220).right().padRight(10);
        dialogPanel.add(speedRow).fillX().padBottom(14).row();

        Table gridRow = new Table();
        Label gridLabel = new Label("Show lawn grid lines", skin);
        CheckBox showGridCheckBox = new CheckBox("", skin);
        showGridCheckBox.setChecked(controller.isShowGrid());
        showGridCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.setShowGrid(showGridCheckBox.isChecked());
            }
        });
        gridRow.add(gridLabel).left().expandX().padLeft(10);
        gridRow.add(showGridCheckBox).right().padRight(10);
        dialogPanel.add(gridRow).fillX().padBottom(14).row();

        Table debugRow = new Table();
        Label debugLabel = new Label("Debug mode (cheats)", skin);
        CheckBox debugCheckBox = new CheckBox("", skin);
        debugCheckBox.setChecked(controller.isDebugMode());
        debugCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.setDebugMode(debugCheckBox.isChecked());
            }
        });
        debugRow.add(debugLabel).left().expandX().padLeft(10);
        debugRow.add(debugCheckBox).right().padRight(10);
        dialogPanel.add(debugRow).fillX().padBottom(4).row();

        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.add(dialogPanel).width(520);
        stage.addActor(wrapper);

        closeHolder[0] = () -> {
            controller.exit();
            dim.remove();
            wrapper.remove();
        };

        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                closeHolder[0].run();
            }
        });
        dim.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                closeHolder[0].run();
            }
        });
    }
}
