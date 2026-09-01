package com.workshop.views.ui;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TiledDrawable;
import com.workshop.views.AssetRoots;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UiAssets {

    public static final String ALMANAC = "ui_almanac_768";
    public static final String ALMANAC_STATICONS = "ui_almanac_staticons";
    public static final String COMMON_TABS = "ui_common_tabs";
    public static final String ALWAYS_LOADED = "ui_alwaysloaded_768_00";
    public static final String ALWAYS_LOADED_2 = "ui_alwaysloaded_768_01";
    public static final String UNCOMPRESSED = "ui_alwaysloaded_uncompressed";
    public static final String COLLECTABLE = "collectablecommon";
    public static final String COLLECTABLE_UNIQUE = "collectableunique";
    public static final String WORLDMAP_UI = "ui_worldmap";
    public static final String QUESTS = "ui_quests";
    public static final String MAINMENU = "ui_mainmenu_768";
    public static final String UNIVERSE = "ui_universe_768";
    public static final String UNIVERSE_LOCK = "ui_universe_lock";
    public static final String WORLDMAP_SPINE = "worldmapspine";
    public static final String DANGER_ROOM = "ui_dangerroom_768";

    private static boolean enabled = false;
    private static FileHandle root;
    private static final Map<String, FileHandle> files = new HashMap<>();
    private static final Map<String, FileHandle> flat = new HashMap<>();
    private static final Map<String, TextureRegion> regionCache = new HashMap<>();
    private static final Map<String, Drawable> drawableCache = new HashMap<>();
    private static final List<Texture> loaded = new ArrayList<>();
    private static final java.util.Set<String> missing = new java.util.HashSet<>();

    private UiAssets() {
    }

    public static void init(String exportsRootPath, boolean internal) {
        try {
            FileHandle handle = AssetRoots.resolve("UiAssets", exportsRootPath,
                    AssetRoots.PROP_UI_EXPORTS, UiAssets::hasAtlasFolders);

            if (handle == null) {
                throw new IllegalArgumentException("UI exports root not found for '" + exportsRootPath
                        + "' (internal=" + internal + ")");
            }

            if (!hasAtlasFolders(handle)) {
                FileHandle nested = handle.child("Exports");
                if (nested.exists() && hasAtlasFolders(nested)) {
                    handle = nested;
                }
            }

            root = handle;
            files.clear();
            flat.clear();
            indexFolder(root);
            enabled = !files.isEmpty();

            System.out.println("UiAssets: indexed " + files.size() + " UI images from " + root);
            logIndexedFolders();
            checkKey(WORLDMAP_UI, "buttons_hud_menu_normal");
            checkKey(WORLDMAP_UI, "buttons_hud_almanac_normal");
            checkKey(WORLDMAP_UI, "buttons_hud_social_normal");
            checkKey(WORLDMAP_UI, "buttons_hud_back_normal");
            checkKey(WORLDMAP_UI, "buttons_hud_store_normal");
            checkKey(WORLDMAP_SPINE, "level_node_130x128");
            checkKey("worldmap_egypt_768", "island18");
            checkKey("worldmap_dark_768", "island21");
        } catch (Exception e) {
            System.err.println("UiAssets: could not index UI exports from '" + exportsRootPath
                    + "' (internal=" + internal + ") - falling back to skin drawables. Reason: " + e);
            enabled = false;
        }
    }

    private static void logIndexedFolders() {
        Map<String, Integer> perFolder = new java.util.TreeMap<>();
        for (String key : files.keySet()) {
            int slash = key.indexOf('/');
            String dir = slash < 0 ? "(root)" : key.substring(0, slash);
            Integer previous = perFolder.get(dir);
            perFolder.put(dir, previous == null ? 1 : previous + 1);
        }
        System.out.println("UiAssets: " + perFolder.size() + " atlas folders indexed:");
        for (Map.Entry<String, Integer> entry : perFolder.entrySet()) {
            System.out.println("  - " + entry.getKey() + " (" + entry.getValue() + " images)");
        }
    }

    private static void checkKey(String atlasHint, String name) {
        FileHandle handle = find(atlasHint, name);
        if (handle == null) {
            System.err.println("UiAssets: NOT FOUND '" + name + "' (hint '" + atlasHint + "')");
        } else {
            System.out.println("UiAssets: ok '" + name + "' -> " + handle);
        }
    }

    private static boolean hasAtlasFolders(FileHandle handle) {
        try {
            if (!handle.isDirectory()) return false;
            for (FileHandle child : handle.list()) {
                if (child.isDirectory() && child.name().toUpperCase().startsWith("ATLASIMAGE")) return true;
            }
        } catch (Exception ignored) {
            return false;
        }
        return false;
    }

    private static void indexFolder(FileHandle folder) {
        indexFolder(folder, folder.name().toLowerCase(), 0);
    }

    private static void indexFolder(FileHandle folder, String dir, int depth) {
        if (depth > 4) return;
        for (FileHandle child : folder.list()) {
            if (child.isDirectory()) {
                indexFolder(child, child.name().toLowerCase(), depth + 1);
            } else if ("png".equalsIgnoreCase(child.extension())) {
                String name = child.nameWithoutExtension().toLowerCase();
                files.put(dir + "/" + name, child);
                if (!flat.containsKey(name)) flat.put(name, child);
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static TextureRegion region(String name) {
        return region(null, name);
    }

    public static TextureRegion region(String atlasHint, String name) {
        if (!enabled || name == null) return null;
        String key = (atlasHint == null ? "" : atlasHint.toLowerCase() + "|") + name.toLowerCase();
        TextureRegion cached = regionCache.get(key);
        if (cached != null) return cached;

        FileHandle file = find(atlasHint, name.toLowerCase());
        if (file == null) {
            if (missing.add(key)) {
                System.err.println("UiAssets: missing sprite '" + name + "'"
                        + (atlasHint == null ? "" : " (atlas hint: " + atlasHint + ")"));
            }
            return null;
        }

        try {
            Texture texture = new Texture(file);
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            loaded.add(texture);
            TextureRegion textureRegion = new TextureRegion(texture);
            regionCache.put(key, textureRegion);
            return textureRegion;
        } catch (Exception e) {
            System.err.println("UiAssets: failed to load " + file + " - " + e);
            return null;
        }
    }

    private static FileHandle find(String atlasHint, String name) {
        if (atlasHint != null) {
            String hint = atlasHint.toLowerCase();
            for (Map.Entry<String, FileHandle> entry : files.entrySet()) {
                String key = entry.getKey();
                if (key.endsWith("/" + name) && key.contains(hint)) return entry.getValue();
            }
        }
        return flat.get(name);
    }

    public static Drawable drawable(String name) {
        return drawable(null, name);
    }

    public static Drawable drawable(String atlasHint, String name) {
        if (!enabled || name == null) return null;
        String key = "d|" + (atlasHint == null ? "" : atlasHint.toLowerCase() + "|") + name.toLowerCase();
        Drawable cached = drawableCache.get(key);
        if (cached != null) return cached;

        TextureRegion textureRegion = region(atlasHint, name);
        if (textureRegion == null) return null;
        Drawable result = new TextureRegionDrawable(textureRegion);
        drawableCache.put(key, result);
        return result;
    }

    public static Drawable ninePatch(String atlasHint, String name, int left, int right, int top, int bottom) {
        if (!enabled || name == null) return null;
        String key = "n|" + (atlasHint == null ? "" : atlasHint.toLowerCase() + "|") + name.toLowerCase()
                + "|" + left + "," + right + "," + top + "," + bottom;
        Drawable cached = drawableCache.get(key);
        if (cached != null) return cached;

        TextureRegion textureRegion = region(atlasHint, name);
        if (textureRegion == null) return null;

        int w = textureRegion.getRegionWidth();
        int h = textureRegion.getRegionHeight();
        int l = Math.max(0, Math.min(left, (w - 1) / 2));
        int r = Math.max(0, Math.min(right, (w - 1) / 2));
        int t = Math.max(0, Math.min(top, (h - 1) / 2));
        int b = Math.max(0, Math.min(bottom, (h - 1) / 2));

        Drawable result = new NinePatchDrawable(new NinePatch(textureRegion, l, r, t, b));
        drawableCache.put(key, result);
        return result;
    }

    public static Drawable tiled(String atlasHint, String name) {
        if (!enabled || name == null) return null;
        String key = "t|" + (atlasHint == null ? "" : atlasHint.toLowerCase() + "|") + name.toLowerCase();
        Drawable cached = drawableCache.get(key);
        if (cached != null) return cached;

        TextureRegion textureRegion = region(atlasHint, name);
        if (textureRegion == null) return null;
        Drawable result = new TiledDrawable(textureRegion);
        drawableCache.put(key, result);
        return result;
    }

    public static Image image(String name) {
        return image(null, name);
    }

    public static Image image(String atlasHint, String name) {
        Drawable d = drawable(atlasHint, name);
        return d == null ? null : new Image(d);
    }

    public static void dispose() {
        CardFrameDrawable.invalidate();
        for (Texture texture : loaded) {
            texture.dispose();
        }
        loaded.clear();
        regionCache.clear();
        drawableCache.clear();
        files.clear();
        flat.clear();
        enabled = false;
    }
}
