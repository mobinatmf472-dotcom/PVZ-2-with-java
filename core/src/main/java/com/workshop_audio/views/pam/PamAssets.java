package com.workshop.views.pam;

import com.badlogic.gdx.files.FileHandle;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

/**
 * ‫نقطه‌ی مرکزی برای بارگذاری asset های واقعی بازی (کتابخونه‌ی libPVZ) — مشابه Uimanager ولی برای‬
 * ‫انیمیشن‌های PAM. باید یک بار با مسیر پوشه‌ای که IMAGES/ATLASES/RESOURCES.json توش هست init بشه.‬
 *
 * ‫ساختار مورد انتظار پوشه (دقیقا همون چیزی که از ATLASES.zip در میاد + RESOURCES.json کنارش):‬
 * ‫  <root>/RESOURCES.json (یا resources.json)‬
 * ‫  <root>/ATLASES/...‬
 * ‫  <root>/IMAGES/...‬
 *
 * ‫چون این پوشه خیلی حجیمه (چند صد مگابایت)، به‌جای بسته‌بندی داخل جار/اپ، از یک مسیر مطلق روی‬
 * ‫دیسک لود می‌شه (نه Gdx.files.internal) - دقیقا مثل نمونه‌ی Demo خودِ کتابخونه.‬
 */
public class PamAssets {

    /** اگه asset ها رو نداری یا نمی‌خوای فعلا وصل کنی، این false می‌مونه و همه‌جا fallback (کارت متنی ساده) نشون داده می‌شه. */
    private static boolean enabled = false;
    private static TextureBank textures;
    private static PamPlayer player;

    /**
     * ‫این متد رو یک‌بار تو Main.create() (بعد از Uimanager.init) صدا بزن:‬
     * ‫PamAssets.init("assets", true);  // اگه پوشه‌ی assets داخل resources root پروژه (internal) است‬
     * ‫PamAssets.init("/path/to/folder", false); // اگه یه مسیر مطلق روی دیسک است‬
     * ‫اگه مسیر غلط بود یا asset ها نبودن، به‌جای کرش‌کردن کل بازی، فقط انیمیشن‌ها غیرفعال می‌مونن.‬
     */
    public static void init(String assetsRootPath, boolean internal) {
        try {
            FileHandle root = internal
                    ? com.badlogic.gdx.Gdx.files.internal(assetsRootPath)
                    : com.badlogic.gdx.Gdx.files.absolute(assetsRootPath);
            if (!root.exists()) {
                throw new IllegalArgumentException("assets root does not exist: " + root
                        + " (internal=" + internal + ")");
            }
            textures = new TextureBank("768", root);
            player = new PamPlayer(textures, root);
            enabled = true;
            System.out.println("PamAssets: loaded successfully from " + root
                    + " (atlases found: " + textures.getResourceIndex().imageCount() + " images indexed)");
        } catch (Exception e) {
            System.err.println("PamAssets: could not load PvZ assets from '" + assetsRootPath
                    + "' (internal=" + internal + ") - creature animations will be disabled. Reason: " + e);
            e.printStackTrace();
            enabled = false;
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static TextureBank textures() {
        return textures;
    }

    public static PamPlayer player() {
        return player;
    }

    /** باید هر فریم صدا زده بشه (برای بارگذاری async تکسچرها) - بهترین جا: توی Main.render() قبل از super.render(). */
    public static void update() {
        if (enabled && textures != null) {
            textures.update();
        }
    }
}
