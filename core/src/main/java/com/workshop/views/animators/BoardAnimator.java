package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.BigWaveBeachChapter;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندرِ «کلیاتِ صفحه»: چیزهایی که مالِ یک تایلِ خاص به‌تنهایی نیستند بلکه به کلِ
 * زمین/فصل مربوط‌اند. سیم‌کشیِ TileAnimator عمداً به همین‌جا منتقل شده (نه GameView)؛ خودِ کلاس
 * TileAnimator حذف نشده و دست‌نخورده مانده، فقط GameView دیگر مستقیماً با آن کاری ندارد — GameView
 * فقط یک متد از این کلاس (drawBoard) را در هر فریم صدا می‌زند.
 *
 * ترتیبِ لایه‌ها داخل drawBoard (هرکدام از پایین به بالا روی هم می‌افتند):
 *   ۱) آبِ رویِ زمین (فصل Big Wave Beach) — یک انیمیشنِ یک‌تکه برای کلِ ناحیه‌ای که همین الان
 *      TileType.WATER است (نه به‌ازای هر تایل جدا)؛ اندازه‌اش با سطح فعلیِ آب (که با موج‌های
 *      زامبی در WaterWaveStrategy عوض می‌شود) عوض می‌شود.
 *   ۲) انیمیشنِ تایل‌های خاص (لیز/نکرومنسی/ساحل پست) از طریقِ TileAnimator — روی آبِ زمین
 *      می‌آید، یعنی مثلاً ساحل‌های پست روی آبِ زیرشان دیده می‌شوند.
 *   ۳) خطِ ساحلی/مرزِ دریا (فصل Big Wave Beach) — یک انیمیشنِ ثابت، وابسته به
 *      BigWaveBeachChapter.MAX_WATER_COLUMNS نه سطحِ فعلیِ آب، که روی همه‌چیزِ بالا می‌آید.
 */
public class BoardAnimator {

    // =================================================================
    // TODO: مسیر فایل PAM و نام کلیپِ خطِ ساحلی (مرزِ دریا) را اینجا وارد کنید.
    // =================================================================
    private static final String COASTLINE_PAM_PATH ="768/FULL/BACKGROUNDS/WATER_TIDE_LINE/WATER_TIDE_LINE.PAM";
    private static final String COASTLINE_CLIP_NAME = "idle";

    // =================================================================
    // TODO: خطِ ساحلی ذاتاً بزرگ‌تر از یک تایل طراحی شده (تقریباً کلِ عرضِ نقشه را می‌گیرد)؛ این
    // ضریب، علاوه بر کشیده‌شدنِ اولیه به‌اندازه‌ی هدف (یک تایل عرض × ارتفاعِ صفحه)، یک بارِ دیگر
    // به‌صورتِ یکنواخت (هم‌زمان روی طول و عرض) رویش ضرب می‌شود. فعلاً روی اسکیلِ ۱ (یعنی بدونِ
    // کوچک‌کردنِ اضافه) گذاشته شده؛ خودتان با تست کردن کم‌کم پایینش بیاورید تا طولش دقیقاً
    // به‌اندازه‌ی عرضِ کلِ صفحه‌ی شطرنجی بشود.
    // =================================================================
    private static final float COASTLINE_ANIMATION_SCALE = 0.25f;
    // =================================================================
    // TODO: مسیر فایل PAM و نام کلیپِ آبِ رویِ زمین (تکه‌زمینی که آب رویش هست) را اینجا وارد کنید.
    // =================================================================
    private static final String WATER_ON_LAND_PAM_PATH = "768/FULL/BACKGROUNDS/WATER_UNDERLAYER/WATER_UNDERLAYER.PAM";
    private static final String WATER_ON_LAND_CLIP_NAME = "Water";

