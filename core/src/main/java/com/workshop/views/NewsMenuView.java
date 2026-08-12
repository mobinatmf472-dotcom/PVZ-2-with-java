package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.workshop.controllers.menues.NewsMenuController;
import com.workshop.models.enums.messages.NewsMenuMessages;

import java.util.List;

/**
 * ‫منوی اخبار (فاز دو): طبق تصویر مرجع «News and Updates»، یک لایه (پاپ‌آپ) روی صفحه‌ای که از آن‬
 * ‫باز شده می‌نشیند.‬
 */
public class NewsMenuView {

    public static void open(Stage stage) {
        Skin skin = Uimanager.getSkin();
        NewsMenuController controller = new NewsMenuController();

        Uimanager.showOverlay(stage, "News and Updates", 560, (content, close) -> {
            Table listTable = new Table();
            listTable.top();

            List<String> news = controller.getAllNews();
            if (news == null || news.isEmpty()) {
                listTable.add(new Label(NewsMenuMessages.NO_NEWS.getFormatted(), skin, "default")).pad(20);
            } else {
                for (String item : news) {
                    Table card = new Table();
                    card.setBackground(skin.getDrawable("image_ui_quests_panel_edge_to_edge_ten"));
                    Label label = new Label(item, skin, "default");
                    label.setWrap(true);
                    label.setAlignment(Align.left);
                    card.add(label).width(460).pad(14).left();
                    listTable.add(card).width(480).padBottom(10).row();
                }
            }

            ScrollPane scrollPane = new ScrollPane(listTable, skin);
            scrollPane.setFadeScrollBars(false);
            content.add(scrollPane).width(500).height(320).row();
        });
    }
}
