package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.NpcDialogueController;
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.GameChapterMenuView;
import java.util.ArrayList;
import java.util.List;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.npc.NpcDialogueView;

/**
 * اسکرین اصلی بازی — مسئول ساختن و بهم‌وصل‌کردن مدل، کنترلر، ویو و هندلر ورودی.
 * تقسیم وظایف (مثل ساختار پروژه‌ی قبلی):
 *   GameScreen:       مدیریت چرخه‌ی حیات اسکرین + جلو بردن منطق بازی فریم‌به‌فریم
 *   GameView:         فقط رسم و رندر (دوربین، پس‌زمینه، موجودیت‌ها، UI اسکین‌دار روی Stage)
 *   GameInputHandler: نگه‌داشتن حالت تعامل + تبدیل کلیک روی خانه‌های زمین به دستورات کنترلر
 *   GameController:   اجرای عملیات‌های بازی (کاشت، برداشت، غذای گیاه و...)
 *
 * اضافه‌شده (روی همین فایل، بدون دست‌زدن به GameView/GameHud/HandleMapServices تیمی تا کمترین
 * برخورد موقع سینک بعدی پیش بیاد): منوی شروع مرحله (اهداف)، منوی توقف (Pause) و منوی برد/باخت.
 */
public class GameScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private boolean paused = true;   // تا وقتی کاربر «Continue» رو نزنه، شبیه‌سازی شروع نمی‌شه
    private boolean levelEnded = false;

    // دیالوگ NPCها (پنی و کریزی دیو) — کلاس‌های جدا در views.npc + کنترلر جدا در controllers
    // تا نه GameView شلوغ شود و نه این اسکرین؛ GameScreen فقط آن‌ها را می‌سازد و وصل می‌کند
    private NpcDialogueView npcDialogueView;
    private NpcDialogueController npcDialogueController;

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

        // دیالوگ NPCها: ویو از PamPlayer خودِ GameView استفاده می‌کند؛ کنترلر قبل از همه‌ی
        // هندلرها در multiplexer ثبت می‌شود تا حین گفتگو کل ورودی بازی را ببلعد (کاشت ممنوع)
        npcDialogueView = new NpcDialogueView(gameView.getPamPlayer());
        npcDialogueController = new NpcDialogueController(npcDialogueView);
        // Enterِ روی آخرین دیالوگ -> گفتگو بسته می‌شود و بازی شروع می‌شود
        // طبقِ درخواستِ کاربر: بعدِ تمام‌شدنِ دیالوگِ NPC، قبل از شروعِ واقعیِ بازی، توالیِ
        // «Ready / Set / Plant!» درستِ وسطِ صفحه نشان داده می‌شود
        npcDialogueController.setOnFinished(() -> {
            paused = false;
            gameView.showReadySetPlant();
        });

        // اول Stage ویو می‌آید تا کلیک روی ویجت‌های اسکین‌دار (پاکت‌ها، بیل، غذای گیاه)
        // توسط ClickListener های خودشان مصرف شود؛ کلیک‌های باقی‌مانده (روی زمین یا
        // کلیک راست برای لغو حالت) به GameInputHandler می‌رسد
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(npcDialogueController); // اول از همه: حین گفتگو همه‌ی ورودی را می‌بلعد
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);

        // دکمه‌ی توقف دیگر اینجا ساخته نمی‌شود (اصل تک‌مسئولیتی) — داخل GameHud ساخته
        // می‌شود و فقط رویداد کلیکش اینجا به showPauseOverlay وصل می‌شود
        gameView.setPauseClickListener(this::showPauseOverlay);
        showLevelStartOverlay();
    }

    // ---------------- منوی شروع مرحله (اهداف) ----------------
    private void showLevelStartOverlay() {
        paused = true;
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;

        String title = (chapter != null)
                ? chapter.getChapterName() + " - Level " + (currGame != null ? currGame.getChapterLevel() : chapter.getCurrentLevel())
                : "Score Game";

        Uimanager.showOverlay(gameView.getStage(), "Level Objectives", 460, (content, close) -> {
            Label titleLabel = new Label(title, skin(), "medium");
            titleLabel.setAlignment(Align.center);
            content.add(titleLabel).padBottom(14).row();

            // متن هدف دقیق هر مرحله تو مدل بازی ذخیره نشده؛ یه هدف عمومی و تعداد موج‌های واقعی همین مرحله رو نشون می‌دیم
            String objective = (currGame != null && !currGame.getWaves().isEmpty())
                    ? "Defeat all zombies across " + currGame.getWaves().size() + " waves before they reach your house!"
                    : "Defeat all the zombies before they reach your house!";
            Label objectiveLabel = new Label(objective, skin(), "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton("CONTINUE", skin(), "green");
            continueBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    // اول دیالوگ NPCها (اگر این مرحله دیالوگ دارد: ۴ چپتر + بازی امتیازی)؛
                    // paused همچنان true می‌ماند تا زمان بازی نگذرد و هیچ wave/خورشیدی نیاید.
                    // Enterِ روی دیالوگ چهارم onFinished را صدا می‌زند و بازی شروع می‌شود.
                    if (!npcDialogueController.startIfNeeded(gameData)) {
                        paused = false; // مرحله دیالوگ ندارد (مینی‌گیم) -> مستقیم شروع
                        // این مرحله دیالوگ ندارد، پس Ready/Set/Plant همین‌جا (بلافاصله) نشان داده می‌شود
                        gameView.showReadySetPlant();
                    }
                }
            });
            content.add(continueBtn).width(220).height(50);
        });
    }

    // ---------------- منوی توقف (Pause) ----------------
    private void showPauseOverlay() {
        if (levelEnded) return;
        paused = true;
        Uimanager.showOverlay(gameView.getStage(), "GAME PAUSED", 420, (content, close) -> {
            TextButton resumeBtn = new TextButton("RESUME", skin(), "green");
            resumeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    paused = false;
                }
            });
            TextButton restartBtn = new TextButton("RESTART", skin(), "brown");
            restartBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    restartLevel();
                }
            });
            TextButton saveExitBtn = new TextButton("SAVE AND EXIT", skin(), "purple");
            saveExitBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    saveAndExit();
                }
            });

            content.add(resumeBtn).width(260).height(48).padBottom(10).row();
            content.add(restartBtn).width(260).height(48).padBottom(10).row();
            content.add(saveExitBtn).width(260).height(48);
        });
    }

    private void restartLevel() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;
        if (chapter == null || currGame == null) {
            Uimanager.setScreen(new GameChapterMenuView());
            return;
        }

        // فیکس باگ: بازسازیِ مرحله (Chapter.buildLevel) هربار یک CurrentGameData کاملاً تازه
        // می‌سازد، پس گیاهانِ انتخابی قبلی (chosenPlants) از دست می‌رفت و پاکت‌های سمتِ چپ خالی
        // می‌شدند. اینجا لیستِ گیاهانِ انتخابی را قبل از بازسازی نگه می‌داریم و بعد از بازسازی
        // دوباره روی داده‌ی تازه‌ساخته‌شده ست می‌کنیم تا بازیکن با همان گیاهان از اول شروع کند.
        List<PlantType> previouslyChosenPlants = gameData != null ? gameData.getChosenPlants() : null;
        // فیکسِ باگ: مثلِ chosenPlants، مقدارِ «خورشیدِ اولیه‌ی همین مرحله» (initialSunAmount) هم
        // باید قبل از بازسازی نگه داشته شود؛ وگرنه CurrentGameData تازه‌ای که Chapter.buildLevel
        // می‌سازد با خورشیدِ ۰ شروع می‌شود، نه با همان مقدارِ اولیه‌ای که بازیکن این مرحله را با آن
        // شروع کرده بود (مقدارِ لحظه‌ی pause عمداً استفاده نمی‌شود، چون ممکن است خرج/زیاد شده باشد)
        int initialSunAmount = gameData != null ? gameData.getInitialSunAmount() : 50;

        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + currGame.getChapterLevel();
        String result = new GameChaptersMenuController().enterChapter(command);
        System.out.println(result);

        CurrentGameData newGameData = CurrentGameData.getCurrentGameData();
        if (newGameData != null) {
            if (previouslyChosenPlants != null) {
                newGameData.setChosenPlants(new ArrayList<>(previouslyChosenPlants));
            }
            newGameData.setSunAmount(initialSunAmount);
            newGameData.setInitialSunAmount(initialSunAmount);
        }

        Uimanager.setScreen(new GameScreen(mainGame));
    }

    /**
     * دکمه‌ی «SAVE AND EXIT» در منوی پاز.
     * 🌟 باگ‌فیکس سیو: فقط پیشرفتِ بازیکن سیو می‌شود؛ وضعیتِ خودِ مرحله سیو نمی‌شود
     * و دفعه‌ی بعد مرحله از اول شروع می‌شود.
     */
    private void saveAndExit() {
        String result = gameController.saveGame();
        System.out.println(result);
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Uimanager.setScreen(chapter != null
                ? new com.workshop.views.ChapterLevelMapView(chapter)
                : new GameChapterMenuView());
    }

    // ---------------- منوی برد/باخت ----------------
    private void showEndOfLevelOverlay(boolean won) {
        levelEnded = true;
        paused = true;

        String title = won ? "LEVEL COMPLETE!" : "GAME OVER";
        String bodyText = won
                ? "You defended your lawn and cleared this level!"
                : "The zombies made it to your house...";

        Uimanager.showOverlay(gameView.getStage(), title, 440, (content, close) -> {
            Label bodyLabel = new Label(bodyText, skin(), "default");
            bodyLabel.setWrap(true);
            bodyLabel.setAlignment(Align.center);
            content.add(bodyLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton(won ? "CONTINUE" : "BACK TO MAP", skin(), "green");
            continueBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
                    Uimanager.setScreen(chapter != null
                            ? new com.workshop.views.ChapterLevelMapView(chapter)
                            : new GameChapterMenuView());
                }
            });
            content.add(continueBtn).width(240).height(50).row();

            if (!won) {
                TextButton retryBtn = new TextButton("RETRY", skin(), "brown");
                retryBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        close.run();
                        restartLevel();
                    }
                });
                content.add(retryBtn).width(240).height(46).padTop(10);
            }
        });
    }

    private Skin skin() {
        return Uimanager.getSkin();
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);
        // شبیه‌سازی (زامبی/موج/برخورد/...) فقط وقتی واقعاً فعال هستیم جلو می‌رود؛ همین
        // شرط برای رندر هم استفاده می‌شود (پایین‌تر) تا وقتی متوقف است، delta صفر به رندر برسد
        boolean simulationRunning = gameEngine != null && !paused && !levelEnded && !npcDialogueController.isDialogueActive();

        if (simulationRunning) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.isEmpty()) {
                // پیام‌های عمومی وضعیت بازی (موج شروع شد، موج آخر، برد/باخت) همان‌طور که قبلاً بود اینجا
                // (پایین صفحه) می‌مانند؛ اعلان‌های وسط-بالا فقط مخصوص بازی امتیازی/میوپوینت هستند (پایین‌تر)
                //
                // طبق درخواستِ کاربر: پیام‌های «موج/زامبی داره میاد» (تنها مواردی که در مسیرِ عادی
                // بازی به اینجا می‌رسند، جز اعلام‌های پایانِ بازی) با رنگِ قرمز نشان داده می‌شوند
                String lower = frameMessages.toLowerCase();
                boolean isEndOfLevelMessage = lower.contains("you won") || lower.contains("you lose");
                if (isEndOfLevelMessage) {
                    gameView.showMessage(frameMessages.trim());
                } else {
                    gameView.showMessage(frameMessages.trim(), Color.RED);
                }
                if (lower.contains("you won")) {
                    showEndOfLevelOverlay(true);
                } else if (lower.contains("you lose")) {
                    showEndOfLevelOverlay(false);
                }
            }

            // طبق داک فاز ۲ (بخش «امتیازی»): وقتی کاربر به خاطر شرایط خاص (کشتن سریع/همزمان/کامبو...) یا
            // در انتهای بازی امتیازی میوپوینت می‌گیرد، باید با یک اعلان باخبر شود؛ این‌ها از پیام‌های عمومی بالا جدا هستند
            // و همیشه وسط-بالای صفحه می‌روند (توسط GameHud.showAnnouncement)
            String scoreAnnouncement = gameEngine.consumeScoreAnnouncement();
            if (scoreAnnouncement != null && !scoreAnnouncement.isEmpty()) {
                gameView.showAnnouncement(scoreAnnouncement.trim());
            }

            // طبقِ درخواستِ کاربر: پیامِ «Collect plantfood!» باید سفید باشد (نه قرمز مثلِ پیامِ
            // عمومیِ بالا)، پس از کانالِ جداگانه‌ی CurrentGameData.consumeCollectPlantFoodMessage
            // خوانده می‌شود، نه از frameMessages
            if (com.workshop.models.gameModels.CurrentGameData.consumeCollectPlantFoodMessage()) {
                gameView.showMessage("Collect plantfood!", Color.WHITE);
            }
        }
        // نکته (طبق کامنت خودتون): پیش‌بردن elapsedTime و پاک‌سازی موجودیت‌های مرده فقط داخل
        // GameEngine.update انجام می‌شود؛ اینجا د��باره انجامش ندید وگرنه بازی دو برابر سرعت می‌گیره.

        // طبقِ درخواستِ کاربر: وقتی بازی متوقف است (پاز/دیالوگ NPC/شروع یا پایانِ مرحله)، به GameView
        // (گیاه‌ها، زامبی‌ها، پرتابه‌ها، پس‌زمینه/برد) delta صفر داده می‌شود تا همه‌چیز دقیقاً روی همان
        // فریمِ لحظه‌ی توقف قفل بماند، نه اینکه فقط کندتر شود یا در پس‌زمینه هنوز تکان بخورد
        gameView.render(gameData, simulationRunning ? clampedDelta : 0f);
        // دیالوگ NPCها (انیمیشنِ خودِ پنی/کریزی‌دیو) مستقل از این قفل است و همیشه با delta واقعی پخش
        // می‌شود، وگرنه دقیقاً همان لحظه‌ای که باید حرف بزنند ثابت می‌ماندند؛ وقتی دیالوگ فعال نیست هم هزینه‌ای ندارد
        npcDialogueView.render(clampedDelta);
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) {
            gameView.resize(width, height);
        }
        if (npcDialogueView != null) {
            npcDialogueView.resize(width, height);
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
        if (npcDialogueView != null) {
            npcDialogueView.dispose();
        }
    }
}
