package com.workshop.services;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.Game;

/**
 * سرویس تبدیل نقشه‌ی Tiled (.tmx) به بخشی از بازی.
 *
 * قرارداد نقشه: دقیقاً یک آبجکت مستطیلی روی یکی از لایه‌های آبجکت نقشه باید
 * پراپرتی سفارشی‌ی رشته‌ای «type» با مقدار «game play» داشته باشد. آن مستطیل
 * دقیقاً محدوده‌ی صفحه‌ی اصلی بازی (Game.PLAYABLE_COLS در Game.ROWS، یعنی ۹×۵،
 * بدون ستون اسپاون) را روی نقشه/بک‌گراند مشخص می‌کند.
 *
 * از روی همین مستطیل، اندازه‌ی هر tile و نقطه‌ی شروع صفحه محاسبه می‌شود؛
 * دیگر هیچ‌کدام در کد هاردکد نیستند:
 *   - tileWidth  = رِکت.width  / Game.PLAYABLE_COLS   (طول رکت تقسیم بر ۹)
 *   - tileHeight = رِکت.height / Game.ROWS             (عرض رکت تقسیم بر ۵)
 *   - نقطه‌ی شروع صفحه = (رِکت.x , رِکت.y)
 *
 * ستون اسپاونِ زامبی (Game.TOTAL_COLS - Game.PLAYABLE_COLS = ۱ ستون اضافه‌ی
 * سمت راست) داخل مستطیل رسم‌شده روی نقشه نیست؛ چون این کلاس اندازه‌ی هر tile
 * را می‌داند، آن ستون را به‌صورت فرضی بلافاصله بعد از لبه‌ی راست مستطیل
 * می‌سازد (getSpawnColumnBounds).
 *
 * نکته‌ی مهم: واحد داخلی حرکت/موقعیت موجودیت‌ها (مثلاً Zombie و Projectile)
 * از قبل بر مبنای «۱۰۰ واحد = یک tile» نوشته شده (نگاه کنید به
 * Projectile.TILE_SIZE) و این کلاس آن منطق را تغییر نمی‌دهد. برای اینکه با
 * وجود اندازه‌ی واقعی/متغیر هر tile (که ممکن است دیگر ۱۰۰ نباشد) رسم موجودیت‌ها
 * درست روی خانه‌ها بنشیند، از scaleModelXToWorld/scaleModelYToWorld برای
 * تبدیل «واحد مدل» به «پیکسل دنیای رسم» استفاده کنید.
 */
public class HandleMapServices {

    public static final String GAME_PLAY_OBJECT_TYPE = "game play";
    public static final String TYPE_PROPERTY_KEY = "type";

    // واحد ثابت داخلی مدل (Projectile.TILE_SIZE / حدود حرکت Zombie): تغییر نمی‌کند
    public static final float MODEL_UNITS_PER_TILE = 100f;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer renderer;

    private float boardOriginX;
    private float boardOriginY;
    private float tileWidth;
    private float tileHeight;
    private Rectangle gamePlayBounds;   // مستطیل ۹×۵ اصلی (بدون ستون اسپاون)، مستقیماً از نقشه
    private Rectangle spawnColumnBounds; // ستون فرضی دهم، فقط برای اسپاون/حرکت زامبی، روی نقشه رسم نشده

    /**
     * نقشه‌ی جدید را لود می‌کند (و نقشه‌ی قبلی را در صورت وجود آزاد می‌کند)،
     * سپس هندسه‌ی صفحه (اندازه‌ی tile و نقطه‌ی شروع) را از روی مستطیل
     * «type=game play» محاسبه می‌کند.
     *
     * @param internalPath مسیر internal فایل .tmx (مثلاً "Maps/game_map.tmx")
     * @param batch        SpriteBatch مشترکِ همان دنیای بازی (GameView) تا رندر نقشه با همان
     *                     Batch و دوربین بقیه‌ی رسم هم‌مقیاس/هم‌رنگ بماند
     */
    public void loadMap(String internalPath, Batch batch) {
        dispose();
        tiledMap = new TmxMapLoader().load(internalPath);
        renderer = new OrthogonalTiledMapRenderer(tiledMap, batch);
        computeBoardGeometry();
    }

    private void computeBoardGeometry() {
        RectangleMapObject gamePlayObject = findGamePlayObject();
        if (gamePlayObject == null) {
            throw new IllegalStateException(
                    "نقشه‌ی Tiled فاقد آبجکت مستطیلی با پراپرتی type=\"" + GAME_PLAY_OBJECT_TYPE + "\" است");
        }

        Rectangle rect = gamePlayObject.getRectangle();
        gamePlayBounds = rect;

        boardOriginX = rect.x;
        boardOriginY = rect.y;
        tileWidth = rect.width / Game.PLAYABLE_COLS;
        tileHeight = rect.height / Game.ROWS;

        // ستون فرضی اسپاون: بلافاصله بعد از لبه‌ی راست مستطیل، به‌اندازه‌ی یک tile
        spawnColumnBounds = new Rectangle(rect.x + rect.width, rect.y, tileWidth, rect.height);
    }

    // بین همه‌ی لایه‌های آبجکتِ نقشه دنبال یک RectangleMapObject با type="game play" می‌گردد
    private RectangleMapObject findGamePlayObject() {
        for (MapLayer layer : tiledMap.getLayers()) {
            MapObjects objects = layer.getObjects();
            for (MapObject object : objects) {
                if (!(object instanceof RectangleMapObject)) continue;
                Object typeValue = object.getProperties().get(TYPE_PROPERTY_KEY);
                if (typeValue != null && GAME_PLAY_OBJECT_TYPE.equalsIgnoreCase(String.valueOf(typeValue))) {
                    return (RectangleMapObject) object;
                }
            }
        }
        return null;
    }

