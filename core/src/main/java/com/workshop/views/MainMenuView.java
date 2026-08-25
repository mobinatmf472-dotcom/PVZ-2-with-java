package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.MainMenuController;
import com.workshop.controllers.menues.NewsMenuController;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی اصلی. ظاهر کاملاً با است‌های خودِ بازی ساخته می‌شود:‬
 * ‫پس‌زمینه‌ی mainmenu_background، لوگوی pvz2_logo_horizontal و آیکون‌های MM_* از‬
 * ‫اطلسِ UI_MAINMENU. منطقِ کنترلرها (لاگ‌اوت، اخبار، تنظیمات، جدولِ امتیازات) دست‌نخورده است.‬
 */
public class MainMenuView implements Screen {

    /** ‫اطلسِ پس‌زمینه‌ی منوی اصلی (یک تصویرِ تمام‌صفحه).‬ */
    private static final String BG = "mainmenu_background";
    /** ‫اطلسِ لوگوی بازی.‬ */
    private static final String LOGO = "mainmenulogo";
    /** ‫اطلسِ آیکون‌ها و قاب‌های منوی اصلی.‬ */
    private static final String MM = UiAssets.MAINMENU;
    /** ‫اطلسِ فروشگاه (برای دکمه‌ی طلاییِ PLAY).‬ */
    private static final String STORE = "ui_store_768";
    /** ‫اطلس‌هایی که آیکونِ هم‌معنای هر دکمه درونِشان هست.‬ */
    private static final String ALWAYS_0 = UiAssets.ALWAYS_LOADED;
    private static final String ALWAYS_1 = UiAssets.ALWAYS_LOADED_2;
    private static final String ALMANAC = UiAssets.ALMANAC;
    private static final String TROPHIES = UiAssets.COLLECTABLE_UNIQUE;

    private final Stage stage;
    private final Skin skin;
    private final MainMenuController controller = new MainMenuController();
    private final NewsMenuController newsController = new NewsMenuController();

