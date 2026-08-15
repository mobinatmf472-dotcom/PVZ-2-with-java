package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.AuthMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.enums.SecurityQuestion;
import com.workshop.models.enums.messages.AuthMenuMessages;

public class AuthMenuView implements Screen {

    private Stage stage;
    private Skin skin;
    private AuthMenuController controller;

    // جداول برای مدیریت دو مرحله ثبت نام
    private Table infoTable;
    private Table securityTable;
    private Label messageLabel;

    public AuthMenuView() {
        this.skin = Uimanager.getSkin();
        this.controller = new AuthMenuController();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        stage.addActor(rootTable);

        // لیبل برای نمایش خطاها و پیام‌ها
        messageLabel = new Label("", skin);
        messageLabel.setAlignment(Align.center);
        rootTable.add(messageLabel).colspan(2).padBottom(20).row();

        // ساخت دو بخش فرم
        createInfoTable();
        createSecurityTable();

        rootTable.add(infoTable).row();
        rootTable.add(securityTable).row();

        // در ابتدا فرم سوال امنیتی مخفی است
        securityTable.setVisible(false);
    }

    private void createInfoTable() {
        infoTable = new Table();

        TextField usernameField = new TextField("", skin);
        TextField passwordField = new TextField("", skin);
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        TextField confirmField = new TextField("", skin);
        confirmField.setPasswordMode(true);
        confirmField.setPasswordCharacter('*');

        TextField nicknameField = new TextField("", skin);
        TextField emailField = new TextField("", skin);

        // برای جنسیت می‌توانیم از SelectBox استفاده کنیم
        SelectBox<String> genderBox = new SelectBox<>(skin);
        genderBox.setItems("Male", "Female");

        infoTable.add(new Label("Username:", skin)).right().pad(5);
        infoTable.add(usernameField).width(200).pad(5).row();

        infoTable.add(new Label("Password:", skin)).right().pad(5);
        infoTable.add(passwordField).width(200).pad(5).row();

        infoTable.add(new Label("Confirm Pass:", skin)).right().pad(5);
        infoTable.add(confirmField).width(200).pad(5).row();

        infoTable.add(new Label("Nickname:", skin)).right().pad(5);
        infoTable.add(nicknameField).width(200).pad(5).row();

        infoTable.add(new Label("Email:", skin)).right().pad(5);
        infoTable.add(emailField).width(200).pad(5).row();

        infoTable.add(new Label("Gender:", skin)).right().pad(5);
        infoTable.add(genderBox).width(200).pad(5).row();

        TextButton nextButton = new TextButton("Next", skin, "green");
        TextButton backButton = new TextButton("Back to Login", skin, "brown");

        infoTable.add(backButton).padTop(20);
        infoTable.add(nextButton).padTop(20).row();

        // هندل کردن دکمه مرحله بعد
        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String result = controller.handleRegistration(
                    usernameField.getText(),
                    passwordField.getText(),
                    confirmField.getText(),
                    nicknameField.getText(),
                    emailField.getText(),
                    genderBox.getSelected()
                );

                // بررسی موفقیت مرحله اول
                if (result.equals(AuthMenuMessages.SHOW_SECURITY_QUESTIONS.getFormatted())) {
                    messageLabel.setText("Please answer a security question.");
                    messageLabel.setColor(Color.GREEN);
                    infoTable.setVisible(false);
                    securityTable.setVisible(true);
                } else {
                    messageLabel.setText(result);
                    messageLabel.setColor(Color.RED);
                }
            }
        });

        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                controller.enterLoginMenu();
                Uimanager.setScreen(new LoginMenuView());
            }
        });
    }

    private void createSecurityTable() {
        securityTable = new Table();

        SelectBox<SecurityQuestion> questionBox = new SelectBox<>(skin);
        questionBox.setItems(SecurityQuestion.values());

        TextField answerField = new TextField("", skin);
        TextField confirmAnswerField = new TextField("", skin);

        securityTable.add(new Label("Question:", skin)).right().pad(5);
        securityTable.add(questionBox).width(300).pad(5).row();

        securityTable.add(new Label("Answer:", skin)).right().pad(5);
        securityTable.add(answerField).width(300).pad(5).row();

        securityTable.add(new Label("Confirm Answer:", skin)).right().pad(5);
        securityTable.add(confirmAnswerField).width(300).pad(5).row();

        TextButton submitButton = new TextButton("Complete Registration", skin, "green");
        securityTable.add(submitButton).colspan(2).padTop(20).row();

        submitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                SecurityQuestion selectedQuestion = questionBox.getSelected();

                String result = controller.handleSecurityQuestion(
                    selectedQuestion.getNumber(),
                    answerField.getText(),
                    confirmAnswerField.getText()
                );

                if (result.equals(AuthMenuMessages.SUCCESS.getFormatted()) || result.equals("SUCCESS")) {
                    messageLabel.setText("Registration Successful!");
                    messageLabel.setColor(Color.GREEN);
                    controller.enterLoginMenu();
                    Uimanager.setScreen(new LoginMenuView());
                } else {
                    messageLabel.setText(result);
                    messageLabel.setColor(Color.RED);
                }
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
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
