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


public class IZombieVersusScreen implements Screen {

    private static final float SNAPSHOT_INTERVAL = 0.1f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    private final Main mainGame;
    private final MatchSession match;
    private final boolean iAmPlants;
    private final String myUsername;
    private final String opponentUsername;

    private Game game;
    private CurrentGameData gameData;
    private IZombieVersus strategy;
    private GameView gameView;
    private CollisionService collisionService;


    private Label timerLabel;
    private Label sunLabel;
    private Label statusLabel;
    private final Label[] brainLabels = new Label[5];


    private Table handRow;
    private float handRefreshTimer = 0f;


    private PlantType selectedPlant;
    private ZombieType selectedZombie;


    private boolean started = false;
    private boolean ended = false;
    private boolean gameOverSent = false;
    private float snapshotTimer = 0f;


    private float mirrorRemainingSeconds = IZombieVersus.MATCH_DURATION_SECONDS;
    private int mirrorZombieSun = IZombieVersus.ZOMBIE_START_SUN;
    private boolean[] mirrorBrains = new boolean[5];
    private boolean firstSnapshotReceived = false;



    private static final String[] REACTION_TEXTS = {"Good luck!", "Nice move!", "Oops!"};


    private static final String[] REACTION_EMOJIS = {EmojiTextures.HAPPY, EmojiTextures.WOW, EmojiTextures.ANGRY};

    private static final String[] REACTION_STICKER_IDS = {"ZOMBIE", "PEASHOOTER", "SUNFLOWER"};
    private static final float REACTION_BUBBLE_SECONDS = 3.5f;

    private Table reactionPicker;
    private Table reactionBubble;
    private Label reactionBubbleSender;
    private Table reactionBubbleContent;
    private float reactionBubbleSecondsLeft = 0f;


