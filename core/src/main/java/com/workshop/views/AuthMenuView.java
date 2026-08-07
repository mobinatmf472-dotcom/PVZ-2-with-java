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
        createBasicSkin();
        this.controller = new AuthMenuController();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table rootTable = new Table();
        rootTable.setFillParent(true);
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

        TextButton nextButton = new TextButton("Next", skin);
        TextButton backButton = new TextButton("Back to Login", skin);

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
                // GeneralApp.getInstance().setScreen(new LoginScreen(skin)); // رفتن به صفحه لاگین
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

        TextButton submitButton = new TextButton("Complete Registration", skin);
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
                    // انتقال به صفحه لاگین به صورت گرافیکی
                    // GeneralApp.getInstance().setScreen(new LoginScreen(skin));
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

    private void createBasicSkin() {
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default", font);

        // ۱. ساخت بافت‌های پایه (رنگ‌ها) برای استفاده در ویجت‌ها
        Pixmap whitePix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        whitePix.setColor(Color.WHITE);
        whitePix.fill();
        TextureRegionDrawable whiteDrawable = new TextureRegionDrawable(new Texture(whitePix));

        Pixmap darkGrayPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        darkGrayPix.setColor(0.2f, 0.2f, 0.2f, 1);
        darkGrayPix.fill();
        TextureRegionDrawable darkGrayDrawable = new TextureRegionDrawable(new Texture(darkGrayPix));

        Pixmap lightGrayPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        lightGrayPix.setColor(Color.LIGHT_GRAY);
        lightGrayPix.fill();
        TextureRegionDrawable lightGrayDrawable = new TextureRegionDrawable(new Texture(lightGrayPix));

        Pixmap bluePix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bluePix.setColor(Color.ROYAL);
        bluePix.fill();
        TextureRegionDrawable blueDrawable = new TextureRegionDrawable(new Texture(bluePix));

        Pixmap btnPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        btnPix.setColor(0.4f, 0.6f, 0.4f, 1);
        btnPix.fill();
        TextureRegionDrawable btnDrawable = new TextureRegionDrawable(new Texture(btnPix));

        // اضافه کردن پس‌زمینه کارت (که در کدهای دیگرتان استفاده شده)
        skin.add("card-bg", darkGrayDrawable);

        // ۲. استایل Label
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        // ۳. استایل TextButton
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = btnDrawable;
        textButtonStyle.down = lightGrayDrawable; // رنگ دکمه هنگام فشرده شدن
        textButtonStyle.font = font;
        skin.add("default", textButtonStyle);

        // ۴. استایل TextField
        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = font;
        textFieldStyle.fontColor = Color.BLACK;
        textFieldStyle.background = whiteDrawable; // پس‌زمینه سفید برای تکست‌فیلد
        textFieldStyle.cursor = darkGrayDrawable;  // نشانگر چشمک‌زن
        textFieldStyle.selection = blueDrawable;   // رنگ پس‌زمینه وقتی متن را انتخاب می‌کنید
        skin.add("default", textFieldStyle);

        // ۵. استایل ScrollPane
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        // (می‌توانید اسکرول‌بارهای گرافیکی هم اینجا اضافه کنید، فعلا خالی گذاشتیم تا نامرئی باشد)
        skin.add("default", scrollStyle);

        // ۶. استایل List (مورد نیاز برای منوی بازشونده SelectBox)
        List.ListStyle listStyle = new List.ListStyle();
        listStyle.font = font;
        listStyle.fontColorSelected = Color.WHITE;
        listStyle.fontColorUnselected = Color.BLACK;
        listStyle.selection = blueDrawable; // رنگ روی آیتم انتخاب شده در لیست
        listStyle.background = whiteDrawable; // پس‌زمینه لیست بازشونده
        skin.add("default", listStyle);

        // ۷. استایل SelectBox
        SelectBox.SelectBoxStyle selectBoxStyle = new SelectBox.SelectBoxStyle();
        selectBoxStyle.font = font;
        selectBoxStyle.fontColor = Color.BLACK;
        selectBoxStyle.background = lightGrayDrawable; // پس‌زمینه حالت بسته منو
        selectBoxStyle.scrollStyle = scrollStyle; // پاس دادن استایل اسکرول
        selectBoxStyle.listStyle = listStyle;     // پاس دادن استایل لیست
        skin.add("default", selectBoxStyle);
    }
}
