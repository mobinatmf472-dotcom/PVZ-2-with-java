package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.bowlingWallNut.BigWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.miniGames.WallNutBowling;
import com.workshop.views.GameChapterMenuView;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.List;

/**
 * ‫نسخه‌ی «Wall-nut Bowling» از صفحه‌ی گیم‌پلی اصلی — دقیقاً همون GameScreen/GameView/GameHud/‬
 * ‫GameInputHandler تیمی. مکانیزم خاص خودش (پرتاب گردو از نوار نقاله) از قبل تو GameInputHandler‬
 * ‫(حالت CONVEYOR_ITEM) و GameController (plantBowlingWallNut) پیاده‌سازی شده بود؛ اینجا فقط‬
 * ‫آیکون واقعی گردو رو جایگزین متن ساده کردم (چون asset اختصاصی «گردوی بولینگ» تو بازی وجود‬
 * ‫نداره - خودِ بازی اصلی هم همون اسپرایت WALL_NUT/TALL_NUT معمولی رو غلت می‌ده) + یکدست‌سازی با‬
 * ‫بقیه‌ی صفحات مینی‌گیم (دکمه‌ی خروج با آیکون واقعی، رفع باگ تکرار پیش‌روی زمان).‬
 */
public class WallNutBowlingScreen implements Screen {

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table conveyorBeltTable;
    private float conveyorRefreshTimer = 0f;
    private Skin skin;

    public WallNutBowlingScreen() {
    }

    @Override
    public void show() {
        gameData = CurrentGameData.getCurrentGameData();
        gameController = new GameController();
        gameView = new GameView();

        inputHandler = new GameInputHandler(gameController, gameView);
        gameView.setInputHandler(inputHandler);

        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gameController.setGameEngine(gameEngine);
        }

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);

        skin = Uimanager.getSkin();

        addExitButton();
        addConveyorBelt();
    }

    // ---------------- دکمه‌ی خروج + عنوان بازی (یکدست با بقیه‌ی صفحات مینی‌گیم) ----------------
    private void addExitButton() {
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println(gameController.exitGameMenu());
                Uimanager.setScreen(new GameChapterMenuView());
            }
        });
        Table headerRow = new Table();
        headerRow.add(exitButton).size(56).left().pad(16);
        headerRow.add(new Label("WALL-NUT BOWLING", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32);
        wrapper.add(headerRow).fillX();
        gameView.getStage().addActor(wrapper);
    }

    // ---------------- نوار نقاله (پایین صفحه) ----------------
    private void addConveyorBelt() {
        conveyorBeltTable = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom().padBottom(15);
        wrapper.add(conveyorBeltTable);
        gameView.getStage().addActor(wrapper);
        refreshConveyorBelt();
    }

    private void refreshConveyorBelt() {
        conveyorBeltTable.clearChildren();
        if (gameData == null || gameData.getCurrGame() == null) return;
        if (!(gameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) return;

        WallNutBowling strategy = (WallNutBowling) gameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (conveyorBelt.isEmpty()) {
            conveyorBeltTable.add(new Label("Conveyor belt is empty!", skin, "secondary")).pad(10);
            return;
        }

        for (int i = 0; i < conveyorBelt.size(); i++) {
            final int index = i;
            BowlingWallNut nut = conveyorBelt.get(i);
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.CONVEYOR_ITEM
                    && inputHandler.getSelectedConveyorIndex() == index;

            Table card = new Table();
            card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));

            // نوع دقیق گردو رو به نزدیک‌ترین گیاه واقعی نگاشت می‌کنیم (چون asset اختصاصی نداره):
            // معمولی -> Wall-nut، بزرگ -> Tall-nut (بلندتر/بادوام‌تره، تصویری بزرگ‌تر می‌ده)،
            // منفجرشونده -> Wall-nut با رنگ قرمز/نارنجی برای تمایز بصری
            PlantType visualType = nut instanceof BigWallNut ? PlantType.TALL_NUT : PlantType.WALL_NUT;
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(visualType);
            if (PamAssets.isEnabled() && ref != null) {
                PamActor actor = new PamActor(ref.path, ref.clip);
                if (nut instanceof ExplotionalWallNut) {
                    card.setColor(new com.badlogic.gdx.graphics.Color(1f, 0.55f, 0.35f, 1f));
                }
                card.add(actor).size(nut instanceof BigWallNut ? 60 : 48,
                                      nut instanceof BigWallNut ? 60 : 48).row();
            } else {
                Label l = new Label(nut.getClass().getSimpleName().replace("Bowling", ""), skin, "default");
                l.setFontScale(0.55f);
                card.add(l).width(80).row();
            }

            if (nut instanceof ExplotionalWallNut) {
                card.add(new Label("BOOM!", skin, "secondary")).padTop(2);
            } else if (nut instanceof BigWallNut) {
                card.add(new Label("BIG", skin, "secondary")).padTop(2);
            }

            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    inputHandler.selectConveyorItem(index);
                    refreshConveyorBelt();
                }
            });
            conveyorBeltTable.add(card).pad(5).width(90).height(100);
        }
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        if (gameEngine != null) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.trim().isEmpty()) {
                gameView.showMessage(frameMessages.trim());
            }
        }

        // نکته: پیش‌بردن elapsedTime و پاک‌سازی موجودیت‌های مرده الان داخل GameEngine.update
        // انجام می‌شه؛ اگه اینجا دوباره انجامش بدیم بازی دو برابر سرعت می‌گیره (باگی که تو
        // GameScreen اصلی هم بود و رفع شد).

        conveyorRefreshTimer += clampedDelta;
        if (conveyorRefreshTimer >= 0.5f) {
            refreshConveyorBelt();
            conveyorRefreshTimer = 0f;
        }

        gameView.render(gameData, clampedDelta);
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) gameView.dispose();
    }
}
