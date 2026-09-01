package com.workshop.views;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.ui.CurrencyBox;
import com.workshop.views.ui.UiFonts;
import pvz.skin.PvzSkin;

public class Uimanager {
    private static Main main;
    private static Skin skin;
    private static Stage currentStage;

    public static void setCurrentStage(Stage stage) {
        currentStage = stage;
    }

    public static Stage getCurrentStage() {
        return currentStage;
    }

    public static void init(Main main) {
        Uimanager.main = main;
        if (skin == null) {
            skin = buildSkin();
            UiFonts.apply(skin);
        }
    }

    public static Skin getSkin() {
        if (skin == null) {
            skin = buildSkin();
            UiFonts.apply(skin);
        }
        return skin;
    }

    public static void setScreen(Screen screen) {
        if (main == null) {
            throw new IllegalStateException("Uimanager.init(Main) must be called before setScreen(...)");
        }
        AudioManager.playMenuMusic();
        main.setScreen(screen);
    }

    public static Table buildTopBar(Runnable onChanged) {
        Skin skin = getSkin();
        Table bar = new Table();
        bar.left();
        Table walletHolder = new Table();

        Runnable refresh = () -> {
            Player current = GeneralApp.getCurrentPlayer();
            walletHolder.clearChildren();
            walletHolder.add(CurrencyBox.wallet(skin,
                current != null ? current.getDiamonds() : 0,
                current != null ? current.getCoins() : 0,
                () -> setScreen(new ShopMenuView())));
        };
        refresh.run();

        bar.add(walletHolder).padRight(16);

        Player player = GeneralApp.getCurrentPlayer();
        boolean debugOn = player != null && player.getRamApp() != null && player.getRamApp().isDebugMode();
        if (debugOn) {
            TextButton addCoins = new TextButton("+100 Coins", skin, "green_small");
            addCoins.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player currentPlayer = GeneralApp.getCurrentPlayer();
                    if (currentPlayer != null) currentPlayer.setCoins(currentPlayer.getCoins() + 100);
                    refresh.run();
                    if (onChanged != null) onChanged.run();
                }
            });
            TextButton addDiamonds = new TextButton("+10 Gems", skin, "green_small");
            addDiamonds.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player currentPlayer = GeneralApp.getCurrentPlayer();
                    if (currentPlayer != null) currentPlayer.setDiamonds(currentPlayer.getDiamonds() + 10);
                    refresh.run();
                    if (onChanged != null) onChanged.run();
                }
            });
            bar.add(addCoins).padRight(10);
            bar.add(addDiamonds);
        }

        return bar;
    }

    public static void showToast(Stage stage, String message, boolean isError) {
        setCurrentStage(stage);
        Skin skin = getSkin();
        Label label = new Label(message, skin, "default");
        label.setColor(isError ? Color.SCARLET : Color.WHITE);
        label.setAlignment(Align.center);
        label.setWrap(true);

        Table container = new Table();
        container.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        container.add(label).width(Math.min(500, stage.getViewport().getWorldWidth() - 40)).pad(16);
        container.pack();
        container.setPosition(
            (stage.getViewport().getWorldWidth() - container.getWidth()) / 2f,
            stage.getViewport().getWorldHeight() * 0.78f
        );

        stage.addActor(container);
        container.addAction(Actions.sequence(
            Actions.delay(2.2f),
            Actions.fadeOut(0.6f),
            Actions.removeActor()
        ));
    }

    public static com.badlogic.gdx.scenes.scene2d.utils.Drawable dim() {
        return solid(new Color(0f, 0f, 0f, 0.55f));
    }

    public interface OverlayContent {
        void build(Table content, Runnable close);
    }

    public static void showOverlay(Stage stage, String title, float width, OverlayContent contentBuilder) {
        showOverlay(stage, title, width, true, contentBuilder);
    }

    public static void showOverlay(
        Stage stage, String title, float width,
        boolean dismissible, OverlayContent contentBuilder) {

        setCurrentStage(stage);
        Skin skin = getSkin();

        Table[] base = setupOverlayBase(stage, width, skin);
        Table dimTable = base[0];
        Table wrapper = base[1];
        Table panel = base[2];

        Runnable close = () -> {
            dimTable.remove();
            wrapper.remove();
        };

        if (title != null && !title.isEmpty()) {
            buildOverlayHeader(skin, panel, title, dismissible, close);
        }

        Table content = new Table();
        panel.add(content).row();
        contentBuilder.build(content, close);

        if (dismissible) {
            dimTable.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                }
            });
        }
    }

    private static Table[] setupOverlayBase(Stage stage, float width, Skin skin) {
        Table dimTable = new Table();
        dimTable.setFillParent(true);
        dimTable.setBackground(dim());
        stage.addActor(dimTable);

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        panel.pad(20);

        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.add(panel).width(width);
        stage.addActor(wrapper);

        return new Table[]{dimTable, wrapper, panel};
    }

    private static void buildOverlayHeader(Skin skin, Table panel, String title,
                                           boolean dismissible, Runnable close) {
        Table header = new Table();
        Label titleLabel = new Label(title, skin, "big");
        header.add(titleLabel).expandX().center();
        if (dismissible) {
            ImageButton closeBtn = new ImageButton(skin, "generic_close");
            closeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                }
            });
            header.add(closeBtn).size(36).right();
        }
        panel.add(header).fillX().padBottom(16).row();
    }

    public static TextButton toggleButton(
        String label, boolean initial,
        java.util.function.Consumer<Boolean> onChange) {

        Skin skin = getSkin();
        boolean[] state = {initial};
        TextButton button = new TextButton(label + (state[0] ? ": ON" : ": OFF"),
            skin, state[0] ? "green" : "brown");
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                state[0] = !state[0];
                button.setText(label + (state[0] ? ": ON" : ": OFF"));
                button.setStyle(skin.get(state[0] ? "green" : "brown", TextButton.TextButtonStyle.class));
                onChange.accept(state[0]);
            }
        });
        return button;
    }

    private static TextureRegionDrawable solid(Color color) {
        Pixmap pixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        TextureRegionDrawable drawable = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.dispose();
        return drawable;
    }

    public static void dispose() {
        if (skin != null) {
            skin.dispose();
            skin = null;
        }
    }

    private static Skin buildSkin() {
        Skin skin1 = PvzSkin.get();
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bgPixmap.setColor(Color.DARK_GRAY);
        bgPixmap.fill();
        TextureRegionDrawable bgDrawable = new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));

        Pixmap listBgPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        listBgPixmap.setColor(Color.GRAY);
        listBgPixmap.fill();
        TextureRegionDrawable listBgDrawable = new TextureRegionDrawable(new TextureRegion(new Texture(listBgPixmap)));
        Pixmap selectionPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        selectionPixmap.setColor(Color.LIGHT_GRAY);
        selectionPixmap.fill();
        TextureRegionDrawable selectionDrawable = new TextureRegionDrawable(
            new TextureRegion(new Texture(selectionPixmap)));
        bgPixmap.dispose();
        listBgPixmap.dispose();
        selectionPixmap.dispose();
        List.ListStyle listStyle = new List.ListStyle();
        listStyle.font = skin1.getFont("ASHLEYSCRIPTMTSTD");
        listStyle.fontColorSelected = Color.WHITE;
        listStyle.fontColorUnselected = Color.LIME;
        listStyle.background = listBgDrawable;
        listStyle.selection = selectionDrawable;
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.background = listBgDrawable;
        SelectBox.SelectBoxStyle selectBoxStyle = new SelectBox.SelectBoxStyle();
        selectBoxStyle.font = skin1.getFont("ASHLEYSCRIPTMTSTD");
        selectBoxStyle.fontColor = Color.WHITE;
        selectBoxStyle.background = bgDrawable;
        selectBoxStyle.scrollStyle = scrollStyle;
        selectBoxStyle.listStyle = listStyle;

        skin1.add("default", selectBoxStyle);
        return skin1;
    }

    public static Main getMain() {
        return main;
    }
}