    // ==================================================================
    //  هندسه‌ی صفحه — دیگر هیچ عددی هاردکد نیست، همه از روی نقشه محاسبه می‌شوند
    // ==================================================================

    public float getTileWidth() {
        return tileWidth;
    }

    public float getTileHeight() {
        return tileHeight;
    }

    public float getBoardOriginX() {
        return boardOriginX;
    }

    public float getBoardOriginY() {
        return boardOriginY;
    }

    public Rectangle getGamePlayBounds() {
        return gamePlayBounds;
    }

    public Rectangle getSpawnColumnBounds() {
        return spawnColumnBounds;
    }

    // نقطه‌ی x شروعِ ستونِ col (۰ تا Game.PLAYABLE_COLS-1 داخل مستطیل، Game.PLAYABLE_COLS خودِ ستون فرضی اسپاون)
    public float xForCol(int col) {
        return boardOriginX + col * tileWidth;
    }

    // عرض کل صفحه‌ی اصلی (۹ تایل، بدون ستون اسپاون) — دقیقاً برابر با عرض مستطیل روی نقشه
    public float getBoardWidth() {
        return Game.PLAYABLE_COLS * tileWidth;
    }

    // طول کل صفحه‌ی اصلی (۵ تایل) — دقیقاً برابر با طول مستطیل روی نقشه
    public float getBoardHeight() {
        return Game.ROWS * tileHeight;
    }

    // عرض کل صفحه به‌همراه ستون فرضی اسپاون (۱۰ تایل)
    public float getTotalWidthWithSpawnColumn() {
        return Game.TOTAL_COLS * tileWidth;
    }

    // تبدیل «واحد موقعیت مدل» (Projectile.TILE_SIZE / حرکت Zombie، ثابت و برابر ۱۰۰ به‌ازای هر tile)
    // به «پیکسل دنیای رسم» با اندازه‌ی واقعی/متغیر هر tile که از روی نقشه محاسبه شده
    public float scaleModelXToWorld(float modelX) {
        return modelX * (tileWidth / MODEL_UNITS_PER_TILE);
    }

    public float scaleModelYToWorld(float modelY) {
        return modelY * (tileHeight / MODEL_UNITS_PER_TILE);
    }

    // اسکیلِ رسمِ موجودیت‌ها (PAM) نسبت به اندازه‌ی واقعیِ تایل — طبقِ درخواستِ کاربر، این تنها
    // جایی در کل پروژه است که هنوز مستقیماً MODEL_UNITS_PER_TILE را برای مقیاسِ بصری می‌خواند؛
    // همه‌ی انیمیتورها (Plant/Zombie/Obstacle/Collectible/Projectile/LawnMover/IceWind) باید
    // دقیقاً از همین دو متد استفاده کنند، نه اینکه خودشان دوباره tileWidth/MODEL_UNITS_PER_TILE
    // را حساب کنند — این‌طوری اگر فردا اندازه‌ی تایل تغییر کند، فقط همین‌جا لازم است عوض شود
    public float getEntityScaleX() {
        return tileWidth / MODEL_UNITS_PER_TILE;
    }

    public float getEntityScaleY() {
        return tileHeight / MODEL_UNITS_PER_TILE;
    }

    // ==================================================================
    //  رندر / منابع
    // ==================================================================

    public OrthogonalTiledMapRenderer getRenderer() {
        return renderer;
    }

    public TiledMap getTiledMap() {
        return tiledMap;
    }

    // اندازه‌ی واقعیِ پیکسلیِ کلِ نقشه (نه فقط مستطیلِ game play) — از پراپرتی‌های استانداردِ
    // Tiled (width/height به تعداد tile و tilewidth/tileheight به پیکسل) خوانده می‌شود. این برای
    // این است که دوربینِ GameView دقیقاً هم‌اندازه‌ی خودِ نقشه ساخته شود و هیچ‌وقت فضای خارج از
    // لبه‌های نقشه را نشان ندهد. اگر نقشه هنوز لود نشده یا فاقدِ این پراپرتی‌های استاندارد باشد،
    // صفر برمی‌گردد (فراخوان باید در آن صورت به یک اندازه‌ی پیش‌فرض برگردد)
    public float getMapPixelWidth() {
        if (tiledMap == null) return 0f;
        Integer widthInTiles = tiledMap.getProperties().get("width", Integer.class);
        Integer tileWidthPx = tiledMap.getProperties().get("tilewidth", Integer.class);
        if (widthInTiles == null || tileWidthPx == null) return 0f;
        return widthInTiles * tileWidthPx;
    }

    public float getMapPixelHeight() {
        if (tiledMap == null) return 0f;
        Integer heightInTiles = tiledMap.getProperties().get("height", Integer.class);
        Integer tileHeightPx = tiledMap.getProperties().get("tileheight", Integer.class);
        if (heightInTiles == null || tileHeightPx == null) return 0f;
        return heightInTiles * tileHeightPx;
    }

    public void dispose() {
        if (renderer != null) {
            renderer.dispose();
            renderer = null;
        }
        if (tiledMap != null) {
            tiledMap.dispose();
            tiledMap = null;
        }
    }
}
