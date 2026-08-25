package com.workshop.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.controllers.menues.NewsMenuController;
import com.workshop.models.News;
import com.workshop.models.enums.messages.NewsMenuMessages;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

import java.util.List;

/**
 * ‫منوی اخبار (فاز دو): طبق تصویر مرجع «News and Updates»، یک لایه (پاپ‌آپ) روی صفحه‌ای که از آن‬
 * ‫باز شده می‌نشیند.‬
 * <p>
 * ‫باگِ قبلی: خبرِ خوانده‌نشده فقط بجِ علامتِ تعجب را روشن می‌کرد ولی در این لیست دیده نمی‌شد؛‬
 * ‫چون لیست از {@code fetchAllNews()} پر می‌شد و خوانده‌نشده‌ها هرگز داخلِ allNews نمی‌رفتند. حالا‬
 * ‫همهٔ خبرها از یک انبارهٔ مشترک خوانده می‌شوند و خوانده‌نشده‌ها با نشانِ NEW مشخصند.‬
 */
public class NewsMenuView {

    public static void open(Stage stage) {
        Skin skin = Uimanager.getSkin();
        NewsMenuController controller = new NewsMenuController();

        // ‫اول لیست گرفته می‌شود، بعد خوانده‌شده علامت می‌خورد؛ وگرنه نشانِ NEW همین بار هم پاک می‌شد.‬
        final List<News> items = controller.getNewsItems();
        controller.markAllRead();

        Uimanager.showOverlay(stage, "News and Updates", 620, (content, close) -> {
            Table listTable = new Table();
            listTable.top();

            if (items == null || items.isEmpty()) {
                Label empty = new Label(NewsMenuMessages.NO_NEWS.getFormatted(), skin, "default");
                empty.setFontScale(UiFonts.scale(0.8f));
                listTable.add(empty).pad(24);
            } else {
                for (News item : items) {
                    listTable.add(newsCard(skin, item)).width(540).padBottom(12f).row();
                }
            }

            ScrollPane scrollPane = new ScrollPane(listTable, skin);
            scrollPane.setFadeScrollBars(false);
            scrollPane.setScrollingDisabled(true, false);
            content.add(scrollPane).width(560).height(340).row();
        });
    }

    /** ‫یک کارتِ خبر: آیکن، عنوان، متن، و برچسبِ NEW برای خوانده‌نشده‌ها.‬ */
    private static Table newsCard(Skin skin, News item) {
        Table card = new Table();
        card.setBackground(skin.getDrawable("image_ui_quests_panel_edge_to_edge_ten"));
        card.pad(14f);

        Image icon = UiAssets.image(UiAssets.MAINMENU, "MM_NewsIcon");
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            card.add(icon).size(54f).padRight(12f).top();
        }

        Table textColumn = new Table();
        textColumn.left().top();

        Table titleRow = new Table();
        String title = item.getTitle() == null || item.getTitle().isEmpty() ? "Update" : item.getTitle();
        Label titleLabel = new Label(title, skin, "secondary");
        titleLabel.setFontScale(UiFonts.scale(0.8f));
        titleLabel.setColor(new Color(1f, 0.92f, 0.63f, 1f));
        titleRow.add(titleLabel).left();

        if (!item.isRead()) {
            Label badge = new Label("  NEW", skin, "secondary");
            badge.setFontScale(UiFonts.scale(0.62f));
            badge.setColor(new Color(0.35f, 1f, 0.45f, 1f));
            titleRow.add(badge).left().padLeft(6f);
        }
        textColumn.add(titleRow).left().row();

        String body = item.getNews() == null ? "" : item.getNews();
        Label bodyLabel = new Label(body, skin, "default");
        bodyLabel.setWrap(true);
        bodyLabel.setAlignment(Align.left);
        bodyLabel.setFontScale(UiFonts.scale(0.7f));
        textColumn.add(bodyLabel).width(440f).left().padTop(6f).row();

        card.add(textColumn).growX().left().top();
        return card;
    }
}
