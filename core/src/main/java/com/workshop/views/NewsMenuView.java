package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.controllers.menues.NewsMenuController;
import com.workshop.models.enums.messages.NewsMenuMessages;

import java.util.List;

/**
 * ‫منوی اخبار (فاز دو): طبق تصویر مرجع «News and Updates»، یک لایه (Dialog) روی صفحه‌ای که از آن‬
 * ‫باز شده می‌نشیند، نه یک صفحه‌ی مستقل.‬
 */
public class NewsMenuView {

    public static void open(Stage stage) {
        Skin skin = Uimanager.getSkin();
        NewsMenuController controller = new NewsMenuController();

        Table dim = new Table();
        dim.setFillParent(true);
//        dim.setBackground(skin.getDrawable("dim-bg"));
        stage.addActor(dim);

        Table dialogPanel = new Table();
//        dialogPanel.setBackground(skin.getDrawable("panel-bg"));
        dialogPanel.pad(16);

        Table header = new Table();
        TextButton backBtn = new TextButton("<", skin);
        Label title = new Label("News and Updates", skin, "title");
        header.add(backBtn).size(40, 40).left();
        header.add(title).expandX().center();
        header.add(new Actor()).width(40);
        dialogPanel.add(header).fillX().padBottom(16).row();

        Table listTable = new Table();
        listTable.top();

        List<String> news = controller.getAllNews();
        if (news == null || news.isEmpty()) {
            listTable.add(new Label(NewsMenuMessages.NO_NEWS.getFormatted(), skin)).pad(20);
        } else {
            for (String item : news) {
                Table card = new Table();
//                card.setBackground(skin.getDrawable("card-bg"));
                Label label = new Label(item, skin);
                label.setWrap(true);
                label.setAlignment(Align.left);
                card.add(label).width(460).pad(14).left();
                listTable.add(card).width(480).padBottom(8).row();
            }
        }

        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setFadeScrollBars(false);
        dialogPanel.add(scrollPane).width(500).height(320).row();

        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.add(dialogPanel).width(540);
        stage.addActor(wrapper);

        Runnable close = () -> {
            controller.exit();
            dim.remove();
            wrapper.remove();
        };

        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                close.run();
            }
        });
        dim.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                close.run();
            }
        });
    }
}
