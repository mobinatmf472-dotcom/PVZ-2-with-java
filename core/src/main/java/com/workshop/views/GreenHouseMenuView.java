package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.GreenHouseController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Pot;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی گلخانه با طراحیِ باغِ زنِ PvZ2: هر خانه یک گلدانِ تصویری،‬
 * ‫زیرِ پایِ خاکی، هاله‌ی آماده‌بودن، قفلِ گلدانِ بازنشده و تایمرِ روی نوار.‬
 *
 * <p>‫تصویرِ گلدان از فایلِ pot.png خوانده می‌شود و بقیه‌ی تصویرها از‬
 * {@code ATLASIMAGE_ATLAS_ZENGARDENGROUP_768_00} ‫و اطلس‌های عمومی.‬</p>
 */
public class GreenHouseMenuView implements Screen {

    /** ‫اطلسِ باغِ زن (گلدان، آب، جوانه، قفل).‬ */
    private static final String ZEN = "zengarden";
    private static final String LOD = "ui_lod_768";

    private static final float CELL_W = 168f;
    private static final float CELL_H = 216f;
    /** ‫اندازهٔ نمایشِ خودِ گیاه — بدونِ مربعِ پس‌زمینه.‬ */
    private static final float PLANT_SIZE = 112f;

    /** ‫تکسچرِ گلدانِ سفارشی (یک‌بار لود می‌شود).‬ */
    private static Texture potTexture;
    private static boolean potLoadTried;

    private final Stage stage;
    private final Skin skin;

    public GreenHouseMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        new GreenHouseController();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    // --------------------------------------------------------------- structure

    private void rebuild() {
        stage.clear();

        Table background = new Table();
        background.setFillParent(true);
        background.setTouchable(Touchable.disabled);
        Drawable backdrop = firstDrawable(new String[] {"lod_bg", "lod_summernights_bg"}, LOD);
        if (backdrop == null) backdrop = skinDrawable("image_ui_dialog_asset_inner_bkgd_10");
        if (backdrop != null) background.setBackground(backdrop);
        stage.addActor(background);

        Image glow = uiImage(ZEN, "boostGlow");
        if (glow != null) {
            glow.setScaling(Scaling.fit);
            glow.setColor(1f, 1f, 1f, 0.25f);
            glow.setTouchable(Touchable.disabled);
            Table glowHolder = new Table();
            glowHolder.setFillParent(true);
            glowHolder.setTouchable(Touchable.disabled);
            glowHolder.add(glow).size(820f, 820f);
            stage.addActor(glowHolder);
        }

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        root.add(buildHeader()).growX().padTop(10f).padLeft(14f).padRight(14f).row();

        Label title = new Label("GREEN HOUSE", skin, "big_outline");
        title.setFontScale(UiFonts.scale(0.8f));
        root.add(title).padTop(2f).row();

        Label subtitle = new Label("Water your sprouts and collect grown plants", skin, "secondary");
        subtitle.setFontScale(UiFonts.scale(0.9f));
        root.add(subtitle).padBottom(8f).row();

        Table grid = new Table();
        // ‫کنترلر: y از ۱ تا ۴ و x از ۱ تا ۵.‬
        for (int y = 1; y <= 4; y++) {
            for (int x = 1; x <= 5; x++) {
                grid.add(new PotWidget(x, y, skin)).size(CELL_W, CELL_H).pad(4f);
            }
            grid.row();
        }

        ScrollPane scroll = new ScrollPane(grid, skin);
        scroll.setFadeScrollBars(false);
        scroll.setOverscroll(false, false);
        root.add(scroll).grow().padLeft(14f).padRight(14f).padBottom(6f).row();

        root.add(buildFooter()).growX().padBottom(8f).padLeft(14f).padRight(14f);
    }

