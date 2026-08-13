package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.views.GameView;
import com.workshop.views.inputHandlers.GameInputHandler;

/**
 * اسکرین اصلی بازی — مسئول ساختن و بهم‌وصل‌کردن مدل، کنترلر، ویو و هندلر ورودی.
 * تقسیم وظایف (مثل ساختار پروژه‌ی قبلی):
 *   GameScreen:       مدیریت چرخه‌ی حیات اسکرین + جلو بردن منطق بازی فریم‌به‌فریم
 *   GameView:         فقط رسم و رندر (دوربین، پس‌زمینه، موجودیت‌ها، UI اسکین‌دار روی Stage)
 *   GameInputHandler: نگه‌داشتن حالت تعامل + تبدیل کلیک روی خانه‌های زمین به دستورات کنترلر
 *   GameController:   اجرای عملیات‌های بازی (کاشت، برداشت، غذای گیاه و...)
 */
public class GameScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    public GameScreen(Main main) {
        mainGame = main;
    }

    @Override
    public void show() {
        // داده‌ی بازی جاری قبلاً هنگام شروع مرحله ساخته شده است
        gameData = CurrentGameData.getCurrentGameData();
        gameView = new GameView();
        gameController = new GameController();

        // سیم‌کشی ورودی: هندلر هم به کنترلر (برای اجرای دستورات) وصل است
        // هم به ویو (برای تبدیل مختصات و نمایش پیام)، و ویو هم حالت تعامل
        // را از هندلر می‌خواند تا نشانگر موس و هایلایت را رسم کند
        inputHandler = new GameInputHandler(gameController, gameView);
        gameView.setInputHandler(inputHandler);

        // ساخت موتور بازی — نکته‌ی مهم: اسپاون زامبی‌ها، ساخت خورشید، برخوردها و
        // بررسی برد/باخت فقط در GameEngine.update اتفاق می‌افتد؛ بدون این بخش
        // هیچ‌وقت زامبی‌ای وارد زمین نمی‌شود
        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gameController.setGameEngine(gameEngine);
        }

        // اول Stage ویو می‌آید تا کلیک روی ویجت‌های اسکین‌دار (پاکت‌ها، بیل، غذای گیاه)
        // توسط ClickListener های خودشان مصرف شود؛ کلیک‌های باقی‌مانده (روی زمین یا
        // کلیک راست برای لغو حالت) به GameInputHandler می‌رسد
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        if (gameEngine != null) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.isEmpty()) {
                gameView.showMessage(frameMessages.trim());
            }
        }
        // نکته: پیش‌بردن elapsedTime و پاک‌سازی موجودیت‌های مرده فقط داخل
        // GameEngine.update انجام می‌شود (advanceElapsedTime)؛ این‌جا دوباره
        // انجامش می‌داد و زمان بازی را با سرعت دو برابر جلو می‌برد.
        gameView.render(gameData, clampedDelta);
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) {
            gameView.resize(width, height);
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) {
            gameView.dispose();
        }
    }
}
