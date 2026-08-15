package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.ProfileMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;

/**
 * ‫منوی پروفایل (فاز دو): اطلاعات کاربر (نام کاربری، نام مستعار، تعداد بازی‌های انجام‌شده، سکه/الماس،‬
 * ‫تعداد مراحل تکمیل شده، بیشترین میوپوینت) + گزینه تغییر اطلاعات + تغییر رمز عبور (با تأیید رمز قبلی).‬
 */
public class ProfileMenuView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final ProfileMenuController controller = new ProfileMenuController();

    private Label statsLabel;

    public ProfileMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        stage.clear();
        rebuild();
    }

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        // ---------------- نوار بالا: دکمه بازگشت + سکه/الماس (طبق سند در همه منوها) ----------------
        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.exit();
                Uimanager.setScreen(new MainMenuView());
            }
        });
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("PROFILE", skin, "big_outline")).padTop(10).padBottom(20).row();

        // ---------------- بخش اطلاعات کاربر (نمایشی) ----------------
        Player player = GeneralApp.getCurrentPlayer();
        statsLabel = new Label(buildStatsText(player), skin, "default");
        statsLabel.setAlignment(Align.left);

        Table statsPanel = new Table();
        statsPanel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        statsPanel.add(statsLabel).pad(20).left();
        root.add(statsPanel).width(500).padBottom(30).row();

        // ---------------- بخش تغییر اطلاعات ----------------
        Table editPanel = new Table();
        editPanel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));

        TextField usernameField = new TextField("", skin);
        usernameField.setMessageText(player != null ? player.getUsername() : "username");
        TextButton usernameBtn = new TextButton("Change Username", skin, "brown");
        usernameBtn.addListener(clickHandler(() -> {
            String result = controller.changeUsername(usernameField.getText());
            afterAction(result, !result.toLowerCase().contains("error"));
        }));

        TextField nicknameField = new TextField("", skin);
        nicknameField.setMessageText(player != null ? player.getNickname() : "nickname");
        TextButton nicknameBtn = new TextButton("Change Nickname", skin, "brown");
        nicknameBtn.addListener(clickHandler(() -> {
            String result = controller.changeNickname(nicknameField.getText());
            afterAction(result, !result.toLowerCase().contains("error"));
        }));

        TextField emailField = new TextField("", skin);
        emailField.setMessageText(player != null ? player.getEmail() : "email");
        TextButton emailBtn = new TextButton("Change Email", skin, "brown");
        emailBtn.addListener(clickHandler(() -> {
            String result = controller.changeEmail(emailField.getText());
            afterAction(result, !result.toLowerCase().contains("error"));
        }));

        editPanel.add(new Label("Edit Info", skin, "big")).colspan(2).padBottom(10).row();
        addFieldRow(editPanel, usernameField, usernameBtn);
        addFieldRow(editPanel, nicknameField, nicknameBtn);
        addFieldRow(editPanel, emailField, emailBtn);

        root.add(editPanel).width(500).padBottom(30).row();

        // ---------------- بخش تغییر رمز عبور ----------------
        Table passwordPanel = new Table();
        passwordPanel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));

        TextField oldPasswordField = new TextField("", skin);
        oldPasswordField.setPasswordMode(true);
        oldPasswordField.setPasswordCharacter('*');
        oldPasswordField.setMessageText("old password");

        TextField newPasswordField = new TextField("", skin);
        newPasswordField.setPasswordMode(true);
        newPasswordField.setPasswordCharacter('*');
        newPasswordField.setMessageText("new password");

        TextField confirmPasswordField = new TextField("", skin);
        confirmPasswordField.setPasswordMode(true);
        confirmPasswordField.setPasswordCharacter('*');
        confirmPasswordField.setMessageText("confirm new password");

        TextButton changePasswordBtn = new TextButton("Change Password", skin, "green");
        changePasswordBtn.addListener(clickHandler(() -> {
            if (!newPasswordField.getText().equals(confirmPasswordField.getText())) {
                Uimanager.showToast(stage, "Error: New password confirmation does not match.", true);
                return;
            }
            String result = controller.changePassword(oldPasswordField.getText(), newPasswordField.getText());
            afterAction(result, result.toLowerCase().contains("updated"));
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        }));

        passwordPanel.add(new Label("Change Password", skin, "big")).colspan(2).padBottom(10).row();
        passwordPanel.add(oldPasswordField).width(280).height(40).pad(6).row();
        passwordPanel.add(newPasswordField).width(280).height(40).pad(6).row();
        passwordPanel.add(confirmPasswordField).width(280).height(40).pad(6).row();
        passwordPanel.add(changePasswordBtn).width(280).height(40).pad(6).row();

        root.add(passwordPanel).width(500).padBottom(30).row();
    }

    private void addFieldRow(Table panel, TextField field, TextButton button) {
        panel.add(field).width(280).height(40).pad(6);
        panel.add(button).width(190).height(40).pad(6).row();
    }

    private ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    private void afterAction(String message, boolean success) {
        Uimanager.showToast(stage, message, !success);
        if (success) {
            statsLabel.setText(buildStatsText(GeneralApp.getCurrentPlayer()));
        }
    }

    private String buildStatsText(Player player) {
        if (player == null) {
            return "No logged in player.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Username: ").append(nullToDash(player.getUsername())).append("\n");
        sb.append("Nickname: ").append(nullToDash(player.getNickname())).append("\n");
        sb.append("Email: ").append(nullToDash(player.getEmail())).append("\n");
        sb.append("Games Played: ").append(player.getGamesPlayed()).append("\n");
        sb.append("Levels Completed: ").append(player.getLevelsPassed()).append("\n");
        sb.append("Highest Mewpoint: ").append(player.getHighestMewpoint());
        return sb.toString();
    }

    private String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