    /** ‫نوارِ بالا: بازگشت و کیفِ پول.‬ */
    private Table buildHeader() {
        Table header = new Table();

        Runnable back = new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new MainMenuView());
            }
        };
        Actor backButton = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                "buttons_hud_back_normal", "buttons_hud_back_selected", back);
        if (backButton == null) {
            backButton = UiButton.imageButton(UiAssets.ALMANAC,
                    "buttons_hud_back_normal", "buttons_hud_back_selected", back);
        }
        if (backButton == null) {
            TextButton fallback = new TextButton("BACK", skin, "brown");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(clickHandler(back));
            backButton = fallback;
        }
        header.add(backButton).size(60f, 58f).left();

        header.add(new Actor()).expandX();

        Table wallet = new Table();
        Player player = GeneralApp.getCurrentPlayer();
        wallet.add(counter("coin", player == null ? 0 : player.getCoins())).padRight(10f);
        wallet.add(counter("gem", player == null ? 0 : player.getDiamonds()));
        header.add(wallet).right();
        return header;
    }

    /** ‫شمارنده‌ی سکه/جواهر.‬ */
    private Table counter(String iconName, int amount) {
        Table pill = new Table();
        Drawable frame = firstDrawable(new String[] {"button_generic_currency_normal", "finish_timer_background"}, null);
        if (frame != null) pill.setBackground(frame);

        Image icon = uiImage(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            pill.add(icon).size(30f, 28f).padLeft(8f).padRight(4f);
        }
        Label value = new Label(String.valueOf(amount), skin, "medium_outline");
        value.setFontScale(UiFonts.scale(0.42f));
        pill.add(value).padRight(12f).padLeft(icon == null ? 12f : 0f);
        return pill;
    }

    /** ‫پایینِ صفحه: دکمه‌ی فروشگاه و نوارِ دیباگ.‬ */
    private Table buildFooter() {
        Table footer = new Table();

        Runnable toShop = new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new ShopMenuView());
            }
        };
        Actor shopButton = UiButton.textButton(skin, "ui_store_768",
                "brandconnectbutton_golden", "brandconnectbutton_golden_down",
                "GO TO SHOP", "medium_outline", 0.32f, "brown", toShop);
        footer.add(shopButton).size(210f, 60f).left();
        // ‫نوارِ Coins:/Gems: پایین حذف شد؛ همان موجودیِ بالایِ صفحه کافی است.‬
        footer.add().expandX();
        return footer;
    }

    // ------------------------------------------------------------------ widget

    /**
     * ‫ویجتِ هر گلدان که وضعیتِ خودش را هر فریم به‌روز می‌کند (تایمرِ رشد).‬
     */
    private class PotWidget extends Table {
        private final int xPos;
        private final int yPos;
        private final Label statusLabel;
        private final Actor actionButton;
        private final Label actionLabel;
        private final Table plantSlot;
        private final Image lockIcon;
        private final Image readyGlow;
        private final Image waterHint;
        private String currentPlantShown;
        private String currentAction = "";

        PotWidget(int x, int y, Skin skin) {
            this.xPos = x;
            this.yPos = y;

            // ‫بدونِ هیچ پس‌زمینه‌ای؛ فقط گلدان و گیاه دیده می‌شوند.‬

            Label coords = new Label("(" + x + "," + y + ")", skin, "secondary");
            coords.setColor(new Color(1f, 1f, 1f, 0.7f));
            coords.setFontScale(UiFonts.scale(0.7f));
            add(coords).padTop(4f).row();

            // ‫لایه‌های گلدان: هاله ← گلدان ← گیاه ← قفل/آب.‬
            Stack potStack = new Stack();

            readyGlow = uiImage(ZEN, "highlight_217x217");
            if (readyGlow != null) {
                readyGlow.setScaling(Scaling.fit);
                readyGlow.setColor(1f, 0.95f, 0.6f, 0.75f);
                readyGlow.setVisible(false);
                potStack.add(readyGlow);
            }

            Image pot = potImage();
            if (pot != null) {
                pot.setScaling(Scaling.fit);
                Table potHolder = new Table();
                potHolder.add(pot).size(120f, 108f).expand().bottom();
                potStack.add(potHolder);
            }

            plantSlot = new Table();
            Table plantHolder = new Table();
            plantHolder.add(plantSlot).size(PLANT_SIZE, PLANT_SIZE).expand().bottom().padBottom(34f);
            potStack.add(plantHolder);

            lockIcon = uiImage(ZEN, "locked_pot_icon");
            if (lockIcon != null) {
                lockIcon.setScaling(Scaling.fit);
                lockIcon.setVisible(false);
                Table lockHolder = new Table();
                lockHolder.add(lockIcon).size(52f, 60f).expand().center();
                potStack.add(lockHolder);
            }

            waterHint = uiImage(ZEN, "readytowater");
            if (waterHint != null) {
                waterHint.setScaling(Scaling.fit);
                waterHint.setVisible(false);
                Table hintHolder = new Table();
                hintHolder.add(waterHint).size(46f, 46f).expand().top().right().pad(2f);
                potStack.add(hintHolder);
            }

            add(potStack).size(158f, 132f).row();

            // ‫تایمر/وضعیت روی نوارِ پس‌زمینه.‬
            Stack statusRow = new Stack();
            Image statusBg = uiImage(ZEN, "finish_timer_background");
            if (statusBg != null) {
                statusBg.setScaling(Scaling.stretch);
                statusRow.add(statusBg);
            }
            statusLabel = new Label("Checking...", skin, "medium_outline");
            statusLabel.setAlignment(Align.center);
            statusLabel.setWrap(true);
            statusLabel.setFontScale(UiFonts.scale(0.26f));
            Table statusHolder = new Table();
            statusHolder.add(statusLabel).width(CELL_W - 34f).expand().center();
            statusRow.add(statusHolder);
            add(statusRow).width(CELL_W - 18f).height(38f).padTop(2f).row();

            // ‫دکمه‌ی عملیات با اسپرایتِ باغِ زن.‬
            Runnable action = new Runnable() {
                @Override
                public void run() {
                    handleAction();
                }
            };
            actionButton = UiButton.textButton(skin, ZEN,
                    "button_unlock_active", "button_unlock_inactive",
                    "", "medium_outline", 0.26f, "green", action);
            actionLabel = findLabel(actionButton);
            if (actionLabel == null && actionButton instanceof TextButton) {
                ((TextButton) actionButton).getLabel().setFontScale(UiFonts.scale(0.3f));
            }
            add(actionButton).width(CELL_W - 40f).height(40f).padTop(2f).padBottom(6f);
        }

        /** ‫لی��لِ داخلِ دکمه تا متنش را بتوانیم عوض کنیم.‬ */
        private Label findLabel(Actor actor) {
            if (actor instanceof Label) return (Label) actor;
            if (actor instanceof Group) {
                for (Actor child : ((Group) actor).getChildren()) {
                    Label found = findLabel(child);
                    if (found != null) return found;
                }
            }
            return null;
        }

        private void setActionText(String text) {
            if (text.equals(currentAction)) return;
            currentAction = text;
            if (actionLabel != null) actionLabel.setText(text);
            else if (actionButton instanceof TextButton) ((TextButton) actionButton).setText(text);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            updatePotUI();
        }

        private void updatePotUI() {
            int index = (yPos - 1) * 5 + (xPos - 1);
            if (index >= GreenHouseController.pots.size()) return;
            Pot pot = GreenHouseController.pots.get(index);

            if (!pot.isActive()) {
                statusLabel.setText("LOCKED");
                statusLabel.setColor(Color.SALMON);
                actionButton.setVisible(false);
                if (lockIcon != null) lockIcon.setVisible(true);
                if (readyGlow != null) readyGlow.setVisible(false);
                if (waterHint != null) waterHint.setVisible(false);
                updatePlantSlot(null);
                return;
            }

            if (lockIcon != null) lockIcon.setVisible(false);
            actionButton.setVisible(true);

            if (pot.getPlantName() == null) {
                statusLabel.setText("EMPTY");
                statusLabel.setColor(Color.WHITE);
                setActionText("PLANT");
                if (readyGlow != null) readyGlow.setVisible(false);
                if (waterHint != null) waterHint.setVisible(true);
                updatePlantSlot(null);
                return;
            }

            updatePlantSlot(pot.getPlantName());
            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            long totalPeriod = pot.getPlantName().equalsIgnoreCase("Marigold") ? 7200 : 28800;
            long secondsLeft = totalPeriod - (currentTimeSeconds - pot.getLastTakeIn());

            if (secondsLeft <= 0) {
                statusLabel.setText(pot.getPlantName() + " READY!");
                statusLabel.setColor(Color.GOLD);
                setActionText("COLLECT");
                if (readyGlow != null) readyGlow.setVisible(true);
                if (waterHint != null) waterHint.setVisible(false);
            } else {
                long hours = secondsLeft / 3600;
                long minutes = (secondsLeft % 3600) / 60;
                long seconds = secondsLeft % 60;
                statusLabel.setText(pot.getPlantName() + " "
                        + String.format("%02d:%02d:%02d", hours, minutes, seconds));
                statusLabel.setColor(Color.SKY);
                setActionText("GROW (GEM)");
                if (readyGlow != null) readyGlow.setVisible(false);
                if (waterHint != null) waterHint.setVisible(false);
            }
        }

        private void updatePlantSlot(String plantName) {
            if (java.util.Objects.equals(plantName, currentPlantShown)) return;
            currentPlantShown = plantName;
            plantSlot.clearChildren();

            if (plantName == null) {
                // ‫گلدانِ خالی: یک جوانه‌ی کوچک.‬
                Image sprout = uiImage(ZEN, "sprout_39x25");
                if (sprout == null) sprout = uiImage(ZEN, "sprout_23x47");
                if (sprout != null) {
                    sprout.setScaling(Scaling.fit);
                    sprout.setColor(1f, 1f, 1f, 0.85f);
                    plantSlot.add(sprout).size(56f, 48f).expand().bottom();
                }
                return;
            }

            if (!PamAssets.isEnabled()) return;
            PlantType type = PlantType.fromString(plantName);
            if (type == null) return;
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(type);
            if (ref == null) return;
            PamActor plant = new PamActor(ref.path, ref.clip);
            plantSlot.add(plant).size(PLANT_SIZE, PLANT_SIZE).expand().bottom();
        }

        private void handleAction() {
            String resultMessage = "";
            if ("PLANT".equals(currentAction)) {
                resultMessage = GreenHouseController.doThePlant(xPos, yPos);
            } else if ("COLLECT".equals(currentAction)) {
                resultMessage = GreenHouseController.collect(xPos, yPos);
            } else if ("GROW (GEM)".equals(currentAction)) {
                resultMessage = GreenHouseController.grow(xPos, yPos);
            }
            Uimanager.showToast(stage, resultMessage, resultMessage.toLowerCase().contains("error"));
        }
    }

    // -------------------------------------------------------------- asset utils

    /**
     * ‫تصویرِ گلدانِ سفارشی (pot.png). مسیرهای مختلف امتحان می‌شوند تا‬
     * ‫فرقی نکند فایل را کجای پوشه‌ی assets گذاشته باشی؛ اگر نبود،‬
     * ‫به اسپرایتِ خودِ بازی برمی‌گردد.‬
     */
    private Image potImage() {
        TextureRegion custom = potRegion();
        if (custom != null) return new Image(custom);
        // ‫اگر تصویرِ گلدان پیدا نشد، سراغِ گلدان‌هایِ خودِ باغِ زن می‌رویم — دیگر مربعِ قهوه‌ای نه.‬
        return firstImage(new String[] {
                "Zen_Pot_Water_160x97", "Growing_Plant_Slot_184x161",
                "Growing_Plant_Slot_122x161", "Growing_Plant_Slot_176x106"}, ZEN);
    }

    /** ‫جستجویِ عمیقِ pot.png در پوشه‌هایِ معمولیِ پروژه.‬ */
    private static Texture scanForPot() {
        String[] bases = {".", "assets", "assets/assets", "core/assets", "lwjgl3", "lwjgl3/assets", ".."};
        for (String base : bases) {
            try {
                java.io.File dir = new java.io.File(base);
                if (!dir.isDirectory()) continue;
                java.io.File found = findPotFile(dir, 0);
                if (found != null) {
                    Texture texture = new Texture(Gdx.files.absolute(found.getAbsolutePath()));
                    texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                    System.out.println("GreenHouse: pot art found by scan at " + found.getAbsolutePath());
                    return texture;
                }
            } catch (Exception ignored) {
                // ‫این مسیر جواب نداد؛ بعدی.‬
            }
        }
        return null;
    }

    private static java.io.File findPotFile(java.io.File dir, int depth) {
        if (depth > 2) return null;
        java.io.File direct = new java.io.File(dir, "pot.png");
        if (direct.isFile()) return direct;
        java.io.File[] children = dir.listFiles();
        if (children == null) return null;
        for (java.io.File child : children) {
            if (!child.isDirectory()) continue;
            String name = child.getName();
            if (name.startsWith(".") || name.equals("build") || name.equals("gradle")) continue;
            java.io.File found = findPotFile(child, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static TextureRegion potRegion() {
        if (potTexture == null && !potLoadTried) {
            potLoadTried = true;
            String configured = System.getProperty("pvz.pot", "").trim();
            String[] candidates = {
                configured,
                "pot.png", "ui/pot.png", "images/pot.png",
                "assets/pot.png", "assets/ui/pot.png", "assets/images/pot.png",
                "assets/assets/pot.png", "assets/assets/ui/pot.png",
                "assets/Exports/pot.png", "assets/assets/Exports/pot.png",
                "Exports/pot.png",
                "core/assets/pot.png", "core/assets/ui/pot.png",
                "core/assets/assets/pot.png",
                "lwjgl3/pot.png", "lwjgl3/assets/pot.png",
                "../assets/pot.png", "../pot.png"
            };
            for (String path : candidates) {
                if (path == null || path.isEmpty()) continue;
                try {
                    FileHandle handle = Gdx.files.internal(path);
                    if (!handle.exists()) handle = Gdx.files.local(path);
                    if (!handle.exists() && (path.length() > 1 && (path.charAt(0) == '/' || path.indexOf(':') == 1))) {
                        handle = Gdx.files.absolute(path);
                    }
                    if (handle.exists()) {
                        Texture texture = new Texture(handle);
                        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                        potTexture = texture;
                        System.out.println("GreenHouse: pot art loaded from " + handle);
                        break;
                    }
                } catch (Exception ignored) {
                    // ‫این مسیر جواب نداد؛ بعدی.‬
                }
            }
            if (potTexture == null) {
                potTexture = scanForPot();
            }
            if (potTexture == null) {
                System.err.println("GreenHouse: pot.png not found. tried " + java.util.Arrays.toString(candidates)
                        + "  | working dir = " + new java.io.File(".").getAbsolutePath()
                        + "  | hint: put pot.png next to the game or run with -Dpvz.pot=<absolute path>");
            }
        }
        return potTexture == null ? null : new TextureRegion(potTexture);
    }

    /** ‫آزادکردنِ تکسچرِ گلدان در پایانِ بازی.‬ */
    public static void disposeShared() {
        if (potTexture != null) {
            potTexture.dispose();
            potTexture = null;
        }
        potLoadTried = false;
    }

    private Image firstImage(String[] names, String atlasHint) {
        for (String name : names) {
            Image image = uiImage(atlasHint, name);
            if (image != null) return image;
        }
        return null;
    }

    private Drawable firstDrawable(String[] names, String atlasHint) {
        for (String name : names) {
            TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
            if (region != null) return new TextureRegionDrawable(region);
        }
        return null;
    }

    private Image uiImage(String atlasHint, String name) {
        TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
        return region == null ? null : new Image(region);
    }

    private Drawable skinDrawable(String name) {
        try {
            return skin.getDrawable(name);
        } catch (Exception ignored) {
            return null;
        }
    }

    private ClickListener clickHandler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    // ------------------------------------------------------------------ screen

    @Override
    public void render(float delta) {
        PamAssets.update();
        Gdx.gl.glClearColor(0.06f, 0.1f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
