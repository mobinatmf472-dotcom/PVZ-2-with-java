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
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SunOwner;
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
import java.util.List;

public class IZombieVersusScreen implements Screen {

    private static final float SNAPSHOT_INTERVAL    = 0.1f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    private final Main         mainGame;
    private final MatchSession match;
    private final boolean      iAmPlants;
    private final String       myUsername;
    private final String       opponentUsername;

    private Game             game;
    private CurrentGameData  gameData;
    private IZombieVersus    strategy;
    private GameView         gameView;
    private CollisionService collisionService;
    private VersusNetService netService;

    private Label         timerLabel;
    private Label         sunLabel;
    private Label         statusLabel;
    private final Label[] brainLabels = new Label[5];

    private Table handRow;
    private float handRefreshTimer = 0f;
    private float snapshotTimer    = 0f;

    private PlantType  selectedPlant;
    private ZombieType selectedZombie;

    private boolean started      = false;
    private boolean ended        = false;
    private boolean gameOverSent = false;

    public IZombieVersusScreen(Main main) {
        mainGame         = main;
        match            = MatchSession.getCurrent();
        iAmPlants        = match != null && match.isPlants();
        Player me        = GeneralApp.getCurrentPlayer();
        myUsername       = me != null ? me.getUsername() : "";
        opponentUsername = match != null ? match.getOpponentUsername() : "?";
    }

    // ------------------------------------------------------------------ show

    @Override
    public void show() {
        if (match == null) { Uimanager.setScreen(new MainMenuView()); return; }
        buildGameShell();
        netService = new VersusNetService();
        gameView   = new GameView();
        InputMultiplexer mx = new InputMultiplexer();
        mx.addProcessor(gameView.getStage());
        mx.addProcessor(new VersusInput());
        Gdx.input.setInputProcessor(mx);
        Uimanager.setCurrentStage(gameView.getStage());
        buildStatusBar();
        buildHandRow();
        netService.buildReactionUi(gameView.getStage());
        showStartOverlay();
    }

