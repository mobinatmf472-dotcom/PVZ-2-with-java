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
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.models.multiplayer.MatchSession;
import com.workshop.net.Message;
import com.workshop.net.ServerApi;
import com.workshop.net.payload.GameOverPayload;
import com.workshop.net.payload.GameSnapshot;
import com.workshop.net.payload.VersusAction;
import com.workshop.services.CollisionService;
import com.workshop.services.MultiplayerService;
import com.workshop.views.GameView;
import com.workshop.views.MainMenuView;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.ArrayList;
import java.util.List;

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
            card.add(new PamActor(ref.path, ref.clip)).size(48, 48).row();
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

        if (iAmPlants && started && !ended) {
            stepSimulation(clampedDelta);
            snapshotTimer += clampedDelta;
            if (snapshotTimer >= SNAPSHOT_INTERVAL) {
                snapshotTimer = 0f;
                sendSnapshot();
            }
            if (strategy != null && strategy.getWinner() != null) {
                String winnerName = IZombieVersus.WINNER_ZOMBIES.equals(strategy.getWinner())
                        ? zombieUsername() : plantsUsername();
                finishMatch(winnerName, strategy.getReason(), true);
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
                    // فقط میزبان (گیاه‌ها) کاشتِ حریف را اعتبارسنجی و اعمال می‌کند
                    if (iAmPlants && started && !ended) {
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
            snapshot.plants.add(ps);
        }
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.getPosition() == null || zombie.getType() == null) continue;
            GameSnapshot.ZombieSnap zs = new GameSnapshot.ZombieSnap();
            zs.type = zombie.getType().name();
            zs.row = zombie.getRow();
            zs.x = zombie.getPosition().x;
            zs.hp = zombie.getHp();
            snapshot.zombies.add(zs);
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
    }

    /**
     * مهم: گیاه‌ها از نو ساخته نمی‌شوند بلکه با آبجکتِ قبلی‌شان «جفت» می‌شوند.
     * تایمر انیمیشن در GameView به خودِ آبجکت گره خورده (nextStateTime)؛ اگر با هر اسنپ‌شات
     * آبجکتِ تازه بسازیم، انیمیشن هر ۰.۱ ثانیه ریست می‌شود و گیاه فقط می‌لرزد.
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
     * زامبی‌ها هم با همان منطق جفت می‌شوند: به‌جای ساختنِ از نو، نزدیک‌ترین زامبیِ هم‌ردیف
     * و هم‌نوع پیدا می‌شود و فقط موقعیتش به‌روز می‌شود تا انیمیشن راه رفتن نپرد.
     */
    private void syncZombies(GameSnapshot snapshot) {
        List<GameSnapshot.ZombieSnap> wanted = snapshot.zombies != null
                ? new ArrayList<>(snapshot.zombies) : new ArrayList<GameSnapshot.ZombieSnap>();
        // مرتب‌سازی برای جفت‌سازی پایدار (اول ردیف، بعد موقعیت افقی)
        wanted.sort((a, b) -> a.row != b.row ? Integer.compare(a.row, b.row) : Float.compare(a.x, b.x));

        List<Zombie> existing = new ArrayList<>(gameData.getZombies());
        boolean[] used = new boolean[existing.size()];

        for (GameSnapshot.ZombieSnap zs : wanted) {
            Zombie best = null;
            int bestIndex = -1;
            float bestDistance = Float.MAX_VALUE;
            for (int i = 0; i < existing.size(); i++) {
                if (used[i]) continue;
                Zombie zombie = existing.get(i);
                if (zombie.getPosition() == null || zombie.getType() == null) continue;
                if (zombie.getRow() != zs.row || !zombie.getType().name().equals(zs.type)) continue;
                float distance = Math.abs(zombie.getPosition().x - zs.x);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = zombie;
                    bestIndex = i;
                }
            }

            if (best != null) {
                // همان آبجکت قبلی می‌ماند؛ فقط موقعیت و hp به‌روز می‌شود → انیمیشن ریست نمی‌شود
                used[bestIndex] = true;
                best.getPosition().x = zs.x;
                best.getPosition().y = zs.row * 100 + 50;
                best.setRow(zs.row);
                best.setHp(zs.hp);
            } else {
                try {
                    Zombie zombie = ZombieFactory.createNewZombie(ZombieType.valueOf(zs.type),
                            gameData.findTile(zs.row, 9));
                    if (zombie.getPosition() != null) {
                        zombie.getPosition().x = zs.x;
                        zombie.getPosition().y = zs.row * 100 + 50;
                    } else {
                        zombie.setPosition(new Vector2(zs.x, zs.row * 100 + 50));
                    }
                    zombie.setRow(zs.row);
                    gameData.spawnZombie(zombie);
                } catch (Exception ignored) {
                }
            }
        }

        // زامبی‌هایی که در اسنپ‌شات نیستند (کشته شده‌اند یا مغز خورده‌اند) حذف می‌شوند
        for (int i = 0; i < existing.size(); i++) {
            if (!used[i]) gameData.unregisterEntity(existing.get(i));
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
