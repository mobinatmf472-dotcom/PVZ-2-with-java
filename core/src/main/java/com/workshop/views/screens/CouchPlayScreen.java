package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.models.gameChapters.miniGameChapters.MiniGameManager;
import com.workshop.views.GameView;
import com.workshop.views.TravelLogMenuView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.CouchPlayKeyboardHandler;
import com.workshop.views.inputHandlers.CouchPlayMouseHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiFonts;
import com.workshop.views.ui.PauseMenu;

/**
 * Couch Play - two players on one device.
 *
 * P1 (Mouse)    = plants role    -> CouchPlayMouseHandler -> IZombieVersus.tryPlacePlant
 * P2 (Keyboard) = zombies role   -> CouchPlayKeyboardHandler -> IZombieVersus.tryPlaceZombie
 */
public class CouchPlayScreen implements Screen {

    private static final float HAND_REFRESH = 0.35f;

    private final Main main;
    private final Skin skin = Uimanager.getSkin();

    private CurrentGameData gameData;
    private GameEngine gameEngine;
    private GameView gameView;

    private CouchPlayMouseHandler    mouseHandler;
    private CouchPlayKeyboardHandler keyboardHandler;

    private boolean paused = true;
    private boolean ended  = false;

    private Table p1HandRow;
    private Table p2HandRow;
    private Label p2CursorLabel;
    private Label p1SunLabel;
    private Label p2SunLabel;

    private float refreshTimer = 0f;

    public CouchPlayScreen(Main main) {
        this.main = main;
    }

    // ==================== lifecycle ====================

    @Override
    public void show() {
        String result = MiniGameManager.getInstance().startIZombieVersus();
        System.out.println("CouchPlay init: " + result);

        gameData = CurrentGameData.getCurrentGameData();
        gameView  = new GameView();

        // P1 handler
        mouseHandler    = new CouchPlayMouseHandler(gameView);
        mouseHandler.setOnStateChanged(this::refreshHandRows);

        // P2 handler
        keyboardHandler = new CouchPlayKeyboardHandler(gameView);
        keyboardHandler.setOnStateChanged(this::refreshHandRows);

        // We still need a GameController so GameView internals work (sun collection etc.)
        GameController gc = new GameController();
        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gc.setGameEngine(gameEngine);
        }

        // tile-click adapter: converts screen coords -> row/col -> P1 mouseHandler
        InputAdapter tileAdapter = new InputAdapter() {
            @Override
            public boolean touchDown(int sx, int sy, int ptr, int btn) {
                if (paused || ended) return false;
                if (btn == Input.Buttons.RIGHT) {
                    mouseHandler.selectPlant(null);
                    return true;
                }
                if (btn != Input.Buttons.LEFT) return false;
                Vector2 world = gameView.screenToWorld(sx, sy);
                int[] tile = gameView.worldToTile(world.x, world.y);
                if (tile != null) {
                    // let GameController collect sun / plant food first
                    gc.collectSunAt(tile[0], tile[1]);
                    mouseHandler.onTileClicked(tile[0], tile[1]);
                    return true;
                }
                return false;
            }
        };

        gameView.setPauseClickListener(this::showPause);
        gameView.setToolButtonsVisible(false); // hide normal HUD plant slots
        gameView.setSunCounterVisible(false);  // each player has own sun display
        gameView.setRedLineForced(true);       // always show zombie spawn line
        gameView.setCouchPlayCursors(
            mouseHandler::getSelectedPlant,
            keyboardHandler::getSelectedZombie,
            keyboardHandler::getCursorRow,
            keyboardHandler::getCursorCol);

        InputMultiplexer mx = new InputMultiplexer();
        mx.addProcessor(gameView.getStage()); // stage gets pause button clicks
        mx.addProcessor(tileAdapter);          // P1 board tile clicks
        mx.addProcessor(keyboardHandler);      // P2 keyboard
        Gdx.input.setInputProcessor(mx);
        Uimanager.setCurrentStage(gameView.getStage());