    private void buildGameShell() {
        game     = new Game(new ArrayList<>(IZombieVersus.ZOMBIE_HAND),
                            new ArrayList<Wave>(), 103, 1, GameStrategyType.I_ZOMBIE_VERSUS);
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

    // --------------------------------------------------------------- status bar

    private void buildStatusBar() {
        Skin skin = Uimanager.getSkin();
        Table bar = new Table();
        bar.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        TextButton forfeitBtn = new TextButton("Forfeit", skin, "brown");
        forfeitBtn.addListener(click(this::forfeit));
        bar.add(forfeitBtn).width(90).height(36).pad(6);
        bar.add(buildReactButton(skin)).size(52, 36).pad(6);
        bar.add(new Label(roleText(), skin, "medium")).pad(10);
        bar.add(buildBrainRow(skin)).pad(10);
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

    private Table buildReactButton(Skin skin) {
        Table btn = new Table();
        btn.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        btn.add(EmojiTextures.createIcon(EmojiTextures.HAPPY)).size(26, 26);
        btn.addListener(click(() -> netService.toggleReactionPicker()));
        return btn;
    }

    private Table buildBrainRow(Skin skin) {
        Table row = new Table();
        for (int i = 0; i < 5; i++) {
            brainLabels[i] = new Label("\uD83E\uDDE0", skin, "medium");
            row.add(brainLabels[i]).pad(2);
        }
        return row;
    }

    private String roleText() {
        return (iAmPlants ? "You: PLANTS" : "You: ZOMBIES") + "  vs  " + opponentUsername;
    }

    // ----------------------------------------------------------------- hand row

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
        if (iAmPlants) addPlantCards();
        else           addZombieCards();
    }

    private void addPlantCards() {
        for (final PlantType type : IZombieVersus.PLANT_HAND) {
            boolean affordable = strategy != null && strategy.getPlantSun() >= type.getSunCost();
            Table card = buildCard(CreatureAssets.forPlant(type), type.getPlantName(),
                    type.getSunCost(), affordable, selectedPlant == type);
            card.addListener(click(() -> {
                if (!started || ended) return;
                selectedZombie = null;
                selectedPlant  = (selectedPlant == type) ? null : type;
                refreshHandRow();
            }));
            handRow.add(card).size(64, 76).pad(4);
        }
    }

    private void addZombieCards() {
        for (final ZombieType type : IZombieVersus.ZOMBIE_HAND) {
            int cost = IZombie.getZombiePrice(type);
            boolean affordable = netService.mirrorZombieSun >= cost;
            Table card = buildCard(CreatureAssets.forZombie(type), type.name(),
                    cost, affordable, selectedZombie == type);
            card.addListener(click(() -> {
                if (!started || ended) return;
                selectedPlant  = null;
                selectedZombie = (selectedZombie == type) ? null : type;
                refreshHandRow();
            }));
            handRow.add(card).size(64, 76).pad(4);
        }
    }

    private Table buildCard(CreatureAssets.PamRef ref, String name,
                            int cost, boolean affordable, boolean selected) {
        Skin skin = Uimanager.getSkin();
        Table card = new Table();
        card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        if (selected)         card.setColor(new Color(0.6f, 1f, 0.6f, 1f));
        else if (!affordable) card.setColor(new Color(0.5f, 0.5f, 0.5f, 1f));
        if (PamAssets.isEnabled() && ref != null) {
            card.add(new PamActor(ref)).size(48, 48).row();
        } else {
            Label lbl = new Label(name, skin, "default");
            lbl.setFontScale(0.5f);
            card.add(lbl).width(60).row();
        }
        card.add(new Label(String.valueOf(cost), skin, "secondary"));
        return card;
    }

    // --------------------------------------------------------------- overlays

    private void showStartOverlay() {
        String obj = iAmPlants
            ? "You are the PLANTS!\nDefend your 5 brains for 2 minutes.\nPlace plants to stop the zombies."
            : "You are the ZOMBIES!\nEat all 5 brains before time runs out.\nPlace zombies behind the red line.";
        Uimanager.showOverlay(gameView.getStage(), "I, Zombie - Versus", 480, false, (content, close) -> {
            Label vs = new Label("You vs " + opponentUsername, skin(), "medium");
            vs.setAlignment(Align.center);
            content.add(vs).width(420).padBottom(10).row();
            Label objLbl = new Label(obj, skin(), "default");
            objLbl.setWrap(true); objLbl.setAlignment(Align.center);
            content.add(objLbl).width(420).padBottom(20).row();
            TextButton btn = new TextButton(iAmPlants ? "DEFEND!" : "ATTACK!", skin(), "green");
            btn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    close.run(); started = true;
                    if (!iAmPlants && !netService.firstSnapshotReceived && statusLabel != null)
                        statusLabel.setText("Waiting for the field to sync...");
                }
            });
            content.add(btn).width(240).height(50);
        });
    }

    private void showEndOverlay(boolean iWon, String reason, String winnerName) {
        Uimanager.showOverlay(gameView.getStage(), iWon ? "VICTORY!" : "DEFEAT", 460, false, (content, close) -> {
            Label winner = new Label(iWon ? "You won the match! (+1 minigame win)"
                    : winnerName + " won the match.", skin(), "medium");
            winner.setAlignment(Align.center);
            content.add(winner).width(400).padBottom(10).row();
            Label rl = new Label(translateReason(reason), skin(), "secondary");
            rl.setWrap(true); rl.setAlignment(Align.center);
            content.add(rl).width(400).padBottom(20).row();
            TextButton back = new TextButton("BACK TO MENU", skin(), "green");
            back.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    close.run(); goBackToMenu();
                }
            });
            content.add(back).width(240).height(50);
        });
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(float delta) {
        float d = Math.min(delta, 1 / 30f);
        drainNetworkMessages();
        if (iAmPlants && !ended) {
            if (started) {
                stepSimulation(d);
                if (strategy != null && strategy.getWinner() != null)
                    finishMatch(resolveWinner(), strategy.getReason(), true);
            }
            snapshotTimer += d;
            if (snapshotTimer >= SNAPSHOT_INTERVAL) {
                snapshotTimer = 0f;
                netService.sendSnapshot(strategy, gameData);
            }
        }
        if (!iAmPlants && started && !ended) netService.mirrorDeadReckoning(d, gameData);
        handleTimers(d);
        gameView.render(gameData, d);
    }

    private String resolveWinner() {
        return IZombieVersus.WINNER_ZOMBIES.equals(strategy.getWinner())
                ? zombieUsername() : plantsUsername();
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

    private void handleTimers(float d) {
        netService.tickReactionTimers(d);
        handRefreshTimer += d;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshHandRow();
            refreshStatusBar();
        }
    }

    // ---------------------------------------------------------- network messages

    private void drainNetworkMessages() {
        MultiplayerService mp = MultiplayerService.getInstance();
        Message msg;
        while ((msg = mp.pollGamePush()) != null) {
            if (msg.type == null) continue;
            switch (msg.type) {
                case STATE_UPDATE:
                    if (!iAmPlants) {
                        GameSnapshot snap = msg.payloadAs(GameSnapshot.class);
                        if (snap != null) netService.applySnapshot(snap, gameData);
                    }
                    break;
                case PLACE_ZOMBIE:
                    if (iAmPlants && !ended) {
                        VersusAction a = msg.payloadAs(VersusAction.class);
                        if (a != null && a.zombieType != null) {
                            try { strategy.tryPlaceZombie(ZombieType.valueOf(a.zombieType), a.row, a.col); }
                            catch (Exception ignored) {}
                        }
                    }
                    break;
                case COLLECT_SUN:
                    if (iAmPlants && !ended) {
                        VersusAction a = msg.payloadAs(VersusAction.class);
                        if (a != null) collectZombieSunAt(a.row, a.col);
                    }
                    break;
                case GAME_OVER:
                    GameOverPayload gop = msg.payloadAs(GameOverPayload.class);
                    if (gop != null) finishMatch(gop.winnerUsername, gop.reason, false);
                    break;
                case REACTION:
                    ReactionPayload rp = msg.payloadAs(ReactionPayload.class);
                    if (rp != null && rp.kind != null && rp.value != null)
                        netService.showReactionBubble(rp.kind, rp.value, opponentUsername);
                    break;
                default: break;
            }
        }
    }

    // --------------------------------------------------------------- match state

    private void finishMatch(String winner, String reason, boolean notify) {
        if (ended) return;
        ended = true;
        if (notify && !gameOverSent) { gameOverSent = true; ServerApi.sendGameOver(winner, reason); }
        boolean iWon = myUsername != null && myUsername.equals(winner);
        if (iWon) { Player me = GeneralApp.getCurrentPlayer(); if (me != null) me.increasePassedMinigames(); }
        refreshStatusBar();
        showEndOverlay(iWon, reason, winner);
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

    // -------------------------------------------------------------- status bar refresh

    private void refreshStatusBar() {
        if (timerLabel == null) return;
        float remaining = (iAmPlants && strategy != null)
                ? strategy.getRemainingSeconds() : netService.mirrorRemainingSeconds;
        timerLabel.setText(formatTime(remaining));
        int sun = (iAmPlants && strategy != null) ? strategy.getPlantSun() : netService.mirrorZombieSun;
        sunLabel.setText(iAmPlants ? "Your Sun (Plants): " + sun : "Your Sun (Zombies): " + sun);
        boolean[] brains = (iAmPlants && strategy != null)
                ? strategy.getBrainsEaten() : netService.mirrorBrains;
        for (int i = 0; i < 5; i++)
            if (brainLabels[i] != null) brainLabels[i].setColor(brains[i] ? Color.GRAY : Color.WHITE);
        if (gameView != null) gameView.setBrainRowStates(brains);
        if (!iAmPlants && netService.firstSnapshotReceived && statusLabel != null && started && !ended)
            statusLabel.setText("");
    }

    // ----------------------------------------------------------------- helpers

    private static String formatTime(float s) {
        int t = Math.max(0, (int) Math.ceil(s));
        return (t / 60) + ":" + String.format("%02d", t % 60);
    }
    private String zombieUsername()         { return iAmPlants ? opponentUsername : myUsername; }
    private String plantsUsername()         { return iAmPlants ? myUsername : opponentUsername; }
    private String translateReason(String r) {
        if (r == null) return "";
        if (GameOverPayload.REASON_OPPONENT_LEFT.equals(r)) return "Your opponent disconnected.";
        if (GameOverPayload.REASON_FORFEIT.equals(r))       return "The match ended by forfeit.";
        return r;
    }
    private Skin skin()                     { return Uimanager.getSkin(); }
    private static ClickListener click(Runnable action) {
        return new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { action.run(); }
        };
    }

    // ----------------------------------------------------------------- input

    private class VersusInput extends InputAdapter {
        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (button == Input.Buttons.RIGHT) {
                selectedPlant = null; selectedZombie = null; refreshHandRow(); return true;
            }
            if (button != Input.Buttons.LEFT || !started || ended) return false;
            Vector2 world = gameView.screenToWorld(screenX, screenY);
            int[] tile = gameView.worldToTile(world.x, world.y);
            if (tile == null) { selectedPlant = null; selectedZombie = null; refreshHandRow(); return true; }
            return iAmPlants ? handlePlantPlace(tile[0], tile[1]) : handleZombiePlace(tile[0], tile[1]);
        }

        private boolean handlePlantPlace(int row, int col) {
            if (selectedPlant == null) return collectLocalSunAt(row, col);
            String error = strategy.tryPlacePlant(selectedPlant, row, col);
            if (error == null || error.isEmpty()) selectedPlant = null;
            else gameView.showMessage(error);
            refreshHandRow();
            return true;
        }

        private boolean handleZombiePlace(int row, int col) {
            if (selectedZombie == null) { ServerApi.sendCollectSun(row, col); return true; }
            int cost = IZombie.getZombiePrice(selectedZombie);
            if (netService.mirrorZombieSun < cost) {
                gameView.showMessage("Not enough sun! Requires " + cost); return true;
            }
            if (col < IZombieVersus.ZOMBIE_SPAWN_MIN_COL) {
                gameView.showMessage("Zombies must be placed on or behind column "
                        + IZombieVersus.ZOMBIE_SPAWN_MIN_COL + "!"); return true;
            }
            ServerApi.sendPlaceZombie(selectedZombie.name(), row, col);
            selectedZombie = null; refreshHandRow(); return true;
        }

        private boolean collectLocalSunAt(int row, int col) {
            Tile[][] tiles = gameData.getGamePlay();
            if (tiles == null || row < 0 || row >= tiles.length) return false;
            if (col < 0 || col >= tiles[row].length || tiles[row][col] == null) return false;
            for (Sun sun : new ArrayList<>(tiles[row][col].getSuns())) {
                if (sun.getOwner() == SunOwner.ZOMBIE) continue;
                sun.collect();
                return true;
            }
            return false;
        }
    }

    private void collectZombieSunAt(int row, int col) {
        Tile[][] tiles = gameData.getGamePlay();
        if (tiles == null || row < 0 || row >= tiles.length) return;
        if (col < 0 || col >= tiles[row].length || tiles[row][col] == null) return;
        for (Sun sun : new ArrayList<>(tiles[row][col].getSuns())) {
            if (sun.getOwner() != SunOwner.ZOMBIE) continue;
            sun.collect();
            return;
        }
    }

    // ----------------------------------------------------------------- lifecycle

    @Override public void resize(int w, int h) { if (gameView != null) gameView.resize(w, h); }
    @Override public void pause()  {}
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
    @Override public void dispose() { if (gameView != null) gameView.dispose(); }
}
