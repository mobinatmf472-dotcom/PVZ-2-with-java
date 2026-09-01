package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.AuthMenuController;
import com.workshop.models.enums.SecurityQuestion;
import com.workshop.models.enums.messages.AuthMenuMessages;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

public class AuthMenuView implements Screen {

    private Stage stage;
    private final Skin skin;
    private final AuthMenuController controller;

    private int step = 1;
    private Label stepLabel;
    private Table stepDots;
    private Table card;

    public AuthMenuView() {
        this.skin = Uimanager.getSkin();
        this.controller = new AuthMenuController();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        Uimanager.setCurrentStage(stage);
        step = 1;
        rebuild();
    }

    private void rebuild() {
        stage.clear();
        Image bg = UiAssets.image(UiAssets.MAINMENU, "mainmenu_background");
        if (bg == null) bg = UiAssets.image("mainmenu_background");
        if (bg != null) {
            bg.setScaling(Scaling.fill);
            bg.setFillParent(true);
            bg.setTouchable(Touchable.disabled);
            stage.addActor(bg);
        }

        Table root = new Table();
        root.setFillParent(true);
        if (bg == null) root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.center();
        stage.addActor(root);

        card = new Table();
        card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        card.pad(28, 40, 28, 40);

        Label title = new Label("CREATE ACCOUNT", skin, "medium_outline");
        card.add(title).colspan(2).padBottom(12).row();

        stepLabel = new Label("Step " + step + " of 2", skin, "secondary");
        card.add(stepLabel).colspan(2).padBottom(16).row();

        if (step == 1) buildStep1(card);
        else buildStep2(card);

        root.add(card).width(420);
    }

    private void buildStep1(Table card) {
        float fw = 320f, fh = 44f;

        TextField usernameField = makeField("Username", false);
        TextField passwordField = makeField("Password", true);
        TextField confirmField  = makeField("Confirm Password", true);
        TextField nicknameField = makeField("Nickname", false);
        TextField emailField    = makeField("Email (optional)", false);

        SelectBox<String> genderBox = new SelectBox<>(skin);
        genderBox.setItems("Male", "Female", "Other");

        addFieldRow(card, "Username",         usernameField, fw, fh);
        addFieldRow(card, "Password",         passwordField, fw, fh);
        addFieldRow(card, "Confirm Password", confirmField,  fw, fh);
        addFieldRow(card, "Nickname",         nicknameField, fw, fh);
        addFieldRow(card, "Email",            emailField,    fw, fh);

        card.add(new Label("Gender", skin, "secondary")).colspan(2).left().padTop(8).padBottom(4).row();
        card.add(genderBox).colspan(2).width(fw).padBottom(20).row();

        addStep1Buttons(card, usernameField, passwordField, confirmField, nicknameField, emailField, genderBox);
    }

    private void addStep1Buttons(Table card, TextField usernameField, TextField passwordField,
                                 TextField confirmField, TextField nicknameField,
                                 TextField emailField, SelectBox<String> genderBox) {
        Table btns = new Table();
        TextButton backBtn = new TextButton("Back to Login", skin, "brown");
        backBtn.getLabel().setFontScale(UiFonts.buttonScale(0.85f));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                controller.enterLoginMenu();
                Uimanager.setScreen(new LoginMenuView());
            }
        });

        TextButton nextBtn = new TextButton("Next  >", skin, "green");
        nextBtn.getLabel().setFontScale(UiFonts.buttonScale(1f));
        nextBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                String result = controller.handleRegistration(
                    usernameField.getText(), passwordField.getText(),
                    confirmField.getText(), nicknameField.getText(),
                    emailField.getText(), genderBox.getSelected());
                if (result.equals(AuthMenuMessages.SHOW_SECURITY_QUESTIONS.getFormatted())) {
                    step = 2;
                    rebuild();
                } else {
                    Uimanager.showToast(stage, result, true);
                }
            }
        });

        btns.add(backBtn).width(150).height(44).padRight(12);
        btns.add(nextBtn).width(155).height(44);
        card.add(btns).colspan(2).padTop(4).row();
    }

    private void buildStep2(Table card) {
        float fw = 320f, fh = 44f;

        Label hint = new Label("Choose a security question and answer.\n"
            + "You'll need this to recover your password.", skin, "secondary");
        hint.setWrap(true);
        hint.setAlignment(Align.center);
        card.add(hint).colspan(2).width(fw).padBottom(16).row();

        SelectBox<SecurityQuestion> qBox = new SelectBox<>(skin);
        qBox.setItems(SecurityQuestion.values());
        card.add(new Label("Question", skin, "secondary")).colspan(2).left().padBottom(4).row();
        card.add(qBox).colspan(2).width(fw).padBottom(14).row();

        TextField answerField  = makeField("Your answer", false);
        TextField confirmAnswer = makeField("Confirm answer", false);
        addFieldRow(card, "Answer",         answerField,  fw, fh);
        addFieldRow(card, "Confirm Answer", confirmAnswer, fw, fh);

        Table btns = new Table();
        TextButton backBtn = new TextButton("< Back", skin, "brown");
        backBtn.getLabel().setFontScale(UiFonts.buttonScale(0.85f));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { step = 1; rebuild(); }
        });

        TextButton submitBtn = new TextButton("Register!", skin, "green");
        submitBtn.getLabel().setFontScale(UiFonts.buttonScale(1f));
        submitBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                String result = controller.handleSecurityQuestion(
                    qBox.getSelected().getNumber(),
                    answerField.getText(),
                    confirmAnswer.getText());
                boolean ok = result.equals(AuthMenuMessages.SUCCESS.getFormatted())
                    || result.equals("SUCCESS");
                if (ok) {
                    Uimanager.showToast(stage, "Registration successful! Welcome!", false);
                    controller.enterLoginMenu();
                    Uimanager.setScreen(new LoginMenuView());
                } else {
                    Uimanager.showToast(stage, result, true);
                }
            }
        });

        btns.add(backBtn).width(140).height(44).padRight(12);
        btns.add(submitBtn).width(165).height(44);
        card.add(btns).colspan(2).padTop(12).row();
    }

    private TextField makeField(String hint, boolean password) {
        TextField f = new TextField("", skin);
        f.setMessageText(hint);
        if (password) { f.setPasswordMode(true); f.setPasswordCharacter('*'); }
        return f;
    }

    private void addFieldRow(Table t, String label, TextField field, float fw, float fh) {
        t.add(new Label(label, skin, "secondary")).colspan(2).left().padBottom(4).padTop(8).row();
        t.add(field).colspan(2).width(fw).height(fh).padBottom(2).row();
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
    @Override public void dispose() { if (stage != null) stage.dispose(); }
}