    // =================================================================
    // برخلافِ خطِ ساحلی، اینجا نیازی به یک ضریبِ دستی نیست: چون گرافیکِ WATER_UNDERLAYER ذاتاً
    // بزرگ‌تر از پنجره‌ی چندتاییِ موردنیاز است، به‌جایِ «کوچک‌کردن» با یک عددِ حدسی، دقیقاً همان
    // عرضی که باید دیده شود (waterColumnCount × عرضِ یک تایل) را با Scissor از رویِ خودِ گرافیک
    // می‌بریم و می‌چسبانیم به لبه‌ی راستِ صفحه — یعنی همان‌جایی که ستون‌های آبیِ واقعی هم هستند.
    // این‌طوری نه کشیده/تحریف می‌شود و نه نیاز به تنظیمِ دستی دارد؛ اندازه‌اش همیشه خودکار و دقیقاً
    // هماهنگ با تعدادِ ستونِ واقعاً آبی می‌ماند (پیاده‌سازی در drawWaterOnLand پایین‌تر).
    // =================================================================

    private final PamPlayer pamPlayer;

    // سیم‌کشیِ TileAnimator از GameView به اینجا منتقل شده؛ خودِ کلاسِ TileAnimator عوض نشده
    private final TileAnimator tileAnimator;

    private ClipRef coastlineClip;
    private ClipRef waterOnLandClip;

    // این دو انیمیشن هرکدام فقط یک نمونه روی کلِ صفحه دارند (نه به‌ازای هر تایل)، برای همین
    // stateTime‌شان هم سراسری است، نه نگاشت‌شده روی موجودیت‌ها
    private float coastlineStateTime = 0f;
    private float waterOnLandStateTime = 0f;

    // stateTime تایل‌به‌تایل برای انیمیشنِ تایل‌های خاص — همان الگویی که قبلاً در GameView بود،
    // حالا اینجاست چون رندرِ تایل‌های خاص هم به این کلاس منتقل شده
    private final Map<Object, Float> tileStateTimes = new HashMap<>();

