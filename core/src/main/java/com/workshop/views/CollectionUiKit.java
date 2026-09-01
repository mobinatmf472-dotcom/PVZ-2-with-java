package com.workshop.views;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import java.util.List;

/**
 * ‫کمک‌ابزارهای مشترکِ منوی کلکسیون.‬
 * ‫از CollectionMenuView جدا شده تا کارت‌ساز و پاپ‌آپ هم بتوانند از آن استفاده کنند.‬
 */
final class CollectionUiKit {

    private CollectionUiKit() {
    }

    static Drawable orElse(Drawable preferred, Drawable fallback) {
        return preferred != null ? preferred : fallback;
    }

    /** ‫رنگ ساده به‌عنوان Drawable جایگزین (وقتی پوشه‌ی Exports در دسترس نیست).‬ */
    static Drawable solid(List<Texture> ownedTextures, float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    static ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }
}