    public MainMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Uimanager.setCurrentStage(stage);
        rebuild();
    }

    private void rebuild() {
        stage.clear();

        // ---------------- پس‌زمینه‌ی تمام‌صفحه از است خودِ بازی ----------------
        Image backdrop = uiImage(BG, "mainmenu_background");
        if (backdrop != null) {
            backdrop.setScaling(Scaling.fill);
            backdrop.setFillParent(true);
            backdrop.setTouchable(Touchable.disabled);
            stage.addActor(backdrop);
        }

        Table root = new Table();
        root.setFillParent(true);
        if (backdrop == null) {
            root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        }
        root.top();
        stage.addActor(root);

        root.add(buildHeader()).growX().padTop(8f).padLeft(12f).padRight(12f).row();
        root.add(buildLogo()).padTop(2f).row();
        root.add(buildNewsBanner()).width(620f).height(132f).padTop(6f).row();
        root.add(buildPlayButton()).size(320f, 92f).padTop(14f).row();
        root.add(buildNavRow()).padTop(12f).row();
        root.add(buildDivider()).width(760f).height(18f).padTop(10f).expandY().top().row();
        root.add(buildBottomBar()).growX().padBottom(6f).padLeft(12f).padRight(12f).row();
        root.add(buildCredits()).padBottom(8f);
    }

    // ------------------------------------------------------------------ header

    private Table buildHeader() {
        Table header = new Table();

        // ‫آلماناخ ← آیکونِ گیاهِ تبِ آلماناخ، مأموریت‌ها ← آیکونِ رسمیِ quests.‬
        Actor almanacButton = iconButton(ALMANAC, "plants_active", "plants_down", "almanac", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new CollectionMenuView());
            }
        });
        Actor questsButton = iconButton(ALWAYS_1, "buttons_hud_quests_normal", "buttons_hud_quests_selected", "hud_quests", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new TravelLogMenuView());
            }
        });
        header.add(almanacButton).size(58f).left().padRight(6f);
        header.add(questsButton).size(58f).left();

        header.add(Uimanager.buildTopBar(new Runnable() {
            @Override
            public void run() {
                rebuild();
            }
        })).expandX().right();
        return header;
    }

    // -------------------------------------------------------------------- logo

    private Actor buildLogo() {
        Stack stack = new Stack();

        Image glow = uiImage(MM, "radial_glow_blue");
        if (glow != null) {
            glow.setScaling(Scaling.fit);
            glow.setColor(1f, 1f, 1f, 0.45f);
            glow.setTouchable(Touchable.disabled);
            Table glowHolder = new Table();
            glowHolder.add(glow).size(700f, 260f);
            stack.add(glowHolder);
        }

        Image logo = uiImage(LOGO, "pvz2_logo_horizontal");
        if (logo != null) {
            logo.setScaling(Scaling.fit);
            Table logoHolder = new Table();
            logoHolder.add(logo).size(600f, 170f);
            stack.add(logoHolder);
        } else {
            Table textHolder = new Table();
            Label fallback = new Label("PLANTS VS ZOMBIES", skin, "big_outline");
            textHolder.add(fallback);
            stack.add(textHolder);
        }
        return stack;
    }

    // ------------------------------------------------------------- news banner

    private Actor buildNewsBanner() {
        java.util.List<String> allNews = newsController.getAllNews();
        // ‫قبلا اینجا getUnreadNews() صدا زده می‌شد که خودش لیستِ خوانده‌نشده‌ها را پاک می‌کرد؛‬
        // ‫پس علامتِ تعجب می‌آمد ولی خبر دیگر هیچ‌جا دیده نمی‌شد. این فقط شمارش می‌کند.‬
        int unreadCount = newsController.getUnreadCount();
        String bannerText = (allNews != null && !allNews.isEmpty()) ? allNews.get(0) : "No news at the moment.";

        Stack stack = new Stack();

        Drawable frame = firstDrawable(new String[] {"inset_bkgd", "btn_bkgd", "MM_tile"}, MM);
        if (frame == null) frame = skinDrawable("image_ui_quests_panel_edge_to_edge_ten");
        if (frame != null) {
            Table frameHolder = new Table();
            frameHolder.setBackground(frame);
            stack.add(frameHolder);
        }

        Table content = new Table();
        content.pad(12f);

        Image newsIcon = uiImage(MM, "MM_NewsIcon");
        if (newsIcon != null) {
            newsIcon.setScaling(Scaling.fit);
            content.add(newsIcon).size(66f, 66f).padRight(10f);
        }

        Table textColumn = new Table();
        Label heading = new Label("NEWS", skin, "medium_outline");
        heading.setFontScale(UiFonts.scale(0.34f));
        heading.setColor(new Color(1f, 0.92f, 0.55f, 1f));
        textColumn.add(heading).left().row();

        Label bannerLabel = new Label(bannerText, skin, "secondary");
        bannerLabel.setWrap(true);
        bannerLabel.setAlignment(Align.left);
        bannerLabel.setFontScale(UiFonts.scale(0.85f));
        textColumn.add(bannerLabel).width(430f).left().padTop(4f);
        content.add(textColumn).expandX().left();

        Image arrow = uiImage(MM, "MM_arrow_right");
        if (arrow != null) {
            arrow.setScaling(Scaling.fit);
            content.add(arrow).size(40f, 46f).right();
        }
        stack.add(content);

        // ‫نشانِ خبرِ خوانده‌نشده در گوشه‌ی بالا-راست.‬
        if (unreadCount > 0) {
            Table badgeCorner = new Table();
            badgeCorner.top().right().pad(6f);
            Stack badge = new Stack();
            Image badgeBg = firstImage(new String[] {"sku_banner_yellow", "earmark_basic_white"}, STORE);
            if (badgeBg != null) {
                badgeBg.setScaling(Scaling.stretch);
                badge.add(badgeBg);
            }
            Table badgeText = new Table();
            Label badgeLabel = new Label(String.valueOf(unreadCount), skin, "medium_outline");
            badgeLabel.setFontScale(UiFonts.scale(0.3f));
            badgeText.add(badgeLabel).expand().center();
            badge.add(badgeText);
            badgeCorner.add(badge).size(56f, 34f);
            stack.add(badgeCorner);
        }

        stack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                NewsMenuView.open(stage);
                // ‫بعد از دیدنِ خبرها، بجِ خوانده‌نشده باید برود؛ پس بنر بازساخته می‌شود.‬
                rebuild();
            }
        });
        return stack;
    }

    // -------------------------------------------------------------- play button

    private Actor buildPlayButton() {
        Runnable play = new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new GameChapterMenuView());
            }
        };
        return UiButton.textButton(skin, STORE,
                "free_coins_button_large_golden_505x130", "free_coins_button_large_golden_505x130_2",
                "PLAY", "big_outline", 0.62f, "green", play);
    }

    // ----------------------------------------------------------------- nav row

    private Table buildNavRow() {
        Table navRow = new Table();
        // ‫هر کاشی آیکونِ هم‌معنای خودش را دارد؛ اگر نبود، فقط نامِ دکمه نوشته می‌شود.‬
        navRow.add(navTile("GREEN HOUSE", ALWAYS_0, "sprout_icon", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new GreenHouseMenuView());
            }
        })).size(168f, 68f).pad(5f);
        navRow.add(navTile("SHOP", ALWAYS_1, "buttons_hud_event_shop_normal", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new ShopMenuView());
            }
        })).size(168f, 68f).pad(5f);
        navRow.add(navTile("ALMANAC", ALMANAC, "plants_active", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new CollectionMenuView());
            }
        })).size(168f, 68f).pad(5f);
        navRow.add(navTile("PROFILE", MM, "MM_playerIcon", new Runnable() {
            @Override
            public void run() {
                Uimanager.setScreen(new ProfileMenuView());
            }
        })).size(168f, 68f).pad(5f);
        return navRow;
    }

    /** ‫کاشیِ ناوبری: قابِ btn_bkgd + آیکون + متن.‬ */
    private Actor navTile(String text, String iconAtlas, String iconName, final Runnable action) {
        Stack stack = new Stack();

        Drawable frame = firstDrawable(new String[] {"btn_bkgd", "MM_tile", "inset_bkgd"}, MM);
        if (frame != null) {
            Table frameHolder = new Table();
            frameHolder.setBackground(frame);
            stack.add(frameHolder);
        }

        Table content = new Table();
        Image icon = iconName == null ? null : uiImage(iconAtlas, iconName);
        Label label = new Label(text, skin, "medium_outline");
        label.setAlignment(Align.center);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            content.add(icon).size(40f, 40f).padLeft(10f).padRight(6f);
            label.setFontScale(UiFonts.scale(0.26f));
            content.add(label).expandX().center().padRight(10f);
        } else {
            // ‫استِ هم‌معنا پیدا نشد → فقط نامِ دکمه، وسط‌چین و کمی بزرگ‌تر.‬
            label.setFontScale(UiFonts.scale(0.3f));
            content.add(label).expand().center().pad(6f);
        }
        stack.add(content);

        if (frame == null) {
            // ‫اگر است نبود، دکمه‌ی معمولیِ اسکین.‬
            return skinTextButton(text, "brown", action);
        }
        stack.addListener(clickHandler(action));
        return stack;
    }

    // ---------------------------------------------------------------- divider

    private Table buildDivider() {
        Table divider = new Table();
        Image left = uiImage(MM, "MM_divider_left");
        Image middle = uiImage(MM, "MM_divider_middle");
        Image right = uiImage(MM, "MM_divider_right");
        if (left != null) {
            left.setScaling(Scaling.stretch);
            divider.add(left).width(120f).height(16f);
        }
        if (middle != null) {
            middle.setScaling(Scaling.stretch);
            divider.add(middle).growX().height(16f);
        }
        if (right != null) {
            right.setScaling(Scaling.stretch);
            divider.add(right).width(120f).height(16f);
        }
        return divider;
    }

    // ------------------------------------------------------------- bottom bar

    private Table buildBottomBar() {
        Table bottomTable = new Table();

        Runnable logout = new Runnable() {
            @Override
            public void run() {
                controller.logout();
                Uimanager.setScreen(new LoginMenuView());
            }
        };
        // ‫برای لاگ‌اوت آیکونِ متناسبی در است‌ها نیست → فقط نامِ دکمه.‬
        Actor logoutButton = navTile("LOGOUT", null, null, logout);
        bottomTable.add(logoutButton).size(150f, 54f).pad(6f);

        Runnable news = new Runnable() {
            @Override
            public void run() {
                NewsMenuView.open(stage);
            }
        };
        Actor newsButton = navTile("NEWS", MM, "MM_NewsIcon", news);
        bottomTable.add(newsButton).size(150f, 54f).pad(6f);

        Actor settingsButton = iconButton(MM, "MM_settings", "MM_settings", "settings", new Runnable() {
            @Override
            public void run() {
                SettingMenuView.open(stage);
            }
        });
        bottomTable.add(settingsButton).size(56f).pad(6f);

        Runnable trophy = new Runnable() {
            @Override
            public void run() {
                showLeaderboard();
            }
        };
        // ‫جدولِ امتیازات ← جامِ واقعیِ بازی (modern_trophy).‬
        Actor trophyButton = navTile("TROPHY", TROPHIES, "modern_trophy", trophy);
        bottomTable.add(trophyButton).size(150f, 54f).pad(6f);

        return bottomTable;
    }

    private Table buildCredits() {
        Table credits = new Table();
        Image popcap = uiImage(MM, "MM_popcap");
        if (popcap != null) {
            popcap.setScaling(Scaling.fit);
            popcap.setColor(1f, 1f, 1f, 0.75f);
            credits.add(popcap).size(90f, 26f).padRight(8f);
        }
        Image copyright = uiImage(MM, "copyright");
        if (copyright != null) {
            copyright.setScaling(Scaling.fit);
            copyright.setColor(1f, 1f, 1f, 0.6f);
            credits.add(copyright).size(190f, 20f);
        }
        return credits;
    }

    // ----------------------------------------------------------- leaderboard

    /** ‫جدولِ امتیازات — منطقِ قبلی، بی‌تغییر.‬ */
    private void showLeaderboard() {
        // عرض اورلی 720 است تا جدول 96 کاراکتری به خوبی جا شود
        Uimanager.showOverlay(stage, "Leaderboard", 720, (content, close) -> {

            // متغیرهای وضعیت برای سورت
            final String[] fields = {"level", "score", "minigames", "daily-quests", "quests"};
            final String[] displayNames = {"Level", "Score", "Minigames", "Daily Quests", "Other Quests"};
            final int[] currentFieldIndex = {0};
            final boolean[] isAscending = {false};

            Label boardLabel = new Label("", skin, "default");
            // برای حفظ فرمت ستون‌ها، wrap را خاموش می‌کنیم
            boardLabel.setWrap(false);
            boardLabel.setAlignment(Align.topLeft);

            Runnable updateBoard = () -> {
                String f = fields[currentFieldIndex[0]];
                String order = isAscending[0] ? "asc" : "desc";
                String text = controller.sortLeaderboard(f, order);
                boardLabel.setText(text);
            };

            Table controlsRow = new Table();

            TextButton fieldBtn = new TextButton("Sort: " + displayNames[0], skin, "brown");
            fieldBtn.getLabel().setFontScale(UiFonts.scale(0.9f));
            fieldBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    currentFieldIndex[0] = (currentFieldIndex[0] + 1) % fields.length;
                    fieldBtn.setText("Sort: " + displayNames[currentFieldIndex[0]]);
                    updateBoard.run();
                }
            });

            TextButton orderBtn = new TextButton("Order: Desc", skin, "brown");
            orderBtn.getLabel().setFontScale(UiFonts.scale(0.9f));
            orderBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    isAscending[0] = !isAscending[0];
                    orderBtn.setText(isAscending[0] ? "Order: Asc" : "Order: Desc");
                    updateBoard.run();
                }
            });

            controlsRow.add(fieldBtn).width(180).height(45).padRight(10);
            controlsRow.add(orderBtn).width(140).height(45);

            updateBoard.run();

            content.add(controlsRow).padBottom(15).row();

            ScrollPane scrollPane = new ScrollPane(boardLabel, skin);
            scrollPane.setFadeScrollBars(false);
            content.add(scrollPane).width(680).height(350).pad(10);
        });
    }

    // --------------------------------------------------------------- helpers

    /** ‫دکمه‌ی تصویری از اطلس؛ اگر است نبود، آیکونِ اسکین.‬ */
    private Actor iconButton(String atlasHint, String normal, String down, String skinStyle, Runnable action) {
        Actor button = UiButton.imageButton(atlasHint, normal, down, action);
        if (button != null) return button;
        ImageButton fallback = new ImageButton(skin, skinStyle);
        fallback.addListener(clickHandler(action));
        return fallback;
    }

    private TextButton skinTextButton(String text, String style, Runnable action) {
        TextButton button = new TextButton(text, skin, style);
        button.getLabel().setFontScale(UiFonts.scale(0.85f));
        button.addListener(clickHandler(action));
        return button;
    }

    private Image firstImage(String[] names, String atlasHint) {
        for (String name : names) {
            Image image = uiImage(atlasHint, name);
            if (image != null) return image;
        }
        return null;
    }

    private Drawable firstDrawable(String[] names, String atlasHint) {
        if (!UiAssets.isEnabled()) return null;
        for (String name : names) {
            Drawable drawable = atlasHint == null
                    ? UiAssets.drawable(name)
                    : UiAssets.drawable(atlasHint, name);
            if (drawable != null) return drawable;
        }
        return null;
    }

    private Image uiImage(String atlasHint, String name) {
        if (!UiAssets.isEnabled()) return null;
        try {
            return atlasHint == null ? UiAssets.image(name) : UiAssets.image(atlasHint, name);
        } catch (Exception ignored) {
            return null;
        }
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

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.04f, 0.09f, 0.14f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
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
