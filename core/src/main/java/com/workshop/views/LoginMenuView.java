package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.enums.messages.LoginMenuMessages;

public class LoginMenuView implements Screen {

    private Stage stage;
    private Skin skin;
    private LoginMenuController controller;

    public LoginMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        this.controller = new LoginMenuController();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        // جدول اصلی برای چیدمان فرم لاگین
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        stage.addActor(mainTable);

        // --- عنوان ---
        Label titleLabel = new Label("Login", skin, "big_outline");

        // --- فیلدهای ورودی ---
        TextField usernameField = new TextField("", skin);
        usernameField.setMessageText("Username");

        TextField passwordField = new TextField("", skin);
        passwordField.setMessageText("Password");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        // --- دکمه تیک‌دار (Stay Logged In) --- موقتاً به‌جای CheckBox (تا اسم استایل واقعی مشخص شود)
        boolean[] stayLoggedIn = {false};
        TextButton stayLoggedInBox = Uimanager.toggleButton("Stay Logged In", false, checked -> stayLoggedIn[0] = checked);

        // --- دکمه‌ها ---
        TextButton loginBtn = new TextButton("Login", skin, "green");
        TextButton registerBtn = new TextButton("Go to Register", skin, "brown");
        TextButton forgotPassBtn = new TextButton("Forgot Password?", skin, "brown");

        // --- چیدمان فرم اصلی ---
        mainTable.add(titleLabel).padBottom(30).colspan(2).row();
        mainTable.add(new Label("Username:", skin, "default")).right().padRight(10);
        mainTable.add(usernameField).width(200).padBottom(15).row();
        mainTable.add(new Label("Password:", skin, "default")).right().padRight(10);
        mainTable.add(passwordField).width(200).padBottom(15).row();
        mainTable.add(stayLoggedInBox).colspan(2).padBottom(20).row();
        mainTable.add(loginBtn).width(150).height(45).colspan(2).padBottom(10).row();
        mainTable.add(forgotPassBtn).width(180).height(38).colspan(2).padBottom(10).row();
        mainTable.add(registerBtn).width(180).height(38).colspan(2).row();

        // --- رویداد دکمه ورود ---
        loginBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean stay = stayLoggedIn[0];
                String result = controller.handleLogin(usernameField.getText(), passwordField.getText(), stay);

                boolean success = result.contains("SUCCESS") || result.equals(LoginMenuMessages.SUCCESS.getFormatted());
                showResultOverlay("Login Result", result);

                if (success) {
                    Uimanager.setScreen(new MainMenuView());
                }
            }
        });

        // --- رویداد دکمه ثبت‌نام ---
        registerBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.enterRegisterMenu();
                Uimanager.setScreen(new AuthMenuView());
            }
        });

        // --- رویداد دکمه فراموشی رمز ---
        forgotPassBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showForgotPasswordStep1();
            }
        });
    }

    // پاپ‌آپ ساده برای نمایش پیام‌های سیستم (این اسکین کلاس Dialog ندارد)
    private void showResultOverlay(String title, String message) {
        Uimanager.showOverlay(stage, title, 420, (content, close) -> {
            Label label = new Label(message, skin, "default");
            label.setWrap(true);
            content.add(label).width(360).pad(10);
        });
    }

    // مرحله ۱ فراموشی رمز: دریافت نام‌کاربری/ایمیل و سوال امنیتی
    private void showForgotPasswordStep1() {
        Uimanager.showOverlay(stage, "Reset Password", 420, (content, close) -> {
            TextField usernameResetField = new TextField("", skin);
            usernameResetField.setMessageText("Enter Username");

            TextField emailResetField = new TextField("", skin);
            emailResetField.setMessageText("Enter Email (Optional)");

            TextButton step1Btn = new TextButton("Get Security Question", skin, "green");

            content.add(new Label("Username:", skin, "default")).pad(5);
            content.add(usernameResetField).pad(5).row();
            content.add(new Label("Email:", skin, "default")).pad(5);
            content.add(emailResetField).pad(5).row();
            content.add(step1Btn).colspan(2).pad(10);

            step1Btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String result = controller.handleForgotPasswordStep1(
                            usernameResetField.getText(), emailResetField.getText());

                    if (controller.isWaitingForPasswordReset()) {
                        close.run();
                        showForgotPasswordStep2(result);
                    } else {
                        close.run();
                        showResultOverlay("Error", result);
                    }
                }
            });
        });
    }

    // مرحله ۲ فراموشی رمز: پاسخ سوال امنیتی + رمز جدید
    private void showForgotPasswordStep2(String securityQuestion) {
        Uimanager.showOverlay(stage, "Reset Password", 420, (content, close) -> {
            Label questionLabel = new Label(securityQuestion, skin, "default");
            questionLabel.setWrap(true);
            content.add(questionLabel).colspan(2).width(360).padBottom(10).row();

            TextField answerField = new TextField("", skin);
            answerField.setMessageText("Security Answer");

            TextField newPassField = new TextField("", skin);
            newPassField.setMessageText("New Password");
            newPassField.setPasswordMode(true);
            newPassField.setPasswordCharacter('*');

            TextField confirmPassField = new TextField("", skin);
            confirmPassField.setMessageText("Confirm Password");
            confirmPassField.setPasswordMode(true);
            confirmPassField.setPasswordCharacter('*');

            TextButton step2Btn = new TextButton("Change Password", skin, "green");
            TextButton cancelBtn = new TextButton("Cancel", skin, "brown");

            content.add(answerField).colspan(2).width(300).pad(5).row();
            content.add(newPassField).colspan(2).width(300).pad(5).row();
            content.add(confirmPassField).colspan(2).width(300).pad(5).row();
            content.add(step2Btn).colspan(2).pad(10).row();
            content.add(cancelBtn).colspan(2);

            cancelBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    controller.cancelResetPassword();
                    close.run();
                }
            });

            step2Btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String resetResult = controller.handleForgotPasswordStep2(
                            answerField.getText(), newPassField.getText(), confirmPassField.getText());

                    boolean changed = resetResult.contains("PASSWORD_CHANGED") || resetResult.contains("successfully");
                    close.run();
                    showResultOverlay(changed ? "Success" : "Error", resetResult);
                }
            });
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }

}