        buildOverlay();
        showStartOverlay();
    }

    // ==================== overlay UI ====================

    private void buildOverlay() {
        Stage stage = gameView.getStage();

        // --- top bar: exit + title ---
        Table topBar = new Table();
        topBar.setFillParent(true);
        topBar.top();
        ImageButton exitBtn = new ImageButton(skin, "previous");
        exitBtn.addListener(new ClickListener() {
            public void clicked(InputEvent e, float x, float y) { showPause(); }
        });
        topBar.add(exitBtn).size(52).left().pad(14);
        topBar.add(new Label("COUCH PLAY", skin, "big_outline")).expandX().center();
        topBar.add().width(52 + 28);
        stage.addActor(topBar);

        // --- bottom bar: P1 left, P2 right ---
        Table bottomBar = new Table();
        bottomBar.setFillParent(true);
        bottomBar.bottom().pad(8);

        // P1 panel
        Table p1Panel = new Table();
        p1Panel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        p1Panel.pad(6);
        Table p1Header = new Table();
        Label p1Title = new Label("P1 Mouse - Plants", skin, "secondary");
        p1Title.setColor(Color.LIME);
        p1Header.add(p1Title).padRight(8);
        p1SunLabel = new Label("Sun: -", skin, "secondary");
        p1SunLabel.setColor(Color.YELLOW);
        p1Header.add(p1SunLabel);
        p1Panel.add(p1Header).padBottom(4).row();
        p1HandRow = new Table();
        p1Panel.add(p1HandRow);
        bottomBar.add(p1Panel).expandX().left();

        // P2 panel
        Table p2Panel = new Table();
        p2Panel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        p2Panel.pad(6);
        Table p2Header = new Table();
        Label p2Title = new Label("P2 Keyboard - Zombies", skin, "secondary");
        p2Title.setColor(Color.SCARLET);
        p2Header.add(p2Title).padRight(8);
        p2SunLabel = new Label("Sun: -", skin, "secondary");
        p2SunLabel.setColor(Color.YELLOW);
        p2Header.add(p2SunLabel);
        p2Panel.add(p2Header).padBottom(4).row();
        p2HandRow = new Table();
        p2Panel.add(p2HandRow).row();
        p2CursorLabel = new Label("", skin, "secondary");
        p2CursorLabel.setFontScale(UiFonts.scale(0.72f));
        p2CursorLabel.setColor(Color.YELLOW);
        p2Panel.add(p2CursorLabel).padTop(2);
        bottomBar.add(p2Panel).expandX().right();

        stage.addActor(bottomBar);
        refreshHandRows();
    }

    private void refreshHandRows() {
        if (p1HandRow == null || p2HandRow == null || gameData == null) return;

        IZombieVersus vs = getVersusStrategy();
        int p1Sun = vs != null ? vs.getPlantSun() : 0;
        int p2Sun = gameData.getSunAmount();

        if (p1SunLabel != null) p1SunLabel.setText("Sun: " + p1Sun);
        if (p2SunLabel != null) p2SunLabel.setText("Sun: " + p2Sun);

        // --- P1 plant cards ---
        p1HandRow.clearChildren();
        for (PlantType type : IZombieVersus.PLANT_HAND) {
            boolean selected = type == mouseHandler.getSelectedPlant();
            boolean afford = p1Sun >= type.getSunCost();
            Table card = new Table();
            card.setBackground(skin.getDrawable(
                    selected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));
            if (!afford) card.setColor(new Color(0.55f, 0.55f, 0.55f, 1f));
            else card.setColor(Color.WHITE);
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(type);
            if (PamAssets.isEnabled() && ref != null) {
                float szP = selected ? 62f : 44f;
                card.add(new PamActor(ref, "idle")).size(szP, szP).row();
            } else {
                Label l = new Label(type.getPlantName(), skin, "default");
                l.setFontScale(UiFonts.scale(0.4f));
                l.setColor(afford ? Color.WHITE : Color.GRAY);
                card.add(l).width(58).row();
            }
            Label priceLabel = new Label(String.valueOf(type.getSunCost()), skin, "secondary");
            priceLabel.setColor(afford ? Color.YELLOW : Color.RED);
            card.add(priceLabel);
            card.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) {
                    if (!paused && !ended) mouseHandler.selectPlant(type);
                }
            });
            p1HandRow.add(card).size(selected ? 82 : 64, selected ? 96 : 74).pad(3);
        }

        // --- P2 zombie cards ---
        p2HandRow.clearChildren();
        for (int i = 0; i < IZombieVersus.ZOMBIE_HAND.size(); i++) {
            ZombieType type = IZombieVersus.ZOMBIE_HAND.get(i);
            boolean selected = type == keyboardHandler.getSelectedZombie();
            int price = IZombie.getZombiePrice(type);
            boolean afford = p2Sun >= price;
            Table card = new Table();
            card.setBackground(skin.getDrawable(
                    selected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));
            if (!afford) card.setColor(new Color(0.55f, 0.55f, 0.55f, 1f));
            else card.setColor(Color.WHITE);
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(type);
            if (PamAssets.isEnabled() && ref != null) {
                float szZ = selected ? 62f : 44f;
                card.add(new PamActor(ref, "idle")).size(szZ, szZ).row();
            } else {
                Label l = new Label(type.name(), skin, "default");
                l.setFontScale(UiFonts.scale(0.4f));
                l.setColor(afford ? Color.WHITE : Color.GRAY);
                card.add(l).width(64).row();
            }
            Table info = new Table();
            Label keyHint = new Label("[" + (i + 1) + "]", skin, "secondary");
            keyHint.setFontScale(UiFonts.scale(0.62f));
            keyHint.setColor(Color.YELLOW);
            info.add(keyHint).padRight(2);
            Label priceLabel = new Label(String.valueOf(price), skin, "secondary");
            priceLabel.setColor(afford ? Color.YELLOW : Color.RED);
            info.add(priceLabel);
            card.add(info);
            p2HandRow.add(card).size(selected ? 86 : 68, selected ? 98 : 76).pad(3);
        }

        // P2 cursor label
        if (p2CursorLabel != null) {
            ZombieType sel = keyboardHandler.getSelectedZombie();
            String selText = sel != null ? sel.name() + " -> Space" : "press 1-5";
            p2CursorLabel.setText("Cursor R" + (keyboardHandler.getCursorRow()+1)
                    + " C" + (keyboardHandler.getCursorCol()+1) + "  " + selText);
        }
    }

    // ==================== overlays ====================

    private void showStartOverlay() {
        paused = true;
        Uimanager.showOverlay(gameView.getStage(), "Couch Play - 2 Player", 500, false, (content, close) -> {
            Label header = new Label("Two Players - One Device", skin, "medium");
            header.setAlignment(Align.center);
            content.add(header).padBottom(14).row();

            String rules =
                "P1 (Mouse) = Plants\n"
              + "  Click a plant card (bottom-left), then click the board to plant.\n"
              + "  Right-click to cancel selection.\n\n"
              + "P2 (Keyboard) = Zombies\n"
              + "  1-5: select zombie | W/S: move row | A/D: move column\n"
              + "  Space/Enter: place zombie | Esc/Q: cancel\n\n"
              + "Zombies win: eat all 5 brains.\n"
              + "Plants win: survive 2 minutes.";
            Label rulesLabel = new Label(rules, skin, "default");
            rulesLabel.setWrap(true);
            rulesLabel.setAlignment(Align.left);
            content.add(rulesLabel).width(440).padBottom(22).row();

            TextButton startBtn = new TextButton("START!", skin, "green");
            startBtn.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) { close.run(); paused = false; }
            });
            content.add(startBtn).width(200).height(50);
        });
    }

    private void showPause() {
        if (ended) return;
        paused = true;
        PauseMenu.show(gameView.getStage(),
                "Couch Play",
                () -> paused = false,
                this::restart,
                this::exit);
    }

    private void showEndOverlay(boolean zombiesWon) {
        if (ended) return;
        ended = true;
        paused = true;
        String title = zombiesWon ? "ZOMBIES WIN!" : "PLANTS WIN!";
        String body  = zombiesWon ? "P2 ate all the brains!" : "P1 survived the zombie horde!";
        Uimanager.showOverlay(gameView.getStage(), title, 360, false, (content, close) -> {
            Label l = new Label(body, skin, "medium");
            l.setAlignment(Align.center);
            content.add(l).padBottom(20).row();
            TextButton retryBtn = new TextButton("PLAY AGAIN", skin, "green");
            retryBtn.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) { close.run(); restart(); }
            });
            content.add(retryBtn).width(200).height(46).padBottom(10).row();
            TextButton menuBtn = new TextButton("MAIN MENU", skin, "brown");
            menuBtn.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) { close.run(); }
            });
            content.add(menuBtn).width(200).height(46);
        });
    }

    private void restart() { Uimanager.setScreen(new CouchPlayScreen(main)); }
    private void exit()    { Uimanager.setScreen(new TravelLogMenuView()); }

    // ==================== render ====================

    @Override
    public void render(float delta) {
        float clamped  = Math.min(delta, 1f / 30f);
        float gameDelta = (paused || ended) ? 0f : clamped;

        if (gameEngine != null && !paused && !ended) {
            String msg = gameEngine.update(gameDelta);
            if (msg != null && !msg.isEmpty()) {
                gameView.showMessage(msg);
                String lower = msg.toLowerCase();
                if (lower.contains("you won") || lower.contains("plants win")) {
                    showEndOverlay(false);
                } else if (lower.contains("you lose") || lower.contains("zombies win")) {
                    showEndOverlay(true);
                }
            }
            // check IZombieVersus winner directly
            IZombieVersus vs = getVersusStrategy();
            if (vs != null) {
                String winner = vs.getWinner();
                if (winner != null && !ended) {
                    showEndOverlay(IZombieVersus.WINNER_ZOMBIES.equals(winner));
                }
            }
        }

        if (paused || ended) gameView.getStage().act(clamped);

        refreshTimer += gameDelta;
        if (refreshTimer >= HAND_REFRESH) {
            refreshTimer = 0f;
            refreshHandRows();
        }

        gameView.render(gameData, gameDelta);
    }

    private IZombieVersus getVersusStrategy() {
        if (gameData == null || gameData.getCurrGame() == null) return null;
        if (gameData.getCurrGame().getGameStrategy() instanceof IZombieVersus vs) return vs;
        return null;
    }

    @Override public void resize(int w, int h) { if (gameView != null) gameView.resize(w, h); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide()   { Gdx.input.setInputProcessor(null); }
    @Override public void dispose() { if (gameView != null) gameView.dispose(); }
}