    public BoardAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        this.tileAnimator = new TileAnimator(pamPlayer);
        loadBoardAnimations();
    }

    private void loadBoardAnimations() {
        coastlineClip = loadClip(COASTLINE_PAM_PATH, COASTLINE_CLIP_NAME, "COASTLINE");
        waterOnLandClip = loadClip(WATER_ON_LAND_PAM_PATH, WATER_ON_LAND_CLIP_NAME, "WATER_ON_LAND");
    }

    // لود امن یک فایل PAM و گرفتنِ یک کلیپِ مشخص از آن (اگر مسیر/نامِ کلیپ null بود یا لود شکست
    // خورد یا کلیپ پیدا نشد، null برمی‌گرداند — بدون کرش، دقیقاً مثل بقیه‌ی انیمیتورها)
    private ClipRef loadClip(String pamPath, String clipName, String debugLabel) {
        if (pamPath == null || clipName == null) return null;

        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            Gdx.app.error("BoardAnimator", "Could not load PAM for " + debugLabel + ": " + pamPath, e);
            return null;
        }

        try {
            ClipRef clip = pamPlayer.getClip(pamPath, clipName);
            if (clip == null) {
                Gdx.app.error("BoardAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                        + debugLabel + ": " + pamPath);
            }
            return clip;
        } catch (Exception e) {
            Gdx.app.error("BoardAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                    + debugLabel + ": " + pamPath, e);
            return null;
        }
    }

    /**
     * تنها متدی که GameView باید در هر فریم صدا بزند: کلِ رسمِ «صفحه» (آبِ زمین، تایل‌های خاص،
     * خطِ ساحلی) را با ترتیبِ درست انجام می‌دهد. GameView دیگر مستقیماً با TileAnimator کاری
     * ندارد؛ سیم‌کشی‌اش کاملاً داخلِ همین کلاس است.
     *
     * @param viewport ویوپورتِ همان دنیای مجازی که GameView با آن رسم می‌کند — فقط برای محاسبه‌ی
     *                 صحیحِ ناحیه‌ی Scissor (بریدنِ رسم به مرزِ دقیقِ صفحه‌ی شطرنجی) لازم است؛ هیچ‌جای
     *                 دیگری از این کلاس تغییری نمی‌کند.
     */
    public void drawBoard(Batch batch, CurrentGameData gameData, HandleMapServices mapServices,
                           Viewport viewport, float delta) {
        Tile[][] board = gameData.getGamePlay();

        // خطِ ساحلی با Scissor به مرزِ دقیقِ صفحه‌ی شطرنجی (ROWS در PLAYABLE_COLS) بریده می‌شود؛ چون
        // این انیمیشنِ پس‌زمینه‌ای (BACKGROUND) است و اندازه‌ی ذاتی‌اش لزوماً دقیقاً هم‌اندازه‌ی تعدادِ
        // تایلِ موردنظر نیست. آبِ رویِ زمین هم مشابهش با Scissor بریده می‌شود، ولی چون اندازه‌ی
        // موردنیازش (تعدادِ ستونِ آبی) در هر فریم فرق می‌کند، خودش داخلِ drawWaterOnLand این کار را با
        // یک ناحیه‌ی Scissor مخصوصِ خودش (نه کلِ صفحه) انجام می‌دهد. تایل‌های خاص (مرحله‌ی ۲) نیازی
        // به برش ندارند چون هرکدام به‌ازای دقیقاً همان یک تایل رسم می‌شوند.
        drawWaterOnLand(batch, board, mapServices, viewport, delta); // ۱) زیرِ همه چیز — خودش فقط همان چند ستونِ آبی را نشان می‌دهد
        drawTileAnimations(batch, board, mapServices, delta); // ۲) رویِ آب، زیرِ موانع/گیاهان/زامبی‌ها
        runClippedToBoard(batch, mapServices, viewport, () -> drawCoastline(batch, mapServices, delta));             // ۳) رویِ همه چیزِ بالا
    }

    // اجرای یک عملِ رسم فقط داخلِ مستطیلِ دقیقِ صفحه‌ی شطرنجی (بدونِ ستونِ اسپاون)؛ هرچیزی که این
    // عمل بخواهد بیرونِ این مستطیل رسم کند، برش می‌خورد و دیده نمی‌شود (بک‌گراندِ عادیِ نقشه از زیرش
    // معلوم می‌ماند). این کار مستقل از اندازه‌ی واقعیِ هنریِ کلیپِ PAM است، پس لازم نیست بدانیم
    // خودِ فایلِ PAM چه‌قدر بزرگ طراحی شده.
    private void runClippedToBoard(Batch batch, HandleMapServices mapServices, Viewport viewport, Runnable drawAction) {
        runClippedToRegion(batch, viewport,
                mapServices.getBoardOriginX(), mapServices.getBoardOriginY(),
                mapServices.getBoardWidth(), mapServices.getBoardHeight(), drawAction);
    }

    // مثلِ runClippedToBoard بالا، ولی به‌جایِ مرزِ کلِ صفحه، یک مستطیلِ دلخواه (مثلاً فقط همان چند
    // ستونی که این‌لحظه باید آبی دیده شوند) را به‌عنوانِ ناحیه‌ی Scissor می‌گیرد
    private void runClippedToRegion(Batch batch, Viewport viewport, float x, float y, float width, float height,
                                     Runnable drawAction) {
        Rectangle clipBounds = new Rectangle(x, y, width, height);
        Rectangle scissors = new Rectangle();
        ScissorStack.calculateScissors(viewport.getCamera(), viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight(), batch.getTransformMatrix(), clipBounds, scissors);

        batch.flush();
        ScissorStack.pushScissors(scissors);
        drawAction.run();
        batch.flush();
        ScissorStack.popScissors();
    }

    // ------------------------------------------------------------------
    // ۱) آبِ رویِ زمین — یک انیمیشنِ یک‌تکه روی کلِ ناحیه‌ای که همین الان TileType.WATER است
    // ------------------------------------------------------------------
    private void drawWaterOnLand(Batch batch, Tile[][] board, HandleMapServices mapServices, Viewport viewport,
                                  float delta) {
        if (waterOnLandClip == null) return;

        int firstWaterCol = findFirstWaterColumn(board);
        if (firstWaterCol < 0) return; // این لحظه هیچ ستونی آبی نیست

        float tileWidth = mapServices.getTileWidth(); // «عرضِ یک تایل»، یعنی همان x
        int waterColumnCount = Game.PLAYABLE_COLS - firstWaterCol;
        float widthWorld = waterColumnCount * tileWidth; // دقیقاً waterColumnCount×x، مثلاً 3x
        float heightWorld = Game.ROWS * mapServices.getTileHeight();

        // پنجره‌ای که باید دقیقاً همین‌قدر عرض داشته باشد، چسبیده به لبه‌ی راستِ صفحه‌ی شطرنجی —
        // همان‌جایی که ستون‌های آبیِ واقعی هستند
        float windowX = mapServices.getBoardOriginX() + mapServices.getBoardWidth() - widthWorld;
        float windowY = mapServices.getBoardOriginY();

        // نکته‌ی مهم: anchorX دیگر به مرکزِ پنجره (که با تغییرِ تعدادِ ستون‌های آبی جابه‌جا می‌شود)
        // وابسته نیست؛ به‌جایش همیشه یک نقطه‌ی ثابت روی گرافیک را نشان می‌دهد: دقیقاً لبه‌ی راستِ
        // صفحه (که با لبه‌ی راستِ پنجره هم یکی است، چون پنجره همیشه به همان‌جا چسبیده). با این‌کار،
        // هرچه پنجره (با موجِ زامبی) بزرگ/کوچک شود، لبه‌ی راستِ گرافیک همیشه ثابت/یکسان می‌ماند و هرچه
        // اضافه/کم می‌شود از سمتِ چپِ گرافیک است — یعنی برش همیشه سمتِ چپ اتفاق می‌افتد، نه راست.
        float anchorX = mapServices.getBoardOriginX() + mapServices.getBoardWidth();
        float anchorY = windowY + heightWorld / 2f;
        float scaleY = heightWorld / HandleMapServices.MODEL_UNITS_PER_TILE;

        waterOnLandStateTime += delta;

        // فقط رویِ ارتفاع کشیده می‌شود تا دقیقاً هم‌اندازه‌ی ارتفاعِ صفحه شود؛ رویِ عرض هیچ کشیدگی‌ای
        // اعمال نمی‌شود (scaleX=1f)، چون به‌جایِ کشیدن/کوچک‌کردنِ گرافیک، فقط یک بریدنِ (Scissor) دقیقاً
        // به‌اندازه‌ی widthWorld از رویِ آن گرفته می‌شود؛ همین یعنی هیچ‌وقت تحریف نمی‌شود و اندازه‌اش
        // خودکار با تعدادِ واقعیِ ستون‌های آبی هماهنگ می‌ماند
        runClippedToRegion(batch, viewport, windowX, windowY, widthWorld, heightWorld, () ->
                drawScaledClip(batch, waterOnLandClip, waterOnLandStateTime, anchorX, anchorY, 1f, scaleY));
    }

    // اولین ستونِ آبی (کمترین شماره‌ی ستون با TileType.WATER) را برمی‌گرداند، یا اگر هیچ‌کدام آبی
    // نبودند -۱. عمداً مستقیم از رویِ خودِ Tile.getType() می‌خواند (نه فیلدِ داخلیِ خصوصیِ
    // WaterWaveStrategy) تا این کلاس به هیچ استراتژیِ خاصی وابسته نباشد و فقط با دیدنِ نتیجه
    // کار کند؛ طبقِ WaterWaveStrategy.applyWaterLevel تمامِ ردیف‌های یک ستونِ آبی یکسان‌اند، برای
    // همین بررسیِ ردیفِ صفر کافی است
    private int findFirstWaterColumn(Tile[][] board) {
        for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
            Tile tile = board[0][col];
            if (tile != null && tile.getType() == TileType.WATER) {
                return col;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // ۲) انیمیشنِ تایل‌های خاص (لیز/نکرومنسی/ساحل پست) — همان TileAnimator قبلی؛ فقط سیم‌کشی‌اش
    //    از GameView به این کلاس منتقل شده
    // ------------------------------------------------------------------
    private void drawTileAnimations(Batch batch, Tile[][] board, HandleMapServices mapServices, float delta) {
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.TOTAL_COLS; col++) {
                Tile tile = board[row][col];
                if (tile == null || !tileAnimator.hasAnyAnimation(tile)) continue;

                float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
                float y = rowToY(mapServices, tile.getRow()) + mapServices.getTileHeight() / 2f;

                float scaleX = mapServices.getTileWidth() / HandleMapServices.MODEL_UNITS_PER_TILE;
                float scaleY = mapServices.getTileHeight() / HandleMapServices.MODEL_UNITS_PER_TILE;
                boolean needsScale = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;

                Matrix4 oldTransform = null;
                if (needsScale) {
                    oldTransform = batch.getTransformMatrix().cpy();
                    batch.setTransformMatrix(oldTransform.cpy()
                            .translate(x, y, 0)
                            .scale(scaleX, scaleY, 1f)
                            .translate(-x, -y, 0));
                }

                float stateTime = nextTileStateTime(tile, delta);
                tileAnimator.drawTile(batch, tile, stateTime, x, y);

                if (needsScale) {
                    batch.setTransformMatrix(oldTransform);
                }
            }
        }
    }

    private float nextTileStateTime(Tile tile, float delta) {
        float updated = tileStateTimes.getOrDefault(tile, 0f) + delta;
        tileStateTimes.put(tile, updated);
        return updated;
    }

    // ------------------------------------------------------------------
    // ۳) خطِ ساحلی — فقط در فصل Big Wave Beach، فقط وابسته به MAX_WATER_COLUMNS (نه سطحِ فعلیِ
    //    آب)؛ یعنی حتی اگر آب هنوز واقعاً تا آنجا نیامده باشد، این خط همیشه سرِ جایِ حداکثرِ
    //    پیشرویِ ممکنِ آب نشان داده می‌شود
    // ------------------------------------------------------------------
    private void drawCoastline(Batch batch, HandleMapServices mapServices, float delta) {
        if (coastlineClip == null) return;
        if (!isBigWaveBeachChapterActive()) return;

        // BigWaveBeachChapter.MAX_WATER_COLUMNS «تعداد ستون‌هایی که آب از آخرِ زمین می‌تواند جلو
        // بیاید» است، نه شماره‌ی ستون؛ پس دورترین ستونی که آب ممکن است به آن برسد این است:
        int furthestReachableWaterColumn = Game.PLAYABLE_COLS - BigWaveBeachChapter.MAX_WATER_COLUMNS;
        if (furthestReachableWaterColumn < 0 || furthestReachableWaterColumn >= Game.PLAYABLE_COLS) return;

        // مرز دقیقاً روی لبه‌ی بینِ آن ستون (دورترین جایی که آب ممکن است برسد) و ستونِ قبل از آن
        // (ستونی که آب هرگز به آن نمی‌رسد) قرار می‌گیرد. اندازه‌ی هدف فقط یک تایل عرض است؛ چون
        // خودِ تصویر ذاتیً از این بزرگ‌تر است (تقریباً هم‌اندازه‌ی عرضِ کلِ نقشه)، کوچک‌کردنِ نهایی
        // با ضریبِ COASTLINE_ANIMATION_SCALE انجام می‌شود (دقیقاً مثل LOW_BEACH_ANIMATION_SCALE در
        // TileAnimator) و شما با تست کردنِ آن را کم می‌کنید تا طولش دقیقاً به‌اندازه‌ی عرضِ صفحه‌ی
        // شطرنجی بشود.
        float heightWorld = Game.ROWS * mapServices.getTileHeight();
        float widthWorld = mapServices.getTileWidth();

        float x = mapServices.xForCol(furthestReachableWaterColumn)+15.0f;
        float y = mapServices.getBoardOriginY() + heightWorld / 2f;

        coastlineStateTime += delta;
        drawStretchedClip(batch, coastlineClip, coastlineStateTime, x, y, widthWorld, heightWorld, COASTLINE_ANIMATION_SCALE);
    }

    private boolean isBigWaveBeachChapterActive() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        return chapter instanceof BigWaveBeachChapter;
    }

    // ------------------------------------------------------------------
    // ابزارِ مشترک: رسمِ یک کلیپ با اندازه‌ی دلخواه (نه لزوماً یک تایل) با کشیدنِ ماتریسِ
    // ترنسفورمِ Batch دورِ نقطه‌ی anchor — همان تکنیکی که در GameView برای موانع/تایل‌های
    // تک‌خانه‌ای استفاده می‌شود؛ فرق اینجا این است که عرض/ارتفاعِ هدف دلخواه است (چند تایل)
    // ------------------------------------------------------------------
    private void drawStretchedClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                    float widthWorld, float heightWorld) {
        drawStretchedClip(batch, clip, stateTime, x, y, widthWorld, heightWorld, 1f);
    }

    // همانِ drawStretchedClip بالا، با یک ضریبِ یکسانِ اضافه (extraScale) که بعد از کشیده‌شدنِ
    // اولیه به اندازه‌ی هدف (widthWorld x heightWorld) روی هر دو محور ضرب می‌شود؛ برای
    // کلیپ‌هایی مثل خطِ ساحلی که ذاتاً بزرگ‌تر از اندازه‌ی هدف طراحی شده‌اند و باید دستی کوچک‌تر شوند.
    private void drawStretchedClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                    float widthWorld, float heightWorld, float extraScale) {
        float scaleX = (widthWorld / HandleMapServices.MODEL_UNITS_PER_TILE) * extraScale;
        float scaleY = (heightWorld / HandleMapServices.MODEL_UNITS_PER_TILE) * extraScale;
        drawScaledClip(batch, clip, stateTime, x, y, scaleX, scaleY);
    }

    // ابزارِ سطحِ پایین‌تر: رسمِ یک کلیپ با scaleX/scaleY مجزا و دلخواه دورِ نقطه‌ی anchor — برخلافِ
    // drawStretchedClip که هر دو محور را با یک هدفِ عرض/ارتفاعِ واحد می‌کشد، اینجا خودِ فراخوان
    // مستقیماً scaleX/scaleY را می‌دهد (مثلاً برایِ آبِ رویِ زمین که فقط رویِ محورِ Y کشیده می‌شود و
    // رویِ محورِ X دست‌نخورده می‌ماند، چون به‌جایش با Scissor بریده می‌شود)
    private void drawScaledClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                 float scaleX, float scaleY) {
        boolean needsScale = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;

        Matrix4 oldTransform = null;
        if (needsScale) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                    .translate(x, y, 0)
                    .scale(scaleX, scaleY, 1f)
                    .translate(-x, -y, 0));
        }

        pamPlayer.draw(batch, clip, stateTime, x, y, true);

        if (needsScale) {
            batch.setTransformMatrix(oldTransform);
        }
    }

    private float rowToY(HandleMapServices mapServices, int row) {
        return mapServices.getBoardOriginY() + (Game.ROWS - 1 - row) * mapServices.getTileHeight();
    }
}
