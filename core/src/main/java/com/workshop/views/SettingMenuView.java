package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.workshop.controllers.menues.SettingsMenuController;

/**
 * ‫منوی تنظیمات (فاز دو): یک لایه (پاپ‌آپ) روی همان صفحه‌ای‌ست که از آن باز شده - مثل تصویر مرجع‬
 * ‫Graphics Settings که پشتش صفحه‌ی اصلی هنوز دیده می‌شود.‬
 */
public class SettingMenuView {

    public static void open(Stage stage) {
        Skin skin = Uimanager.getSkin();
        SettingsMenuController controller = new SettingsMenuController();

        Uimanager.showOverlay(stage, "Settings", 520, (content, close) -> {
            Table difficultyRow = new Table();
            Label difficultyLabel = new Label("Difficulty (" + controller.getCurrentDifficulty() + ")", skin, "default");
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
            content.add(difficultyRow).fillX().padBottom(16).row();

            Table speedRow = new Table();
            Label speedLabel = new Label("Game Speed (" + controller.getGameSpeed() + ")", skin, "default");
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
            content.add(speedRow).fillX().padBottom(16).row();

            Table gridRow = new Table();
            Label gridLabel = new Label("Show lawn grid lines", skin, "default");
            TextButton showGridBtn = Uimanager.toggleButton("Grid", controller.isShowGrid(), controller::setShowGrid);
            gridRow.add(gridLabel).left().expandX().padLeft(10);
            gridRow.add(showGridBtn).width(120).height(36).right().padRight(10);
            content.add(gridRow).fillX().padBottom(16).row();

            Table debugRow = new Table();
            Label debugLabel = new Label("Debug mode (cheats)", skin, "default");
            TextButton debugBtn = Uimanager.toggleButton("Debug", controller.isDebugMode(), controller::setDebugMode);
            debugRow.add(debugLabel).left().expandX().padLeft(10);
            debugRow.add(debugBtn).width(120).height(36).right().padRight(10);
            content.add(debugRow).fillX().row();
        });
    }
}
