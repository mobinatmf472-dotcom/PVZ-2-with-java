package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.enums.messages.LoginMenuMessages;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

public class LoginMenuView implements Screen {

    private Stage stage;
    private final Skin skin;
    private final LoginMenuController controller;

    public LoginMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        this.controller = new LoginMenuController();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Uimanager.setCurrentStage(stage);
        rebuild();
    }

    private void rebuild() {
        stage.clear();
        buildBackground();

        Table root = new Table();
        root.setFillParent(true);
        root.center();
        stage.addActor(root);

        Table card = new Table();
        card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        card.pad(32, 40, 32, 40);

        buildLogo(card);

        Label loginTitle = new Label("LOGIN", skin, "medium_outline");
        card.add(loginTitle).colspan(2).padBottom(20).row();

        buildFieldsAndButtons(card, 260f, 44f);

        root.add(card).width(380);
    }

    private void buildBackground() {
        Image bg = UiAssets.image(UiAssets.MAINMENU, "mainmenu_background");
        if (bg == null) bg = UiAssets.image("mainmenu_background");
        if (bg != null) {
            bg.setScaling(Scaling.fill);
            bg.setFillParent(true);
            bg.setTouchable(Touchable.disabled);
            stage.addActor(bg);
        }
    }

    private void buildLogo(Table card) {
        Image logo = UiAssets.image(UiAssets.MAINMENU, "mainmenulogo");
        if (logo == null) logo = UiAssets.image("mainmenulogo");
        if (logo != null) {
            logo.setScaling(Scaling.fit);
            card.add(logo).size(280, 80).colspan(2).padBottom(16).row();
        } else {
            Label title = new Label("Plants vs Zombies 2", skin, "big_outline");
            card.add(title).colspan(2).padBottom(16).row();
        }
    }

    private void buildFieldsAndButtons(Table card, float fieldW, float fieldH) {
        TextField usernameField = buildUsernameField(card, fieldW, fieldH);
        TextField passwordField = buildPasswordField(card, fieldW, fieldH);

        boolean[] stayLoggedIn = {false};
        Actor stayBtn = Uimanager.toggleButton("Stay Logged In", false, checked -> stayLoggedIn[0] = checked);
        card.add(stayBtn).colspan(2).padBottom(20).row();

        buildActionButtons(card, fieldW, usernameField, passwordField, stayLoggedIn);
    }

    private TextField buildUsernameField(Table card, float fieldW, float fieldH) {
        Label usernameLabel = new Label("Username", skin, "secondary");
        usernameLabel.setAlignment(Align.left);
        card.add(usernameLabel).colspan(2).left().padBottom(4).row();

        TextField usernameField = new TextField("", skin);
        usernameField.setMessageText("Enter your username");
        card.add(usernameField).colspan(2).width(fieldW).height(fieldH).padBottom(14).row();
        return usernameField;
    }

    private TextField buildPasswordField(Table card, float fieldW, float fieldH) {
        Label passwordLabel = new Label("Password", skin, "secondary");
        passwordLabel.setAlignment(Align.left);
        card.add(passwordLabel).colspan(2).left().padBottom(4).row();

        TextField passwordField = new TextField("", skin);
        passwordField.setMessageText("Enter your password");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');
        card.add(passwordField).colspan(2).width(fieldW).height(fieldH).padBottom(10).row();
        return passwordField;
    }

    private void buildActionButtons(Table card, float fieldW, TextField usernameField,
                                    TextField passwordField, boolean[] stayLoggedIn) {
        TextButton loginBtn = new TextButton("  Login  ", skin, "green");
        loginBtn.getLabel().setFontScale(UiFonts.buttonScale(1f));
        loginBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String result = controller.handleLogin(
                    usernameField.getText(), passwordField.getText(), stayLoggedIn[0]);
                boolean success = result.contains("SUCCESS")
                    || result.equals(LoginMenuMessages.SUCCESS.getFormatted());
                if (success) {
                    Uimanager.setScreen(new MainMenuView());
                } else {
                    Uimanager.showToast(stage, result, true);
                }
            }
        });
        card.add(loginBtn).colspan(2).width(fieldW).height(48).padBottom(10).row();

        TextButton forgotBtn = new TextButton("Forgot Password?", skin, "brown");
        forgotBtn.getLabel().setFontScale(UiFonts.buttonScale(0.85f));
        forgotBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { showForgotStep1(); }
        });
        card.add(forgotBtn).colspan(2).width(fieldW).height(40).padBottom(6).row();

        TextButton registerBtn = new TextButton("Create Account", skin, "purple");
        registerBtn.getLabel().setFontScale(UiFonts.buttonScale(0.85f));
        registerBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                controller.enterRegisterMenu();
                Uimanager.setScreen(new AuthMenuView());
            }
        });
        card.add(registerBtn).colspan(2).width(fieldW).height(40).row();
    }

    private void showForgotStep1() {
        Uimanager.showOverlay(stage, "Reset Password", 420, (content, close) -> {
            TextField userField = new TextField("", skin);
            userField.setMessageText("Username");
            TextField emailField = new TextField("", skin);
            emailField.setMessageText("Email (optional)");
            TextButton go = new TextButton("Next", skin, "green");

            content.add(new Label("Username:", skin, "secondary")).left().padBottom(4).row();
            content.add(userField).width(340).height(44).padBottom(12).row();
            content.add(new Label("Email:", skin, "secondary")).left().padBottom(4).row();
            content.add(emailField).width(340).height(44).padBottom(16).row();
            content.add(go).width(200).height(44).row();

            go.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    String result = controller.handleForgotPasswordStep1(
                        userField.getText(), emailField.getText());
                    if (controller.isWaitingForPasswordReset()) {
                        close.run();
                        showForgotStep2(result);
                    } else {
                        close.run();
                        Uimanager.showToast(stage, result, true);
                    }
                }
            });
        });
    }

    private void showForgotStep2(String question) {
        Uimanager.showOverlay(stage, "Security Question", 440, (content, close) -> {
            Label qLabel = new Label(question, skin, "default");
            qLabel.setWrap(true);
            content.add(qLabel).width(380).padBottom(12).row();

            TextField answerField = new TextField("", skin);
            answerField.setMessageText("Your answer");
            TextField newPass = new TextField("", skin);
            newPass.setMessageText("New Password");
            newPass.setPasswordMode(true); newPass.setPasswordCharacter('*');
            TextField confirmPass = new TextField("", skin);
            confirmPass.setMessageText("Confirm Password");
            confirmPass.setPasswordMode(true); confirmPass.setPasswordCharacter('*');
            TextButton submitBtn = new TextButton("Change Password", skin, "green");
            TextButton cancelBtn = new TextButton("Cancel", skin, "brown");

            content.add(answerField).width(380).height(44).padBottom(8).row();
            content.add(newPass).width(380).height(44).padBottom(8).row();
            content.add(confirmPass).width(380).height(44).padBottom(16).row();
            Table btns = new Table();
            btns.add(cancelBtn).width(150).height(44).padRight(10);
            btns.add(submitBtn).width(200).height(44);
            content.add(btns).row();

            cancelBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    controller.cancelResetPassword(); close.run();
                }
            });
            submitBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    String result = controller.handleForgotPasswordStep2(
                        answerField.getText(), newPass.getText(), confirmPass.getText());
                    boolean ok = result.contains("PASSWORD_CHANGED")
                        || result.contains("successfully");
                    close.run();
                    Uimanager.showToast(stage, result, !ok);
                }
            });
        });
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(delta, 1f / 30f));
        stage.draw();
    }
    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}
