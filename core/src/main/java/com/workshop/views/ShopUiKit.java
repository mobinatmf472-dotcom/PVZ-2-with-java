package com.workshop.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.workshop.views.ui.UiAssets;

/**
 * Low level lookup helpers shared by the store screen and its card factory.
 * Extracted from ShopMenuView so both files stay inside the lint limits.
 * Behaviour is identical to the original inline helpers.
 */
final class ShopUiKit {

    private ShopUiKit() {
    }

    static Image firstImage(String[] names, String atlasHint) {
        for (String name : names) {
            Image image = uiImage(atlasHint, name);
            if (image != null) return image;
        }
        return null;
    }

    static Drawable firstDrawable(String[] names, String atlasHint) {
        for (String name : names) {
            TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
            if (region != null) return new TextureRegionDrawable(region);
        }
        return null;
    }

    static Image uiImage(String atlasHint, String name) {
        TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
        return region == null ? null : new Image(region);
    }

    static Drawable skinDrawable(Skin skin, String name) {
        try {
            return skin.getDrawable(name);
        } catch (Exception ignored) {
            return null;
        }
    }

    static Drawable solid(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    static String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        StringBuilder sb = new StringBuilder();
        for (String word : text.split(" ")) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    static ClickListener clickHandler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    private static boolean peanutLoadTried = false;
    private static Texture peanutTexture = null;

    static TextureRegion peanutRegion() {
        if (peanutTexture == null && !peanutLoadTried) {
            peanutLoadTried = true;
            loadPeanutTexture();
        }
        return peanutTexture == null ? null : new TextureRegion(peanutTexture);
    }

    private static void loadPeanutTexture() {
        String[] candidates = {
            "peanut.png", "assets/peanut.png", "assets/assets/peanut.png",
            "assets/Exports/peanut.png", "core/assets/peanut.png",
            "lwjgl3/assets/peanut.png", "../assets/peanut.png"
        };
        for (String p : candidates) {
            try {
                com.badlogic.gdx.files.FileHandle h = com.badlogic.gdx.Gdx.files.internal(p);
                if (!h.exists()) h = com.badlogic.gdx.Gdx.files.local(p);
                if (h.exists()) {
                    peanutTexture = new Texture(h);
                    peanutTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                    System.out.println("ShopMenu: peanut art loaded from " + h);
                    break;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
