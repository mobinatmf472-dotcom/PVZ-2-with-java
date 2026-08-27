package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.effects.Butter;
import com.workshop.models.gameModels.effects.Chilled;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.effects.Poisoned;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.workshop.models.gameModels.enums.ZombieProjectileType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.models.multiplayer.MatchSession;
import com.workshop.net.Message;
import com.workshop.net.ServerApi;
import com.workshop.net.payload.GameOverPayload;
import com.workshop.net.payload.GameSnapshot;
import com.workshop.net.payload.ReactionPayload;
import com.workshop.net.payload.VersusAction;
import com.workshop.services.CollisionService;
import com.workshop.services.MultiplayerService;
import com.workshop.views.GameView;
import com.workshop.views.MainMenuView;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.EmojiTextures;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * صفحه‌ی مسابقه‌ی دونفره‌ی I, Zombie (فاز ۳) — هر دو نقش از همین صفحه استفاده می‌کنند.
 *
 * معماری «میزبان-معتبر»:
 *  - بازیکنِ گیاه‌ها = میزبانِ شبیه‌سازی: زمین را می‌سازد، منطق را جلو می‌برد،
 *    کاشت زامبیِ حریف را اعتبارسنجی و اعمال می‌کند، ~۱۰ بار در ثانیه اسنپ‌شات می‌فرستد
 *    و برنده را اعلام می‌کند (GAME_OVER).
 *  - بازیکنِ زامبی = کلاینتِ آینه‌ای: زمین را از اسنپ‌شات‌ها بازسازی و رندر می‌کند و
 *    کارت‌های زامبی‌اش را با پیام PLACE_ZOMBIE برای میزبان می‌فرستد.
 *
 * طبق داک: نقش‌ها رندوم‌اند (سرور تعیین می‌کند)، تایمر دو دقیقه‌ای بالای صفحه‌ی هر دو
 * طرف نمایش داده می‌شود، زامبی‌ها با خوردن هر ۵ مغز می‌برند و گیاه‌ها با زنده‌ماندن
 * تا پایان وقت؛ برد روی سرور به «مینی‌گیم‌های برده‌شده»‌ی برنده اضافه می‌شود.
 */
public class IZombieVersusScreen implements Screen {

    private static final float SNAPSHOT_INTERVAL = 0.1f; // ۱۰ اسنپ‌شات در ثانیه
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    private final Main mainGame;
    private final MatchSession match;
    private final boolean iAmPlants; // میزبانِ شبیه‌سازی
    private final String myUsername;
    private final String opponentUsername;

    private Game game;
    private CurrentGameData gameData;
    private IZombieVersus strategy;
    private GameView gameView;
    private CollisionService collisionService;

    // --- نوار وضعیت بالای صفحه ---
    private Label timerLabel;
    private Label sunLabel;
    private Label statusLabel;
    private final Label[] brainLabels = new Label[5];

    // --- دستِ کارت‌های پایین صفحه ---
    private Table handRow;
    private float handRefreshTimer = 0f;

    // --- انتخاب کارت ---
    private PlantType selectedPlant;
    private ZombieType selectedZombie;

    // --- وضعیت مسابقه ---
    private boolean started = false;
    private boolean ended = false;
    private boolean gameOverSent = false;
    private float snapshotTimer = 0f;

    // --- آخرین وضعیتِ آینه‌ای (سمت زامبی) ---
    private float mirrorRemainingSeconds = IZombieVersus.MATCH_DURATION_SECONDS;
    private int mirrorZombieSun = IZombieVersus.ZOMBIE_START_SUN;
    private boolean[] mirrorBrains = new boolean[5];
    private boolean firstSnapshotReceived = false;

    // --- واکنش‌ها (فاز امتیازی): پیامِ متنی آماده / ایموجی / استیکر متحرک ---
    // محتوای واکنش‌ها را می‌توانید همین‌جا عوض کنید:
    private static final String[] REACTION_TEXTS = {"Good luck!", "Nice move!", "Oops!"};
    // ایموجی‌های ثابت: چهره‌هایی که با Pixmap در لحظه کشیده می‌شوند (باز هم بدون فایلِ تصویر) —
    // چون فونتِ Skin بازی گلیفِ ایموجی ندارد و کاراکترهای یونیکد قبلی خالی رندر می‌شدند
    private static final String[] REACTION_EMOJIS = {EmojiTextures.HAPPY, EmojiTextures.WOW, EmojiTextures.ANGRY};
    // استیکرهای متحرک: انیمیشن‌های PAM خودِ بازی با PamActor (همان کامپوننت کارت‌های دست) — فایلِ جدید لازم ندارند
    private static final String[] REACTION_STICKER_IDS = {"ZOMBIE", "PEASHOOTER", "SUNFLOWER"};
    private static final float REACTION_BUBBLE_SECONDS = 3.5f; // ماندگاری حباب روی صفحه

    private Table reactionPicker;          // پنل انتخاب واکنش
    private Table reactionBubble;          // حباب نمایش واکنش در گوشه‌ی صفحه (سمتِ گیرنده)
    private Label reactionBubbleSender;    // نام فرستنده روی حباب
    private Table reactionBubbleContent;   // محتوای حباب (متن/ایموجی/استیکر)
    private float reactionBubbleSecondsLeft = 0f;

    // --- تستِ تأییدِ واکنشِ خودمان (بازخوردِ فرستنده): بالای صفحه، وسط، زودگذر ---
    private Table reactionToast;           // تستِ «You: ...» که بعد از ارسال بالای صفحه می‌آید
    private Table reactionToastContent;    // محتوای تست (متن یا آیکنِ ایموجی)
    private float reactionToastSecondsLeft = 0f;
    private static final float REACTION_TOAST_SECONDS = 3.0f;

    public IZombieVersusScreen(Main main) {
        mainGame = main;
        match = MatchSession.getCurrent();
        iAmPlants = match != null && match.isPlants();
        Player me = GeneralApp.getCurrentPlayer();
        myUsername = me != null ? me.getUsername() : "";
        opponentUsername = match != null ? match.getOpponentUsername() : "?";
    }

    @Override
    public void show() {
        if (match == null) {
            // بدون مسابقه‌ی فعال نباید به این صفحه آمده باشیم
            Uimanager.setScreen(new MainMenuView());
            return;
        }

        buildGameShell();
        gameView = new GameView();

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(new VersusInput());
        Gdx.input.setInputProcessor(multiplexer);
        Uimanager.setCurrentStage(gameView.getStage());

        buildStatusBar();
        buildHandRow();
        buildReactionUi(); // دکمه و پنل واکنش‌ها + حباب نمایش در گوشه‌ی صفحه
        showStartOverlay();
    }

