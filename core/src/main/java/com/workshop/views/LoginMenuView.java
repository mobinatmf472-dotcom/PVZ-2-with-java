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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.LoginMenuController;
// import com.workshop.models.GeneralApp;
// import com.workshop.models.enums.MenuMode;

public class LoginMenuView implements Screen {

    private Stage stage;
    private Skin skin;
    private LoginMenuController controller;

    public LoginMenuView() {
        createBasicSkin();
        this.stage = new Stage(new ScreenViewport());
        this.controller = new LoginMenuController();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        // جدول اصلی برای چیدمان فرم لاگین
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        // --- عنوان ---
        Label titleLabel = new Label("Login Menu", skin);
        titleLabel.setFontScale(1.5f);

        // --- فیلدهای ورودی ---
        TextField usernameField = new TextField("", skin);
        usernameField.setMessageText("Username");

        TextField passwordField = new TextField("", skin);
        passwordField.setMessageText("Password");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        // --- دکمه تیک‌دار (Stay Logged In) ---
        // برای سادگی از یک TextButton به عنوان دکمه تغییر وضعیت (Toggle) استفاده می‌کنیم
        TextButton stayLoggedInBtn = new TextButton("Stay Logged In: OFF", skin);
        stayLoggedInBtn.getColor().a = 0.7f;
        stayLoggedInBtn.addListener(new ChangeListener() {
            boolean isChecked = false;
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                isChecked = !isChecked;
                stayLoggedInBtn.setText("Stay Logged In: " + (isChecked ? "ON" : "OFF"));
                stayLoggedInBtn.setColor(isChecked ? Color.GREEN : Color.WHITE);
            }
        });

        // --- دکمه‌ها ---
        TextButton loginBtn = new TextButton("Login", skin);
        TextButton registerBtn = new TextButton("Go to Register", skin);
        TextButton forgotPassBtn = new TextButton("Forgot Password?", skin);

        // --- چیدمان فرم اصلی ---
        mainTable.add(titleLabel).padBottom(30).colspan(2).row();
        mainTable.add(new Label("Username:", skin)).right().padRight(10);
        mainTable.add(usernameField).width(200).padBottom(15).row();
        mainTable.add(new Label("Password:", skin)).right().padRight(10);
        mainTable.add(passwordField).width(200).padBottom(15).row();
        mainTable.add(stayLoggedInBtn).colspan(2).padBottom(20).row();
        mainTable.add(loginBtn).width(150).height(40).colspan(2).padBottom(10).row();
        mainTable.add(forgotPassBtn).width(150).colspan(2).padBottom(10).row();
        mainTable.add(registerBtn).width(150).colspan(2).row();

        // --- رویداد دکمه ورود ---
        loginBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean stay = stayLoggedInBtn.getText().toString().contains("ON");
                String result = controller.handleLogin(usernameField.getText(), passwordField.getText(), stay);

                showResultDialog("Login Result", result);

                if (result.contains("SUCCESS")) {
                    // تغییر صفحه به منوی اصلی پس از موفقیت
                    // GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
                }
            }
        });

        // --- رویداد دکمه ثبت‌نام ---
        registerBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String result = controller.enterRegisterMenu();
                // GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
                System.out.println(result); // لاگ کنسول
            }
        });

        // --- رویداد دکمه فراموشی رمز ---
        forgotPassBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showForgotPasswordDialog();
            }
        });
    }

    // پنجره پاپ‌آپ برای نمایش پیام‌های سیستم
    private void showResultDialog(String title, String message) {
        Dialog dialog = new Dialog(title, skin);
        dialog.text(message);
        dialog.button("OK");
        dialog.show(stage);
    }

    // پنجره پاپ‌آپ برای فرآیند فراموشی رمز عبور (دو مرحله‌ای)
    private void showForgotPasswordDialog() {
        Dialog forgotDialog = new Dialog("Reset Password", skin) {
            @Override
            protected void result(Object object) {
                if (object.equals("Cancel")) {
                    controller.cancelResetPassword();
                }
            }
        };

        Table content = forgotDialog.getContentTable();

        TextField usernameResetField = new TextField("", skin);
        usernameResetField.setMessageText("Enter Username");

        TextField emailResetField = new TextField("", skin);
        emailResetField.setMessageText("Enter Email (Optional)");

        TextButton step1Btn = new TextButton("Get Security Question", skin);

        content.add(new Label("Username:", skin)).pad(5);
        content.add(usernameResetField).pad(5).row();
        content.add(new Label("Email:", skin)).pad(5);
        content.add(emailResetField).pad(5).row();
        content.add(step1Btn).colspan(2).pad(10);

        forgotDialog.button("Cancel", "Cancel"); // دکمه خروج
        forgotDialog.show(stage);

        // رویداد مرحله اول (دریافت سوال امنیتی)
        step1Btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String result = controller.handleForgotPasswordStep1(usernameResetField.getText(), emailResetField.getText());

                if (controller.isWaitingForPasswordReset()) {
                    // مرحله ۱ موفق بود، تغییر محتوای دیالوگ به مرحله ۲
                    content.clearChildren();

                    content.add(new Label(result, skin)).colspan(2).padBottom(10).row(); // نمایش سوال امنیتی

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

                    TextButton step2Btn = new TextButton("Change Password", skin);

                    content.add(answerField).colspan(2).pad(5).row();
                    content.add(newPassField).colspan(2).pad(5).row();
                    content.add(confirmPassField).colspan(2).pad(5).row();
                    content.add(step2Btn).colspan(2).pad(10);

                    forgotDialog.pack(); // تنظیم مجدد سایز دیالوگ

                    // رویداد مرحله دوم (تغییر رمز)
                    step2Btn.addListener(new ChangeListener() {
                        @Override
                        public void changed(ChangeEvent event, Actor actor) {
                            String resetResult = controller.handleForgotPasswordStep2(
                                answerField.getText(),
                                newPassField.getText(),
                                confirmPassField.getText()
                            );

                            showResultDialog("Result", resetResult);

                            if (resetResult.contains("PASSWORD_CHANGED") || resetResult.contains("successfully")) { // چک کردن موفقیت تغییر رمز
                                forgotDialog.hide();
                            }
                        }
                    });

                } else {
                    // خطا در یافتن کاربر یا ایمیل
                    showResultDialog("Error", result);
                }
            }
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