    private Table reactionToast;
    private Table reactionToastContent;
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
        buildReactionUi();
        showStartOverlay();
    }


    private void buildGameShell() {
        game = new Game(new ArrayList<>(IZombieVersus.ZOMBIE_HAND), new ArrayList<Wave>(),
                103, 1, GameStrategyType.I_ZOMBIE_VERSUS);
        gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);
        strategy = (IZombieVersus) game.getGameStrategy();
        gameData.clearLawnMovers();

        if (iAmPlants) {

            strategy.setUpSurrounding();
            game.setSurroundingSetUp(true);
            collisionService = new CollisionService(game);
        }
    }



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


        Table brains = new Table();
        for (int i = 0; i < 5; i++) {
            brainLabels[i] = new Label("\uD83E\uDDE0", skin, "medium");
            brains.add(brainLabels[i]).pad(2);
        }
        bar.add(brains).pad(10);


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



    private void buildHandRow() {
        handRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(handRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshHandRow();
    }




    private void buildReactionUi() {
        Skin skin = Uimanager.getSkin();


        reactionPicker = new Table();
        reactionPicker.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactionPicker.pad(10);
        reactionPicker.setVisible(false);


        reactionPicker.add(new Label("Reactions", skin, "medium")).padBottom(6).row();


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


        Table stickers = new Table();
        for (final String stickerId : REACTION_STICKER_IDS) {
            CreatureAssets.PamRef ref = stickerRef(stickerId);
            Table cell = new Table();
            if (PamAssets.isEnabled() && ref != null) {
                cell.add(new PamActor(ref)).size(48, 48);
            } else {
                cell.add(new Label("\u2B50", skin, "medium"));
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



        reactionToast = new Table();
        reactionToast.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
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


    private void sendReaction(String kind, String value) {
        ServerApi.sendReaction(kind, value);
        showOwnReactionToast(kind, value);
        if (reactionPicker != null) reactionPicker.setVisible(false);
    }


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
                reactionBubbleContent.add(new Label("\u2B50", skin, "big")).pad(6);
            }
        } else if (ReactionPayload.KIND_EMOJI.equals(kind)) {

            reactionBubbleContent.add(EmojiTextures.createIcon(value)).size(72, 72).pad(4);
        } else {
            reactionBubbleContent.add(new Label(value, skin, "medium")).pad(6);
        }

        reactionBubble.setVisible(true);
        reactionBubbleSecondsLeft = REACTION_BUBBLE_SECONDS;
    }


    private void showOwnReactionToast(String kind, String value) {
        if (reactionToast == null) return;
        Skin skin = Uimanager.getSkin();
        reactionToastContent.clearChildren();
        if (ReactionPayload.KIND_EMOJI.equals(kind)) {

            reactionToastContent.add(EmojiTextures.createIcon(value)).size(40, 40);
        } else if (ReactionPayload.KIND_STICKER.equals(kind)) {
            CreatureAssets.PamRef ref = stickerRef(value);
            if (PamAssets.isEnabled() && ref != null) {
                reactionToastContent.add(new PamActor(ref)).size(56, 56);
            } else {
                reactionToastContent.add(new Label("\u2B50", skin, "big"));
            }
        } else {
            reactionToastContent.add(new Label(value, skin, "medium"));
        }
        reactionToast.setVisible(true);
        reactionToastSecondsLeft = REACTION_TOAST_SECONDS;
    }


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


            snapshotTimer += clampedDelta;
            if (snapshotTimer >= SNAPSHOT_INTERVAL) {
                snapshotTimer = 0f;
                sendSnapshot();
            }
        }



        if (!iAmPlants && started && !ended) {
            mirrorDeadReckoning(clampedDelta);
        }


        if (reactionBubbleSecondsLeft > 0f) {
            reactionBubbleSecondsLeft -= clampedDelta;
            if (reactionBubbleSecondsLeft <= 0f && reactionBubble != null) {
                reactionBubble.setVisible(false);
            }
        }

        if (reactionToastSecondsLeft > 0f) {
            reactionToastSecondsLeft -= clampedDelta;
            if (reactionToastSecondsLeft <= 0f && reactionToast != null) {
                reactionToast.setVisible(false);
            }
        }


        handRefreshTimer += clampedDelta;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshHandRow();
            refreshStatusBar();
        }

        gameView.render(gameData, clampedDelta);
    }


    private void stepSimulation(float delta) {
        strategy.onTick(delta);
        game.update(delta);
        if (collisionService == null) collisionService = new CollisionService(game);
        collisionService.updateCollisions();
        collisionService.updateLawnMowers();
        gameData.cleanupDeadEntities();
        gameData.setElapsedTime(gameData.getElapsedTime() + delta);
        CurrentGameData.drainMessages();
    }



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


            zs.maxHp = zombie.getFirstHp();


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

            for (Effect effect : zombie.getEffects()) {
                if (effect != null) zs.effects.add(effect.getClass().getSimpleName());
            }
            snapshot.zombies.add(zs);
        }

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


    private void applySnapshot(GameSnapshot snapshot) {
        firstSnapshotReceived = true;
        mirrorRemainingSeconds = snapshot.remainingSeconds;
        mirrorZombieSun = snapshot.zombieSun;
        if (snapshot.brains != null && snapshot.brains.length == 5) mirrorBrains = snapshot.brains;
        gameData.setSunAmount(snapshot.zombieSun);

        syncPlants(snapshot);
        syncZombies(snapshot);
        syncProjectiles(snapshot);
    }


    private void syncPlants(GameSnapshot snapshot) {
        List<GameSnapshot.PlantSnap> wanted = snapshot.plants != null
                ? snapshot.plants : new ArrayList<GameSnapshot.PlantSnap>();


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
                gameData.unregisterEntity(plant);
            } else {
                plant.setHp(match.hp);

                if (match.state != null) {
                    try {
                        plant.setState(PlantState.valueOf(match.state));
                    } catch (Exception ignored) {
                    }
                }
            }
        }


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


    private void syncZombies(GameSnapshot snapshot) {
        List<GameSnapshot.ZombieSnap> wanted = snapshot.zombies != null
                ? snapshot.zombies : new ArrayList<GameSnapshot.ZombieSnap>();

        Set<Integer> seen = new HashSet<>();
        for (GameSnapshot.ZombieSnap zs : wanted) {
            seen.add(zs.netId);
            Zombie zombie = findZombieByNetId(zs.netId);
            if (zombie == null) {
                zombie = spawnMirrorZombie(zs);
            }
            if (zombie != null) applyZombieSnap(zombie, zs);
        }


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
            zombie.setNetId(zs.netId);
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


    private void applyZombieSnap(Zombie zombie, GameSnapshot.ZombieSnap zs) {
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = zs.x;
            zombie.getPosition().y = zs.row * 100 + 50;
        }
        zombie.setRow(zs.row);
        zombie.setHp(zs.hp);
        if (zs.maxHp > 0) zombie.setMaxHpOverride(zs.maxHp);

        if (zs.state != null) {
            try {
                zombie.setZombieState(ZombieState.valueOf(zs.state));
            } catch (Exception ignored) {
            }
        }
        if (zombie.getSpeed() != null) {
            zombie.getSpeed().x = zs.speedX;
        }
        zombie.setHitFlashActive(zs.hit);
        zombie.setGlowing(zs.glowing);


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


    private void syncZombieEffects(Zombie zombie, List<String> wantedEffects) {
        List<String> wanted = wantedEffects != null ? wantedEffects : new ArrayList<String>();


        for (Effect effect : new ArrayList<>(zombie.getEffects())) {
            if (effect == null) continue;
            if (!wanted.contains(effect.getClass().getSimpleName())) {
                zombie.removeEffect(effect);
            }
        }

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
                    break;
            }
        }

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

            if (ProjectileState.IMPACT.name().equals(ps.state)
                    && projectile.getProjectileState() != ProjectileState.IMPACT) {
                projectile.onHit();
            }
        }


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


    private void mirrorDeadReckoning(float delta) {
        float ticks = delta * Game.TICKS_PER_SECOND;
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.getPosition() == null || zombie.getSpeed() == null) continue;
            if (zombie.getZombieState() != ZombieState.MOVING) continue;
            zombie.getPosition().x += zombie.getSpeed().x * ticks;
        }
        for (Projectile projectile : new ArrayList<>(gameData.getProjectiles())) {
            if (projectile.getPosition() == null || projectile.getSpeed() == null) continue;
            if (projectile.getProjectileState() != ProjectileState.FLYING) continue;
            projectile.getPosition().x += projectile.getSpeed().x * ticks;
            projectile.getPosition().y += projectile.getSpeed().y * ticks;
        }
    }



    private void finishMatch(String winnerUsername, String reason, boolean notifyServer) {
        if (ended) return;
        ended = true;

        if (notifyServer && !gameOverSent) {
            gameOverSent = true;
            ServerApi.sendGameOver(winnerUsername, reason);
        }

        boolean iWon = myUsername != null && myUsername.equals(winnerUsername);
        if (iWon) {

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



    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {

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