    /** ساخت Game + CurrentGameData (دقیقاً مثل Chapter.buildLevel) با استراتژی دونفره. */
    private void buildGameShell() {
        game = new Game(new ArrayList<>(IZombieVersus.ZOMBIE_HAND), new ArrayList<Wave>(),
                103, 1, GameStrategyType.I_ZOMBIE_VERSUS);
        gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);
        strategy = (IZombieVersus) game.getGameStrategy();
        gameData.clearLawnMovers(); // در دوئل چمن‌زن نداریم

        if (iAmPlants) {
            // چیدمان اولیه‌ی گیاه‌ها فقط روی میزبان ساخته می‌شود؛ حریف با اسنپ‌شات می‌بیند
            strategy.setUpSurrounding();
            game.setSurroundingSetUp(true);
            collisionService = new CollisionService(game);
        }
    }

    // ---------------- نوار وضعیت بالا (تایمر + مغزها + خورشید) ----------------

    private void buildStatusBar() {
        Skin skin = Uimanager.getSkin();

        Table bar = new Table();
        bar.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));

        TextButton forfeitBtn = new TextButton("Forfeit", skin, "brown");
        forfeitBtn.addListener(click(new Runnable() {
            @Override
            public void run() {
                forfeit();
            }
        }));
        bar.add(forfeitBtn).width(90).height(36).pad(6);

        // دکمه‌ی واکنش‌ها: پنل انتخابِ پیام/ایموجی/استیکر را باز و بسته می‌کند؛ آیکنِ لبخند با
        // Pixmap کشیده می‌شود چون کاراکترِ 😊 هم مثل بقیه‌ی ایموجی‌های یونیکد خالی رندر می‌شد
        Table reactBtn = new Table();
        reactBtn.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactBtn.add(EmojiTextures.createIcon(EmojiTextures.HAPPY)).size(26, 26);
        reactBtn.addListener(click(new Runnable() {
            @Override
            public void run() {
                if (reactionPicker != null) reactionPicker.setVisible(!reactionPicker.isVisible());
            }
        }));
        bar.add(reactBtn).size(52, 36).pad(6);

        String roleText = iAmPlants ? "You: PLANTS" : "You: ZOMBIES";
        Label roleLabel = new Label(roleText + "  vs  " + opponentUsername, skin, "medium");
        bar.add(roleLabel).pad(10);

        // مغزها: هر ردیف یک مغز؛ خورده‌شده خاکستری می‌شود
        Table brains = new Table();
        for (int i = 0; i < 5; i++) {
            brainLabels[i] = new Label("\uD83E\uDDE0", skin, "medium"); // 🧠
            brains.add(brainLabels[i]).pad(2);
        }
        bar.add(brains).pad(10);

        // تایمر دو دقیقه‌ای وسط صفحه
        timerLabel = new Label("2:00", skin, "big");
        bar.add(timerLabel).expandX().center();

        sunLabel = new Label("Sun: -", skin, "medium");
        bar.add(sunLabel).pad(10);

        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        wrapper.add(bar).fillX().row();

        statusLabel = new Label("", skin, "secondary");
        wrapper.add(statusLabel).padTop(4).row();

        gameView.getStage().addActor(wrapper);
    }

    // ---------------- دستِ کارت‌ها (پایین صفحه) ----------------

    private void buildHandRow() {
        handRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(handRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshHandRow();
    }

    // ---------------- واکنش‌ها (پیام متنی / ایموجی / استیکر متحرک) ----------------

    /** پنل انتخاب واکنش (گوشه‌ی راستِ پایین، بالای دستِ کارت‌ها) + حباب نمایش (گوشه‌ی راستِ بالا). */
    private void buildReactionUi() {
        Skin skin = Uimanager.getSkin();

        // --- پنل انتخاب واکنش (با دکمه‌ی لبخندِ نوار بالا باز/بسته می‌شود) ---
        reactionPicker = new Table();
        reactionPicker.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10")); // همان بکِ نوار وضعیت
        reactionPicker.pad(10);
        reactionPicker.setVisible(false);

        // عنوانِ پنل تا بخش‌ها مرتب و خوانا باشند
        reactionPicker.add(new Label("Reactions", skin, "medium")).padBottom(6).row();

        // سطر ۱: پیام‌های متنی آماده
        Table texts = new Table();
        for (final String text : REACTION_TEXTS) {
            TextButton btn = new TextButton(text, skin, "brown");
            btn.addListener(click(new Runnable() {
                @Override
                public void run() {
                    sendReaction(ReactionPayload.KIND_TEXT, text);
                }
            }));
            texts.add(btn).width(105).height(32).pad(3);
        }
        reactionPicker.add(texts).row();

        // سطر ۲: ایموجی‌های ثابت — به‌جای کاراکترِ یونیکدِ بی‌گلیف، چهره‌های کشیده‌شده با Pixmap
        // (همان الگوی کلیک‌خورِ کارت‌ها؛ بدون هیچ فایلِ تصویری)
        Table emojis = new Table();
        for (final String emojiId : REACTION_EMOJIS) {
            Table cell = new Table();
            cell.add(EmojiTextures.createIcon(emojiId)).size(40, 40);
            cell.addListener(click(new Runnable() {
                @Override
                public void run() {
                    sendReaction(ReactionPayload.KIND_EMOJI, emojiId);
                }
            }));
            emojis.add(cell).size(48, 48).pad(4);
        }
        reactionPicker.add(emojis).padTop(6).row();

        // سطر ۳: استیکرهای متحرک — انیمیشن‌های PAM خودِ بازی با PamActor (همان کامپوننت کارت‌های دست)
        Table stickers = new Table();
        for (final String stickerId : REACTION_STICKER_IDS) {
            CreatureAssets.PamRef ref = stickerRef(stickerId);
            Table cell = new Table();
            if (PamAssets.isEnabled() && ref != null) {
                cell.add(new PamActor(ref)).size(48, 48);
            } else {
                cell.add(new Label("\u2B50", skin, "medium")); // ⭐ جایگزین اگر PAM فعال نبود
            }
            cell.addListener(click(new Runnable() {
                @Override
                public void run() {
                    sendReaction(ReactionPayload.KIND_STICKER, stickerId);
                }
            }));
            stickers.add(cell).size(56, 56).pad(3);
        }
        reactionPicker.add(stickers).padTop(4).row();

        Table pickerWrapper = new Table();
        pickerWrapper.setFillParent(true);
        pickerWrapper.bottom().right();
        pickerWrapper.add(reactionPicker).padBottom(128).padRight(16);
        gameView.getStage().addActor(pickerWrapper);

        // --- حباب نمایش واکنش: گوشه‌ی راستِ بالا، زیر نوار وضعیت ---
        reactionBubble = new Table();
        reactionBubble.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactionBubble.pad(10);
        reactionBubble.setVisible(false);

        reactionBubbleSender = new Label("", skin, "secondary");
        reactionBubble.add(reactionBubbleSender).left().row();
        reactionBubbleContent = new Table();
        reactionBubble.add(reactionBubbleContent);

        Table bubbleWrapper = new Table();
        bubbleWrapper.setFillParent(true);
        bubbleWrapper.top().right();
        bubbleWrapper.add(reactionBubble).padTop(64).padRight(16);
        gameView.getStage().addActor(bubbleWrapper);

        // --- تستِ تأییدِ واکنشِ خودمان: بالای صفحه (وسط)، زیر نوار وضعیت ---
        // حبابِ گوشه برای فرستنده دیر/سخت دیده می‌شد؛ بازخوردِ ارسال این‌جا، وسطِ بالای صفحه است
        reactionToast = new Table();
        reactionToast.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10")); // همان بکِ نوار وضعیت
        reactionToast.pad(8);
        reactionToast.setVisible(false);
        reactionToast.add(new Label("You:", skin, "secondary")).padRight(6);
        reactionToastContent = new Table();
        reactionToast.add(reactionToastContent);

        Table toastWrapper = new Table();
        toastWrapper.setFillParent(true);
        toastWrapper.top();
        toastWrapper.add(reactionToast).padTop(72);
        gameView.getStage().addActor(toastWrapper);
    }

    /** ارسال واکنش به حریف + تستِ تأییدِ زودگذر بالای صفحه‌ی خودمان (بعد خودکار محو می‌شود). */
    private void sendReaction(String kind, String value) {
        ServerApi.sendReaction(kind, value);
        showOwnReactionToast(kind, value); // فرستنده هم بازخورد می‌بیند — وسطِ بالای صفحه
        if (reactionPicker != null) reactionPicker.setVisible(false);
    }

    /** نمایش گرافیکی واکنش در گوشه‌ی صفحه؛ بعد از REACTION_BUBBLE_SECONDS ثانیه خودکار محو می‌شود. */
    private void showReactionBubble(String kind, String value, String senderName) {
        if (reactionBubble == null) return;
        Skin skin = Uimanager.getSkin();

        reactionBubbleSender.setText(senderName + ":");
        reactionBubbleContent.clearChildren();

        if (ReactionPayload.KIND_STICKER.equals(kind)) {
            CreatureAssets.PamRef ref = stickerRef(value);
            if (PamAssets.isEnabled() && ref != null) {
                reactionBubbleContent.add(new PamActor(ref)).size(110, 110);
            } else {
                reactionBubbleContent.add(new Label("\u2B50", skin, "big")).pad(6); // ⭐ جایگزین
            }
        } else if (ReactionPayload.KIND_EMOJI.equals(kind)) {
            // ایموجیِ ثابت: حالا واقعاً رندر می‌شود — تصویرِ کشیده‌شده با Pixmap (بدون فایل)
            reactionBubbleContent.add(EmojiTextures.createIcon(value)).size(72, 72).pad(4);
        } else {
            reactionBubbleContent.add(new Label(value, skin, "medium")).pad(6);
        }

        reactionBubble.setVisible(true);
        reactionBubbleSecondsLeft = REACTION_BUBBLE_SECONDS;
    }

    /** تستِ تأییدِ واکنش برای فرستنده: بالای صفحه (وسط) نمایش داده و بعد از چند ثانیه محو می‌شود. */
    private void showOwnReactionToast(String kind, String value) {
        if (reactionToast == null) return;
        Skin skin = Uimanager.getSkin();
        reactionToastContent.clearChildren();
        if (ReactionPayload.KIND_EMOJI.equals(kind)) {
            // ایموجیِ کشیده‌شده با Pixmap (همان تصویری که برای حریف می‌رود)
            reactionToastContent.add(EmojiTextures.createIcon(value)).size(40, 40);
        } else if (ReactionPayload.KIND_STICKER.equals(kind)) {
            CreatureAssets.PamRef ref = stickerRef(value);
            if (PamAssets.isEnabled() && ref != null) {
                reactionToastContent.add(new PamActor(ref)).size(56, 56);
            } else {
                reactionToastContent.add(new Label("\u2B50", skin, "big")); // ⭐ جایگزین
            }
        } else {
            reactionToastContent.add(new Label(value, skin, "medium"));
        }
        reactionToast.setVisible(true);
        reactionToastSecondsLeft = REACTION_TOAST_SECONDS;
    }

    /** نگاشت شناسه‌ی استیکر به انیمیشن PAM موجود در بازی (برای تغییر استیکرها همین‌جا را ویرایش کنید). */
    private static CreatureAssets.PamRef stickerRef(String stickerId) {
        if ("ZOMBIE".equals(stickerId)) return CreatureAssets.forZombie(ZombieType.DEFAULT);
        if ("PEASHOOTER".equals(stickerId)) return CreatureAssets.forPlant(PlantType.PEASHOOTER);
        if ("SUNFLOWER".equals(stickerId)) return CreatureAssets.forPlant(PlantType.SUNFLOWER);
        return null;
    }

    private void refreshHandRow() {
        if (handRow == null) return;
        handRow.clearChildren();

        if (iAmPlants) {
            for (final PlantType type : IZombieVersus.PLANT_HAND) {
                boolean affordable = strategy != null && strategy.getPlantSun() >= type.getSunCost();
                Table card = buildCard(CreatureAssets.forPlant(type), type.getPlantName(),
                        type.getSunCost(), affordable, selectedPlant == type);
                card.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        if (!started || ended) return;
                        selectedZombie = null;
                        selectedPlant = (selectedPlant == type) ? null : type;
                        refreshHandRow();
                    }
                }));
                handRow.add(card).size(64, 76).pad(4);
            }
        } else {
            for (final ZombieType type : IZombieVersus.ZOMBIE_HAND) {
                int cost = IZombie.getZombiePrice(type);
                boolean affordable = mirrorZombieSun >= cost;
                Table card = buildCard(CreatureAssets.forZombie(type), type.name(), cost,
                        affordable, selectedZombie == type);
                card.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        if (!started || ended) return;
                        selectedPlant = null;
                        selectedZombie = (selectedZombie == type) ? null : type;
                        refreshHandRow();
                    }
                }));
                handRow.add(card).size(64, 76).pad(4);
            }
        }
    }

    private Table buildCard(CreatureAssets.PamRef ref, String fallbackName, int cost,
                            boolean affordable, boolean selected) {
        Skin skin = Uimanager.getSkin();
        Table card = new Table();
        card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        if (selected) card.setColor(new Color(0.6f, 1f, 0.6f, 1f));
        else if (!affordable) card.setColor(new Color(0.5f, 0.5f, 0.5f, 1f));

        if (PamAssets.isEnabled() && ref != null) {
            card.add(new PamActor(ref)).size(48, 48).row();
        } else {
            Label nameLabel = new Label(fallbackName, skin, "default");
            nameLabel.setFontScale(0.5f);
            card.add(nameLabel).width(60).row();
        }
        card.add(new Label(String.valueOf(cost), skin, "secondary"));
        return card;
    }

    // ---------------- پاپ‌آپ‌ها ----------------

    private void showStartOverlay() {
        String objective = iAmPlants
                ? "You are the PLANTS!\nDefend your 5 brains for 2 minutes.\nPlace plants on empty tiles to stop the zombies."
                : "You are the ZOMBIES!\nEat all 5 brains before time runs out.\nPlace zombies behind the red line (column 5+).";

        Uimanager.showOverlay(gameView.getStage(), "I, Zombie - Versus", 480, false, (content, close) -> {
            Label vsLabel = new Label("You vs " + opponentUsername, skin(), "medium");
            vsLabel.setAlignment(Align.center);
            content.add(vsLabel).width(420).padBottom(10).row();

            Label objectiveLabel = new Label(objective, skin(), "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(420).padBottom(20).row();

            TextButton startBtn = new TextButton(iAmPlants ? "DEFEND!" : "ATTACK!", skin(), "green");
            startBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    started = true;
                    if (!iAmPlants && !firstSnapshotReceived && statusLabel != null) {
                        statusLabel.setText("Waiting for the field to sync...");
                    }
                }
            });
            content.add(startBtn).width(240).height(50);
        });
    }

    private void showEndOverlay(boolean iWon, String reason, String winnerName) {
        Uimanager.showOverlay(gameView.getStage(), iWon ? "VICTORY!" : "DEFEAT", 460, false, (content, close) -> {
            Label winnerLabel = new Label(iWon
                    ? "You won the match! (+1 minigame win)"
                    : winnerName + " won the match.", skin(), "medium");
            winnerLabel.setAlignment(Align.center);
            content.add(winnerLabel).width(400).padBottom(10).row();

            Label reasonLabel = new Label(translateReason(reason), skin(), "secondary");
            reasonLabel.setWrap(true);
            reasonLabel.setAlignment(Align.center);
            content.add(reasonLabel).width(400).padBottom(20).row();

            TextButton backBtn = new TextButton("BACK TO MENU", skin(), "green");
            backBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    goBackToMenu();
                }
            });
            content.add(backBtn).width(240).height(50);
        });
    }

    // ---------------- حلقه‌ی رندر ----------------

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        drainNetworkMessages();

        if (iAmPlants && !ended) {
            if (started) {
                stepSimulation(clampedDelta);
                if (strategy != null && strategy.getWinner() != null) {
                    String winnerName = IZombieVersus.WINNER_ZOMBIES.equals(strategy.getWinner())
                            ? zombieUsername() : plantsUsername();
                    finishMatch(winnerName, strategy.getReason(), true);
                }
            }
            // اسنپ‌شات از همان لحظه‌ی ورود به صفحه فرستاده می‌شود (حتی قبل از زدنِ DEFEND) تا
            // حریفِ زامبی بلافاصله چیدمانِ زمین را ببیند؛ قبلاً تا شروعِ میزبان چیزی نمی‌دید
            snapshotTimer += clampedDelta;
            if (snapshotTimer >= SNAPSHOT_INTERVAL) {
                snapshotTimer = 0f;
                sendSnapshot();
            }
        }

        // سمتِ آینه: بین دو اسنپ‌شات (۱۰۰ میلی‌ثانیه) زامبی‌ها و تیرها با سرعتِ سینک‌شده حرکت
        // می‌کنند تا حرکت نرم دیده شود؛ موقعیتِ دقیق با اسنپ‌شاتِ بعدی دوباره اصلاح می‌شود
        if (!iAmPlants && started && !ended) {
            mirrorDeadReckoning(clampedDelta);
        }

        // تایمر حباب واکنش: بعد از چند ثانیه خودکار مخفی می‌شود
        if (reactionBubbleSecondsLeft > 0f) {
            reactionBubbleSecondsLeft -= clampedDelta;
            if (reactionBubbleSecondsLeft <= 0f && reactionBubble != null) {
                reactionBubble.setVisible(false);
            }
        }
        // تستِ تأییدِ واکنشِ خودمان (بالای صفحه) هم بعد از چند ثانیه محو می‌شود
        if (reactionToastSecondsLeft > 0f) {
            reactionToastSecondsLeft -= clampedDelta;
            if (reactionToastSecondsLeft <= 0f && reactionToast != null) {
                reactionToast.setVisible(false);
            }
        }

        // نرخ رفرش دست و نوار وضعیت
        handRefreshTimer += clampedDelta;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshHandRow();
            refreshStatusBar();
        }

        gameView.render(gameData, clampedDelta);
    }

    /** ترتیب دقیقاً مثل GameEngine.stepFrame، اما بدون منطق تک‌نفره‌ی برد/باخت/سیو. */
    private void stepSimulation(float delta) {
        strategy.onTick(delta);
        game.update(delta);
        if (collisionService == null) collisionService = new CollisionService(game);
        collisionService.updateCollisions();
        collisionService.updateLawnMowers();
        gameData.cleanupDeadEntities();
        gameData.setElapsedTime(gameData.getElapsedTime() + delta);
        CurrentGameData.drainMessages(); // پیام‌های ریز هر فریم دور ریخته می‌شوند
    }

    // ---------------- شبکه ----------------

    private void drainNetworkMessages() {
        MultiplayerService multiplayer = MultiplayerService.getInstance();
        Message message;
        while ((message = multiplayer.pollGamePush()) != null) {
            if (message.type == null) continue;
            switch (message.type) {
                case STATE_UPDATE:
                    if (!iAmPlants) {
                        GameSnapshot snapshot = message.payloadAs(GameSnapshot.class);
                        if (snapshot != null) applySnapshot(snapshot);
                    }
                    break;

                case PLACE_ZOMBIE:
                    // فقط میزبان (گیاه‌ها) کاشتِ حریف را اعتبارسنجی و اعمال می‌کند؛ حتی اگر میزبان هنوز
                    // DEFEND را نزده باشد هم می‌پذیریم تا کاشتِ زودهنگامِ حریف بی‌صدا گم نشود
                    // (زامبیِ کاشته‌شده تا شروعِ مسابقه فقط سر جایش می‌ایستد)
                    if (iAmPlants && !ended) {
                        VersusAction action = message.payloadAs(VersusAction.class);
                        if (action != null && action.zombieType != null) {
                            try {
                                strategy.tryPlaceZombie(ZombieType.valueOf(action.zombieType),
                                        action.row, action.col);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    break;

                case GAME_OVER: {
                    GameOverPayload payload = message.payloadAs(GameOverPayload.class);
                    if (payload != null) {
                        finishMatch(payload.winnerUsername, payload.reason, false);
                    }
                    break;
                }

                case REACTION: {
                    // واکنشِ حریف (پیام متنی/ایموجی/استیکر متحرک) — گرافیکی در گوشه‌ی صفحه نمایش داده می‌شود
                    ReactionPayload payload = message.payloadAs(ReactionPayload.class);
                    if (payload != null && payload.kind != null && payload.value != null) {
                        showReactionBubble(payload.kind, payload.value, opponentUsername);
                    }
                    break;
                }

                default:
                    break;
            }
        }
    }

    private void sendSnapshot() {
        GameSnapshot snapshot = new GameSnapshot();
        snapshot.remainingSeconds = strategy.getRemainingSeconds();
        snapshot.zombieSun = gameData.getSunAmount();
        snapshot.plantSun = strategy.getPlantSun();
        snapshot.brains = strategy.getBrainsEaten().clone();

        for (Plant plant : new ArrayList<>(gameData.getPlants())) {
            if (plant.getPosition() == null || plant.getPlantType() == null) continue;
            GameSnapshot.PlantSnap ps = new GameSnapshot.PlantSnap();
            ps.type = plant.getPlantType().name();
            ps.row = plant.getRow();
            ps.col = plant.getColumn();
            ps.hp = plant.getHp();
            // استیت هم می‌رود تا انیمیشنِ شلیک (ACTIONING) و فلشِ ضربه (HIT) سمتِ حریف دیده شود
            ps.state = plant.getState() != null ? plant.getState().name() : PlantState.IDLE.name();
            snapshot.plants.add(ps);
        }
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.getPosition() == null || zombie.getType() == null) continue;
            GameSnapshot.ZombieSnap zs = new GameSnapshot.ZombieSnap();
            zs.netId = zombie.getNetId();
            zs.type = zombie.getType().name();
            zs.row = zombie.getRow();
            zs.x = zombie.getPosition().x;
            zs.hp = zombie.getHp();
            // firstHp میزبان فرستاده می‌شود تا مراحلِ آسیب‌دیدگی (افتادنِ دست/سر) حتی اگر سختیِ
            // بازیِ دو طرف فرق کند، یکی دیده شود
            zs.maxHp = zombie.getFirstHp();
            // استیتِ واقعی (راه‌رفتن/خوردن/مردن/قابلیتِ خاص) — قبلاً سینک نمی‌ش�� و زامبی‌های حریف
            // همیشه فقط راه می‌رفتند و هنگامِ مرگ بی‌انیمیشن ناپدید می‌شدند
            zs.state = zombie.getZombieState() != null ? zombie.getZombieState().name()
                    : ZombieState.MOVING.name();
            zs.speedX = zombie.getSpeed() != null ? zombie.getSpeed().x : 0f;
            zs.hit = zombie.isHit();
            zs.glowing = zombie.isGlowing();
            for (ArmorType armor : zombie.getArmors()) {
                zs.armors.add(armor != null ? armor.name() : null);
            }
            for (Integer armorHp : zombie.getArmorsHp()) {
                zs.armorsHp.add(armorHp != null ? armorHp : 0);
            }
            // افکت‌ها (کُندی/یخ/کره/زهر/هیپنوتیزم) برای تینت و جلوه‌های بصری سمتِ حریف
            for (Effect effect : zombie.getEffects()) {
                if (effect != null) zs.effects.add(effect.getClass().getSimpleName());
            }
            snapshot.zombies.add(zs);
        }
        // پرتابه‌ها (نخود/کره و...) — قبلاً اصلاً فرستاده نمی‌شدند و بازیکنِ زامبی هیچ تیری نمی‌دید
        for (Projectile projectile : new ArrayList<>(gameData.getProjectiles())) {
            if (projectile.getPosition() == null || projectile.isDestroyed()) continue;
            GameSnapshot.ProjectileSnap ps = new GameSnapshot.ProjectileSnap();
            ps.netId = projectile.getNetId();
            ps.row = projectile.getRow();
            ps.x = projectile.getPosition().x;
            ps.y = projectile.getPosition().y;
            ps.speedX = projectile.getSpeed() != null ? projectile.getSpeed().x : 0f;
            ps.speedY = projectile.getSpeed() != null ? projectile.getSpeed().y : 0f;
            ps.state = projectile.getProjectileState() != null
                    ? projectile.getProjectileState().name() : ProjectileState.FLYING.name();
            if (projectile instanceof PlantProjectile) {
                ps.kind = "PLANT";
                ps.type = ((PlantProjectile) projectile).getType() != null
                        ? ((PlantProjectile) projectile).getType().name() : null;
            } else if (projectile instanceof ZombieProjectile) {
                ps.kind = "ZOMBIE";
                ps.type = ((ZombieProjectile) projectile).getType() != null
                        ? ((ZombieProjectile) projectile).getType().name() : null;
            } else {
                continue;
            }
            snapshot.projectiles.add(ps);
        }
        ServerApi.sendGameSnapshot(snapshot);
    }

    /** اعمال اسنپ‌شات روی زمین آینه‌ای (سمت زامبی). منطقِ شبیه‌سازی اینجا اجرا نمی‌شود. */
    private void applySnapshot(GameSnapshot snapshot) {
        firstSnapshotReceived = true;
        mirrorRemainingSeconds = snapshot.remainingSeconds;
        mirrorZombieSun = snapshot.zombieSun;
        if (snapshot.brains != null && snapshot.brains.length == 5) mirrorBrains = snapshot.brains;
        gameData.setSunAmount(snapshot.zombieSun); // تا HUD هم عدد درست را نشان بدهد

        syncPlants(snapshot);
        syncZombies(snapshot);
        syncProjectiles(snapshot);
    }

    /**
     * مهم: گیاه‌ها از نو ساخته نمی‌شوند بلکه با آبجکتِ قبلی‌شان «جفت» می‌شوند.
     * تایمر انیمیشن در GameView به خودِ آبجکت گره خورده (nextStateTime)؛ اگر با هر اسنپ‌شات
     * آبجکتِ تا��ه بسازیم، انیمیشن هر ۰.۱ ثانیه ریست می‌شود و گیاه فقط می‌لرزد.
     * کلید جفت‌سازی: همان خانه (row,col) + همان نوع — در دوئل هر خانه حداکثر یک گیاه دارد.
     */
    private void syncPlants(GameSnapshot snapshot) {
        List<GameSnapshot.PlantSnap> wanted = snapshot.plants != null
                ? snapshot.plants : new ArrayList<GameSnapshot.PlantSnap>();

        // گیاه‌هایی که در اسنپ‌شات نیستند حذف می‌شوند؛ بقیه دست‌نخورده می‌مانند تا انیمیشن ادامه یابد
        for (Plant plant : new ArrayList<>(gameData.getPlants())) {
            if (plant.getPosition() == null || plant.getPlantType() == null) continue;
            GameSnapshot.PlantSnap match = null;
            for (GameSnapshot.PlantSnap ps : wanted) {
                if (ps.row == plant.getRow() && ps.col == plant.getColumn()
                        && plant.getPlantType().name().equals(ps.type)) {
                    match = ps;
                    break;
                }
            }
            if (match == null) {
                gameData.unregisterEntity(plant); // خورده یا بیل شده
            } else {
                plant.setHp(match.hp); // برای افکت آسیب‌دیدگی
                // استیت هم سینک می‌شود تا انیمیشنِ شلیک و فلشِ ضربه سمتِ حریف دیده شود
                if (match.state != null) {
                    try {
                        plant.setState(PlantState.valueOf(match.state));
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // گیاه‌هایی که در اسنپ‌شات هستند ولی هنوز روی زمین آینه‌ای نیستند (تازه کاشته شده‌اند)
        for (GameSnapshot.PlantSnap ps : wanted) {
            if (findMirrorPlant(ps.row, ps.col, ps.type) != null) continue;
            try {
                Plant plant = new PlantFactory().createNewPlant(PlantType.valueOf(ps.type));
                Tile tile = gameData.findTile(ps.row, ps.col);
                if (tile != null) plant.setTile(tile);
                plant.setPosition(new Vector2(ps.col * 100 + 50, ps.row * 100 + 50));
                plant.setHp(ps.hp);
                if (ps.state != null) {
                    try {
                        plant.setState(PlantState.valueOf(ps.state));
                    } catch (Exception ignored) {
                    }
                }
                gameData.spawnPlant(plant);
            } catch (Exception ignored) {
            }
        }
    }

    private Plant findMirrorPlant(int row, int col, String typeName) {
        for (Plant plant : gameData.getPlants()) {
            if (plant.getPosition() != null && plant.getPlantType() != null
                    && plant.getRow() == row && plant.getColumn() == col
                    && plant.getPlantType().name().equals(typeName)) {
                return plant;
            }
        }
        return null;
    }

    /**
     * جفت‌سازی زامبی‌ها با netId انجام می‌شود (نه با «نزدیک‌ترین x» مثل قبل) — آن روشِ قدیمی وقتی
     * دو زامبیِ هم‌نوعِ هم‌ردیف از هم رد می‌شدند (مثلاً یکی هیپنوتیزه برمی‌گشت) هویتشان را عوض
     * می‌کرد و انیمیشن می‌پرید. حالا همان آبجکت حفظ می‌شود و همه‌ی فیلدهای ظاهری (استیتِ انیمیشن،
     * زره‌ها، افکت‌ها، فلشِ ضربه) هم سینک می‌شوند؛ قبلاً این‌ها اصلاً فرس��اده نمی‌شدند.
     */
    private void syncZombies(GameSnapshot snapshot) {
        List<GameSnapshot.ZombieSnap> wanted = snapshot.zombies != null
                ? snapshot.zombies : new ArrayList<GameSnapshot.ZombieSnap>();

        Set<Integer> seen = new HashSet<>();
        for (GameSnapshot.ZombieSnap zs : wanted) {
            seen.add(zs.netId);
            Zombie zombie = findZombieByNetId(zs.netId);
            if (zombie == null) {
                zombie = spawnMirrorZombie(zs); // تازه روی زمین آمده
            }
            if (zombie != null) applyZombieSnap(zombie, zs);
        }

        // زامبی‌هایی که در اسنپ‌شات نیستند (کشته شده‌اند یا مغز خورده‌اند) حذف می‌شوند
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (!seen.contains(zombie.getNetId())) gameData.unregisterEntity(zombie);
        }
    }

    private Zombie findZombieByNetId(int netId) {
        for (Zombie zombie : gameData.getZombies()) {
            if (zombie.getNetId() == netId) return zombie;
        }
        return null;
    }

    private Zombie spawnMirrorZombie(GameSnapshot.ZombieSnap zs) {
        try {
            Zombie zombie = ZombieFactory.createNewZombie(ZombieType.valueOf(zs.type),
                    gameData.findTile(zs.row, Game.TOTAL_COLS - 1));
            zombie.setNetId(zs.netId); // شناسه‌ی میزبان کپی می‌شود تا جفت‌سازی پایدار بماند
            if (zombie.getPosition() != null) {
                zombie.getPosition().x = zs.x;
                zombie.getPosition().y = zs.row * 100 + 50;
            } else {
                zombie.setPosition(new Vector2(zs.x, zs.row * 100 + 50));
            }
            zombie.setRow(zs.row);
            gameData.spawnZombie(zombie);
            return zombie;
        } catch (Exception ignored) {
            return null;
        }
    }

    /** اعمال همه‌ی فیلدهای ظاهریِ اسنپ‌شات روی زامبیِ آینه‌ای (بدون اجرای منطقِ شبیه‌سازی). */
    private void applyZombieSnap(Zombie zombie, GameSnapshot.ZombieSnap zs) {
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = zs.x;
            zombie.getPosition().y = zs.row * 100 + 50;
        }
        zombie.setRow(zs.row);
        zombie.setHp(zs.hp);
        if (zs.maxHp > 0) zombie.setMaxHpOverride(zs.maxHp);
        // استیتِ واقعی (راه‌رفتن/خوردن/مرگ/پرواز/قابلیت) تا انیمیشنِ درست پخش شود
        if (zs.state != null) {
            try {
                zombie.setZombieState(ZombieState.valueOf(zs.state));
            } catch (Exception ignored) {
            }
        }
        if (zombie.getSpeed() != null) {
            zombie.getSpeed().x = zs.speedX; // برای dead reckoning بین اسنپ‌شات‌ها
        }
        zombie.setHitFlashActive(zs.hit);
        zombie.setGlowing(zs.glowing);

        // زره‌ها و جانشان — تا مراحلِ آسیب‌دیدگیِ سطل/کلاه روی آینه هم دیده شود
        zombie.getArmors().clear();
        if (zs.armors != null) {
            for (String armorName : zs.armors) {
                if (armorName == null) continue;
                try {
                    zombie.getArmors().add(ArmorType.valueOf(armorName));
                } catch (Exception ignored) {
                }
            }
        }
        zombie.getArmorsHp().clear();
        if (zs.armorsHp != null) zombie.getArmorsHp().addAll(zs.armorsHp);

        syncZombieEffects(zombie, zs.effects);
    }

    /**
     * افکت‌های زامبی (کُندی/یخ/کره/زهر/هیپنوتیزم) روی آینه فقط برای ظاهر لازم‌اند — تینت آبی،
     * قالبِ یخ، کره روی سر و... منطقشان اینجا اجرا نمی‌شود (update صدا زده نمی‌شود)، پس فقط
     * ساختنِ نمونه کافی است؛ حذف/اضافه با هر اسنپ‌شات دوباره هماهنگ می‌شود.
     */
    private void syncZombieEffects(Zombie zombie, List<String> wantedEffects) {
        List<String> wanted = wantedEffects != null ? wantedEffects : new ArrayList<String>();

        // افکت‌هایی که دیگر روی میزبان وجود ندارند حذف می‌شوند (مثلاً یخ آب شده)
        for (Effect effect : new ArrayList<>(zombie.getEffects())) {
            if (effect == null) continue;
            if (!wanted.contains(effect.getClass().getSimpleName())) {
                zombie.removeEffect(effect);
            }
        }
        // افکت‌های تازه اضافه می‌شوند
        for (String name : wanted) {
            if (name == null || hasZombieEffect(zombie, name)) continue;
            switch (name) {
                case "Chilled":
                    zombie.addEffect(new Chilled(0f));
                    break;
                case "ZombieFrozen":
                    zombie.addEffect(new ZombieFrozen());
                    break;
                case "Butter":
                    zombie.addEffect(new Butter(0f));
                    break;
                case "Poisoned":
                    zombie.addEffect(new Poisoned(0f, 0));
                    break;
                case "Hypnotized":
                    zombie.setHypnotized(true);
                    break;
                default:
                    break; // افکت ناشناخته: فعلاً جلوه‌ی بصری‌ای ندارد، ردش می‌کنیم
            }
        }
        // اگر هیپنوتیزم تمام شده، فلگش هم خاموش شود تا تینت/جهت برگردد
        if (!wanted.contains("Hypnotized") && zombie.isHypnotized()) {
            zombie.setHypnotized(false);
        }
    }

    private boolean hasZombieEffect(Zombie zombie, String simpleName) {
        for (Effect effect : zombie.getEffects()) {
            if (effect != null && effect.getClass().getSimpleName().equals(simpleName)) return true;
        }
        return false;
    }

    /**
     * پرتابه‌ها (نخود/کره/یخ و...) — قبلاً اصلاً در اسنپ‌شات نبودند و سمتِ زامبی هیچ تیری
     * دیده نمی‌شد. با netId جفت می‌شوند تا انیمیشنِ پروازشان نپرد؛ ساختن/برخوردشان همان
     * رویدادهای صوتیِ سمتِ میزبان را هم روی آینه پخش می‌کند.
     */
    private void syncProjectiles(GameSnapshot snapshot) {
        List<GameSnapshot.ProjectileSnap> wanted = snapshot.projectiles != null
                ? snapshot.projectiles : new ArrayList<GameSnapshot.ProjectileSnap>();

        Set<Integer> seen = new HashSet<>();
        for (GameSnapshot.ProjectileSnap ps : wanted) {
            seen.add(ps.netId);
            Projectile projectile = findProjectileByNetId(ps.netId);
            if (projectile == null) {
                projectile = spawnMirrorProjectile(ps);
            }
            if (projectile == null) continue;

            if (projectile.getPosition() != null) {
                projectile.getPosition().x = ps.x;
                projectile.getPosition().y = ps.y;
            }
            projectile.setRow(ps.row);
            if (projectile.getSpeed() != null) {
                projectile.getSpeed().x = ps.speedX;
                projectile.getSpeed().y = ps.speedY;
            }
            // برخورد: فقط در لحظه‌ی گذار به IMPACT یک‌بار پخش می‌شود (onHit خودش محافظت می‌کند)
            if (ProjectileState.IMPACT.name().equals(ps.state)
                    && projectile.getProjectileState() != ProjectileState.IMPACT) {
                projectile.onHit();
            }
        }

        // پرتابه‌هایی که دیگر روی میزبان نیستند (به هدف خورده‌اند یا از زمین خارج شده‌اند) حذف می‌شوند
        for (Projectile projectile : new ArrayList<>(gameData.getProjectiles())) {
            if (!seen.contains(projectile.getNetId())) {
                gameData.removeProjectile(projectile);
            }
        }
    }

    private Projectile findProjectileByNetId(int netId) {
        for (Projectile projectile : gameData.getProjectiles()) {
            if (projectile.getNetId() == netId) return projectile;
        }
        return null;
    }

    private Projectile spawnMirrorProjectile(GameSnapshot.ProjectileSnap ps) {
        try {
            if ("PLANT".equals(ps.kind)) {
                PlantProjectileType type = ps.type != null
                        ? PlantProjectileType.valueOf(ps.type) : PlantProjectileType.PEA;
                int col = Math.max(0, Math.min(Game.TOTAL_COLS - 1, (int) (ps.x / 100f)));
                Tile tile = gameData.findTile(ps.row, col);
                if (tile == null) return null;
                PlantProjectile projectile = new PlantProjectile(tile, type, 0);
                projectile.setNetId(ps.netId);
                if (projectile.getPosition() != null) {
                    projectile.getPosition().x = ps.x;
                    projectile.getPosition().y = ps.y;
                }
                return projectile;
            } else {
                ZombieProjectileType type = null;
                if (ps.type != null) {
                    try {
                        type = ZombieProjectileType.valueOf(ps.type);
                    } catch (Exception ignored) {
                    }
                }
                ZombieProjectile projectile = new ZombieProjectile(ps.row, new Vector2(ps.x, ps.y),
                        0, false, type);
                projectile.setNetId(ps.netId);
                return projectile;
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * حرکتِ نرمِ سمتِ آینه: بین دو اسنپ‌شات (هر ۱۰۰ میلی‌ثانیه) زامبی‌های در حال حرکت و تیرهای
     * در حال پرواز با سرعتِ سینک‌شده جلو می‌روند تا حرکت نرم دیده شود؛ اسنپ‌شاتِ بعدی دوباره
     * موقعیتِ دقیق را اصلاح می‌کند. منطقِ برخورد/آسیب اینجا اجرا نمی‌شود (فقط ظاهر).
     */
    private void mirrorDeadReckoning(float delta) {
        float ticks = delta * Game.TICKS_PER_SECOND;
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.getPosition() == null || zombie.getSpeed() == null) continue;
            if (zombie.getZombieState() != ZombieState.MOVING) continue; // در حال خوردن/مرگ/... جابه‌جا نمی‌شود
            zombie.getPosition().x += zombie.getSpeed().x * ticks;
        }
        for (Projectile projectile : new ArrayList<>(gameData.getProjectiles())) {
            if (projectile.getPosition() == null || projectile.getSpeed() == null) continue;
            if (projectile.getProjectileState() != ProjectileState.FLYING) continue;
            projectile.getPosition().x += projectile.getSpeed().x * ticks;
            projectile.getPosition().y += projectile.getSpeed().y * ticks;
        }
    }

    // ---------------- پایان مسابقه ----------------

    private void finishMatch(String winnerUsername, String reason, boolean notifyServer) {
        if (ended) return;
        ended = true;

        if (notifyServer && !gameOverSent) {
            gameOverSent = true;
            ServerApi.sendGameOver(winnerUsername, reason);
        }

        boolean iWon = myUsername != null && myUsername.equals(winnerUsername);
        if (iWon) {
            // نمایش فوری؛ ثبتِ معتبر روی سرور هم همان لحظه توسط سرور انجام می‌شود
            Player me = GeneralApp.getCurrentPlayer();
            if (me != null) me.increasePassedMinigames();
        }
        refreshStatusBar();
        showEndOverlay(iWon, reason, winnerUsername);
    }

    private void forfeit() {
        if (ended) return;
        gameOverSent = true;
        ServerApi.sendGameOver(opponentUsername, GameOverPayload.REASON_FORFEIT);
        finishMatch(opponentUsername, GameOverPayload.REASON_FORFEIT, false);
    }

    private void goBackToMenu() {
        MatchSession.clearCurrent();
        GeneralApp.getInstance().setCurrentGameData(null);
        Uimanager.setScreen(new MainMenuView());
    }

    private String translateReason(String reason) {
        if (reason == null) return "";
        if (GameOverPayload.REASON_OPPONENT_LEFT.equals(reason)) return "Your opponent disconnected.";
        if (GameOverPayload.REASON_FORFEIT.equals(reason)) return "The match ended by forfeit.";
        return reason;
    }

    // ---------------- نوار وضعیت ----------------

    private void refreshStatusBar() {
        if (timerLabel == null) return;
        float remaining = iAmPlants && strategy != null
                ? strategy.getRemainingSeconds() : mirrorRemainingSeconds;
        timerLabel.setText(formatTime(remaining));

        int sun = iAmPlants && strategy != null ? strategy.getPlantSun() : mirrorZombieSun;
        sunLabel.setText(iAmPlants ? "Your Sun (Plants): " + sun : "Your Sun (Zombies): " + sun);

        boolean[] brains = iAmPlants && strategy != null ? strategy.getBrainsEaten() : mirrorBrains;
        for (int i = 0; i < 5; i++) {
            if (brainLabels[i] != null) {
                brainLabels[i].setColor(brains[i] ? Color.GRAY : Color.WHITE);
            }
        }
        // مغزهای لبه‌ی چپِ زمین هم رسم شوند؛ قبلاً در حالتِ دوئل setBrainRowStates هرگز صدا زده
        // نمی‌شد و مغزها فقط در نوارِ بالای صفحه دیده می‌شدند، نه روی خودِ زمین
        if (gameView != null) gameView.setBrainRowStates(brains);

        if (!iAmPlants && firstSnapshotReceived && statusLabel != null && started && !ended) {
            statusLabel.setText("");
        }
    }

    private static String formatTime(float seconds) {
        int total = Math.max(0, (int) Math.ceil(seconds));
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    private String zombieUsername() {
        return iAmPlants ? opponentUsername : myUsername;
    }

    private String plantsUsername() {
        return iAmPlants ? myUsername : opponentUsername;
    }

    // ---------------- ورودی ----------------

    private class VersusInput extends InputAdapter {
        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (button == Input.Buttons.RIGHT) {
                selectedPlant = null;
                selectedZombie = null;
                refreshHandRow();
                return true;
            }
            if (button != Input.Buttons.LEFT || !started || ended) return false;

            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);
            if (tile == null) {
                selectedPlant = null;
                selectedZombie = null;
                refreshHandRow();
                return true;
            }
            int row = tile[0];
            int col = tile[1];

            if (iAmPlants) {
                if (selectedPlant == null) return false;
                String error = strategy.tryPlacePlant(selectedPlant, row, col);
                if (error == null || error.isEmpty()) selectedPlant = null;
                else gameView.showMessage(error);
                refreshHandRow();
                return true;
            } else {
                if (selectedZombie == null) return false;
                int cost = IZombie.getZombiePrice(selectedZombie);
                if (mirrorZombieSun < cost) {
                    gameView.showMessage("Not enough sun! Requires " + cost);
                    return true;
                }
                if (col < IZombieVersus.ZOMBIE_SPAWN_MIN_COL) {
                    gameView.showMessage("Zombies must be placed on or behind column "
                            + IZombieVersus.ZOMBIE_SPAWN_MIN_COL + "!");
                    return true;
                }
                // کاشت واقعی روی میزبان انجام می‌شود؛ با اسنپ‌شات بعدی روی زمین می‌بینیمش
                ServerApi.sendPlaceZombie(selectedZombie.name(), row, col);
                selectedZombie = null;
                refreshHandRow();
                return true;
            }
        }
    }

    private Skin skin() {
        return Uimanager.getSkin();
    }

    private static ClickListener click(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    // ---------------- چرخه‌ی حیات ----------------

    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        // اگر وسط مسابقه صفحه را ترک کردیم (مثلاً بستن اپ)، حریف برنده شود
        if (!ended && !gameOverSent && match != null) {
            gameOverSent = true;
            ServerApi.sendGameOver(opponentUsername, GameOverPayload.REASON_FORFEIT);
        }
        MatchSession.clearCurrent();
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) gameView.dispose();
    }
}
