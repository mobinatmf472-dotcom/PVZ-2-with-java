package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.net.payload.LeaderboardEntry;
import com.workshop.services.LeaderBoardMenuService;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

import java.util.Comparator;
import java.util.List;

/**
 * منوی جدول امتیازات با پوست گرافیکی کامل.
 */
public class LeaderboardMenuView implements Screen {

    private static final String[] SORT_FIELDS = {"level", "minigames", "daily-quests", "quests", "score"};
    private static final String[] SORT_LABELS = {"Level", "Mini-Games", "Daily Quests", "Quests", "My Point"};

    private final Stage stage;
    private final Skin  skin;
    private final LeaderBoardMenuService service = new LeaderBoardMenuService();

    private String  sortField = "level";
    private boolean ascending = false;

    public LeaderboardMenuView() {
        this.skin  = Uimanager.getSkin();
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

        // ---- پس‌زمینه از اطلس بازی ----
        Image bg = UiAssets.image(UiAssets.QUESTS, "image_ui_quests_panel_edge_to_edge_ten");
        if (bg == null) bg = UiAssets.image(UiAssets.MAINMENU, "mainmenu_background");
        if (bg != null) {
            bg.setScaling(Scaling.fill);
            bg.setFillParent(true);
            bg.setTouchable(Touchable.disabled);
            stage.addActor(bg);
        }

        Table root = new Table();
        root.setFillParent(true);
        if (bg == null) root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        // ---- هدر ----
        Table header = new Table();
        ImageButton backBtn = new ImageButton(skin, "previous");
        backBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                Uimanager.setScreen(new MainMenuView());
            }
        });
        header.add(backBtn).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        // ---- عنوان با جام ----
        Table titleRow = new Table();
        for (String icon : new String[]{"MM_Trophy", "trophy_star", "trophy", "MM_Trophies"}) {
            Image ic = UiAssets.image(UiAssets.MAINMENU, icon);
            if (ic == null) ic = UiAssets.image(UiAssets.COLLECTABLE_UNIQUE, icon);
            if (ic == null) ic = UiAssets.image(icon);
            if (ic != null) {
                ic.setScaling(Scaling.fit);
                titleRow.add(ic).size(48).padRight(10);
                break;
            }
        }
        Label titleLabel = new Label("LEADERBOARD", skin, "big_outline");
        titleRow.add(titleLabel);
        root.add(titleRow).padTop(4).padBottom(14).row();

        // ---- نوار مرتب‌سازی با پوسته ----
        Table sortBar = new Table();
        // پس‌زمینه‌ی نوار مرتب‌سازی از اطلس فروشگاه یا مأموریت‌ها
        TextureRegion tabBg = UiAssets.region(UiAssets.QUESTS, "tab_bar_bg");
        if (tabBg == null) tabBg = UiAssets.region(UiAssets.ALWAYS_LOADED, "finish_timer_background");
        if (tabBg != null) sortBar.setBackground(new TextureRegionDrawable(tabBg));

        sortBar.pad(6, 10, 6, 10);
        Label sortByLabel = new Label("Sort: ", skin, "secondary");
        sortBar.add(sortByLabel).padRight(6);

        for (int i = 0; i < SORT_FIELDS.length; i++) {
            final String field = SORT_FIELDS[i];
            final String label = SORT_LABELS[i];
            boolean active = field.equals(sortField);
            String btnStyle = active ? "green_small" : "brown";
            String text = active ? label + (ascending ? " ▲" : " ▼") : label;
            TextButton tb = new TextButton(text, skin, btnStyle);
            tb.getLabel().setFontScale(UiFonts.scale(0.82f));
            tb.addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) {
                    if (sortField.equals(field)) ascending = !ascending;
                    else { sortField = field; ascending = false; }
                    rebuild();
                }
            });
            sortBar.add(tb).height(38).padLeft(4);
        }
        root.add(sortBar).padBottom(8).row();

        // ---- جدول داخل ScrollPane ----
        root.add(buildListPanel()).grow().pad(0, 12, 12, 12).row();
    }

    private ScrollPane buildListPanel() {
        // پانل با پس‌زمینه
        Table listTable = new Table();
        listTable.top();
        TextureRegion panelBg = UiAssets.region(UiAssets.QUESTS, "image_ui_quests_panel_inner_bkgd");
        if (panelBg == null) panelBg = UiAssets.region("image_ui_dialog_asset_inner_bkgd_10");
        if (panelBg != null) listTable.setBackground(new TextureRegionDrawable(panelBg));
        listTable.pad(12);

        float[] widths = {50f, 170f, 130f, 100f, 110f, 90f, 90f};
        String[] headers = {"#", "Username", "Last Level", "Mini-Games", "Daily Quests", "Quests", "My Point"};

        // سرستون‌ها
        for (int i = 0; i < headers.length; i++) {
            Label h = new Label(headers[i], skin, "medium");
            h.setAlignment(Align.center);
            listTable.add(h).width(widths[i]).height(40).pad(2);
        }
        listTable.row();

        // خط جداکننده
        addDivider(listTable, widths);

        // داده‌ها
        List<LeaderboardEntry> entries;
        try {
            entries = service.getAllPlayers();
        } catch (Exception ex) {
            Label err = new Label("Could not load leaderboard.\n" + ex.getMessage(), skin, "default");
            err.setWrap(true);
            listTable.add(err).colspan(headers.length).pad(20);
            return wrapScroll(listTable);
        }

        if (entries == null || entries.isEmpty()) {
            Label empty = new Label("No players found.", skin, "default");
            listTable.add(empty).colspan(headers.length).pad(20);
            return wrapScroll(listTable);
        }

        // مرتب‌سازی
        Comparator<LeaderboardEntry> cmp = comparatorFor(sortField);
        if (!ascending) cmp = cmp.reversed();
        entries.sort(cmp);

        String me = currentUsername();
        int rank = 1;
        for (LeaderboardEntry e : entries) {
            boolean isSelf = e.username != null && e.username.equals(me);
            addRow(listTable, rank++, e, isSelf, widths);
        }

        return wrapScroll(listTable);
    }

    private void addRow(Table t, int rank, LeaderboardEntry e, boolean highlight, float[] widths) {
        // رنگ ردیف
        com.badlogic.gdx.graphics.Color rowColor;
        if (highlight) {
            rowColor = new com.badlogic.gdx.graphics.Color(0.3f, 1f, 0.45f, 1f);
        } else if (rank == 1) {
            rowColor = new com.badlogic.gdx.graphics.Color(1f, 0.85f, 0.1f, 1f); // طلایی
        } else if (rank == 2) {
            rowColor = new com.badlogic.gdx.graphics.Color(0.8f, 0.82f, 0.85f, 1f); // نقره‌ای
        } else if (rank == 3) {
            rowColor = new com.badlogic.gdx.graphics.Color(0.8f, 0.55f, 0.2f, 1f); // برنزی
        } else {
            rowColor = rank % 2 == 0
                    ? new com.badlogic.gdx.graphics.Color(1f, 1f, 1f, 0.9f)
                    : new com.badlogic.gdx.graphics.Color(0.82f, 0.86f, 1f, 0.9f);
        }

        // آیکون رتبه
        String rankText = rank == 1 ? "1 \uD83E\uDD47" : rank == 2 ? "2 \uD83E\uDD48" : rank == 3 ? "3 \uD83E\uDD49" : String.valueOf(rank);

        String[] cells = {
            rankText,
            safe(e.username) + (highlight ? " ★" : ""),
            lastLevelText(e),
            String.valueOf(e.passedMinigames),
            String.valueOf(e.dailyQuestsDone),
            String.valueOf(e.otherQuestsDone),
            e.mioPointPlayed ? String.valueOf(e.highestMewpoint) : "-"
        };

        String labelStyle = (rank <= 3 || highlight) ? "medium" : "default";
        for (int i = 0; i < cells.length; i++) {
            Label cell = new Label(cells[i], skin, labelStyle);
            cell.setAlignment(Align.center);
            cell.setColor(rowColor);
            cell.setFontScale(UiFonts.scale(0.88f));
            t.add(cell).width(widths[i]).height(36).pad(1);
        }
        t.row();
    }

    private void addDivider(Table t, float[] widths) {
        float total = 0;
        for (float w : widths) total += w;
        // خط از است اطلس اگر بود
        Image divLine = UiAssets.image(UiAssets.QUESTS, "MM_Divider");
        if (divLine == null) divLine = UiAssets.image("MM_Divider");
        if (divLine != null) {
            divLine.setScaling(Scaling.stretchX);
            t.add(divLine).colspan(widths.length).width(total).height(8).padBottom(4).row();
        } else {
//            Image line = new Image(skin.newDrawable("white",
//                    new com.badlogic.gdx.graphics.Color(0.5f, 0.5f, 0.8f, 0.7f)));
//            t.add(line).colspan(widths.length).width(total).height(2).padBottom(4).row();
        }
    }

    private ScrollPane wrapScroll(Table t) {
        ScrollPane sp = new ScrollPane(t, skin);
        sp.setFadeScrollBars(false);
        sp.setScrollingDisabled(true, false);
        return sp;
    }

    private Comparator<LeaderboardEntry> comparatorFor(String field) {
        switch (field) {
            case "minigames":    return Comparator.comparingInt(x -> x.passedMinigames);
            case "daily-quests": return Comparator.comparingInt(x -> x.dailyQuestsDone);
            case "quests":       return Comparator.comparingInt(x -> x.otherQuestsDone);
            case "score":        return Comparator.comparingInt(x -> x.highestMewpoint);
            default:             return Comparator.comparingInt(
                    x -> x.lastCompletedChapter * 100 + x.lastCompletedLevel);
        }
    }

    private String lastLevelText(LeaderboardEntry e) {
        if (e.lastCompletedChapter > 0 && e.lastCompletedLevel > 0)
            return "Ch." + e.lastCompletedChapter + " Lv." + e.lastCompletedLevel;
        return "-";
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String currentUsername() {
        Player p = GeneralApp.getCurrentPlayer();
        return p == null ? "" : (p.getUsername() == null ? "" : p.getUsername());
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(delta, 1f / 30f));
        stage.draw();
    }
    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}
