package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.TileType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * کلاس مسئول رندرِ انیمیشنِ تایل‌های خاص (ویژه) که در فصل‌های مختلف ماجراجویی مشخص می‌شوند:
 *  - SLIPPERY_UP   : خانه‌های لیزِ رو به بالا   (فصل غارهای یخی      - FrozenCavesChapter، Tile.getSlipDirection() == UP)
 *  - SLIPPERY_DOWN : خانه‌های لیزِ رو به پایین  (فصل غارهای یخی      - FrozenCavesChapter، Tile.getSlipDirection() == DOWN)
 *  - NECROMANCY    : خانه‌های نکرومنسی         (فصل قرون تاریک      - DarkAgesChapter)
 *  - LOW_BEACH     : ساحل‌های پست              (فصل ساحل موج‌دار    - BigWaveBeachChapter، پرچمِ Tile.isLowBeach())
 *
 * طبق قرارداد این پروژه (مثل PlantAnimator/ObstacleAnimator)، هر نوع تایلِ خاص دقیقاً یک
 * فایل PAM و یک کلیپِ انیمیشن دارد. مسیر فایل PAM و نامِ کلیپِ هرکدام را در بخشِ TODO زیر
 * (متد getPamPathFor / getClipNameFor) جداگانه وارد کنید. توجه کنید خانه‌ی لیز دو حالتِ جداگانه
 * (رو به بالا / رو به پایین) دارد که هرکدام انیمیشنِ مستقلِ خودشان را دارند.
 */
public class TileAnimator {

    // نوع‌های تایلِ خاصی که این انیمیتور پشتیبانی می‌کند.
    // توجه: LOW_BEACH یک TileType نیست (پرچمِ جداگانه‌ی Tile.isLowBeach() است)، برای همین
    // این enum مخصوصِ خودِ انیمیتور تعریف شده، نه استفاده‌ی مستقیم از TileType.
    // SLIPPERY به دو حالتِ SLIPPERY_UP/SLIPPERY_DOWN تفکیک شده چون بسته به جهتِ لیزخوردن
    // (Tile.getSlipDirection())، انیمیشنِ متفاوتی نمایش داده می‌شود.
    public enum SpecialTileKind {
        SLIPPERY_UP,
        SLIPPERY_DOWN,
        NECROMANCY,
        LOW_BEACH
    }

    // کش کلیپ‌های لودشده — هر کدام از این سه نوع حداکثر یک ClipRef دارد
    private final Map<SpecialTileKind, ClipRef> clips = new EnumMap<>(SpecialTileKind.class);

    // =================================================================
    // TODO: انیمیشنِ ساحلِ پست از یک تایل خیلی بزرگ‌تر است؛ این ضریب (علاوه بر اسکیلِ
    // هم‌اندازه‌سازی با خودِ تایل که در BoardAnimator انجام می‌شود) برای کوچک کردنِ این
    // انیمیشن است. فعلاً روی اسکیلِ ۱ (یعنی بدونِ کوچک کردنِ اضافه) گذاشته شده تا خودتان
    // با تست کردن کم‌کم پایینش بیاورید تا طولش کمی کمتر از طولِ یک تایل بشود.
    // =================================================================
    private static final float LOW_BEACH_ANIMATION_SCALE = 0.4f;

    private final PamPlayer pamPlayer;

    public TileAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllTileAnimations();
    }

    // =================================================================
    // TODO: مسیرِ دقیقِ فایل PAM و نامِ کلیپِ انیمیشنِ هر تایلِ خاص را اینجا وارد کنید.
    // هر کدام از این سه تایل کلاً یک فایل PAM و یک انیمیشن (یک کلیپ) دارند.
    // اگر برای یکی از آن‌ها هنوز آدرس ندارید، همان‌طور null بگذارید تا فقط همان یکی
    // غیرفعال بماند و بقیه‌ی بازی کرش نکند.
    // =================================================================
    private String getPamPathFor(SpecialTileKind kind) {
        switch (kind) {
            case SLIPPERY_UP:
                return "768/FULL/EFFECTS/TILESLIDER_ICEAGE_UP/TILESLIDER_ICEAGE_UP.PAM";
            case SLIPPERY_DOWN:
                return "768/FULL/EFFECTS/TILESLIDER_ICEAGE_DOWN/TILESLIDER_ICEAGE_DOWN.PAM";
            case NECROMANCY:
                return "768/FULL/EFFECTS/SCORCHED_EARTH_TILE/SCORCHED_EARTH_TILE.PAM";
            case LOW_BEACH:
                return "768/FULL/WORLDMAP/BEACH/ANIM20/ANIM20.PAM";
            default:
                return null;
        }
    }

    private String getClipNameFor(SpecialTileKind kind) {
        switch (kind) {
            case SLIPPERY_UP, SLIPPERY_DOWN, LOW_BEACH:
                return "idle";
            case NECROMANCY:
                return "animation2";
            default:
                return null;
        }
    }

    // بارگذاری اولیه‌ی هر سه انیمیشن در ابتدای بازی (مثل بقیه‌ی انیمیتورها - جلوگیری از افتِ فریم حین بازی)
    private void loadAllTileAnimations() {
        for (SpecialTileKind kind : SpecialTileKind.values()) {
            String pamPath = getPamPathFor(kind);
            String clipName = getClipNameFor(kind);
            if (pamPath == null || clipName == null) continue;

            try {
                pamPlayer.loadSync(pamPath);
            } catch (Exception e) {
                // مسیر خراب یا فایل موجود نیست — فقط همین یک نوعِ تایل رد می‌شود، نه کل بازی
                Gdx.app.error("TileAnimator", "Could not load PAM for " + kind + ": " + pamPath, e);
                continue;
            }

            ClipRef clip = tryGetClip(pamPath, clipName);
            if (clip != null) {
                clips.put(kind, clip);
            } else {
                Gdx.app.error("TileAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                        + kind + ": " + pamPath);
            }
        }
    }

    // گرفتن امن کلیپ: اگر PAM آن کلیپ را نداشته باشد null برمی‌گردد (بدون کرش)
    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            return null;
        }
    }

    // آیا انیمیشنِ این نوعِ تایلِ خاص با موفقیت لود شده است؟
    public boolean hasAnimationFor(SpecialTileKind kind) {
        return clips.get(kind) != null;
    }

    // تشخیصِ نوع(های) تایلِ خاصِ یک Tile، دقیقاً طبق همان فیلدهایی که در models/gameChapters
    // (FrozenCavesChapter -> TileType.SLIPPERY ، DarkAgesChapter -> TileType.NECROMANCY ،
    // BigWaveBeachChapter از طریق WaterWaveStrategy -> Tile.setLowBeach(true)) تنظیم می‌شوند.
    // خروجی لیست است چون تئوریاً یک تایل می‌تواند هم‌زمان بیش از یک نوع را داشته باشد
    // (مثلاً ساحلِ پست روی یک تایلِ WATER/NORMAL، مستقل از TileType).
    private List<SpecialTileKind> resolveKinds(Tile tile) {
        List<SpecialTileKind> kinds = new ArrayList<>();
        if (tile.getType() == TileType.SLIPPERY) {
            // جهتِ لیزخوردن، تعیین‌کننده‌ی اینکه کدام یک از دو انیمیشنِ SLIPPERY_UP/SLIPPERY_DOWN
            // نمایش داده شود؛ اگر جهت هیچ‌کدام از این دو نبود (مثلاً null)، هیچ انیمیشنی رسم نمی‌شود.
            Direction slipDirection = tile.getSlipDirection();
            if (slipDirection == Direction.UP) {
                kinds.add(SpecialTileKind.SLIPPERY_UP);
            } else if (slipDirection == Direction.DOWN) {
                kinds.add(SpecialTileKind.SLIPPERY_DOWN);
            }
        }
        if (tile.getType() == TileType.NECROMANCY) kinds.add(SpecialTileKind.NECROMANCY);
        if (tile.isLowBeach()) kinds.add(SpecialTileKind.LOW_BEACH);
        return kinds;
    }

    /**
     * رسمِ انیمیشنِ تایل، اگر این Tile از انواعِ خاص باشد و انیمیشنش لود شده باشد.
     * باید زیرِ موجودیت‌های روی تایل (قبر/بشکه/گیاه/زامبی) و روی پس‌زمینه‌ی نقشه صدا زده شود،
     * چون این انیمیشن بخشی از ظاهرِ خودِ زمین است، نه یک موجودیتِ رویِ آن — دقیقاً مثل جایی که
     * GameView قبلاً renderTileObstacles/renderTilePlants را به ازای هر خانه صدا می‌زند.
     */
    public void drawTile(Batch batch, Tile tile, float stateTime, float x, float y) {
        for (SpecialTileKind kind : resolveKinds(tile)) {
            ClipRef clip = clips.get(kind);
            if (clip == null) continue;
            drawClipForKind(batch, kind, clip, stateTime, x, y);
        }
    }

    /** رسمِ مستقیم با نوعِ مشخص، برای وقتی خودتان (بدونِ تشخیصِ خودکار از روی Tile) نوع را می‌دهید. */
    public void drawTileKind(Batch batch, SpecialTileKind kind, float stateTime, float x, float y) {
        ClipRef clip = clips.get(kind);
        if (clip == null) return;
        drawClipForKind(batch, kind, clip, stateTime, x, y);
    }

    // رسمِ یک کلیپ برای یک نوعِ مشخص، با اعمالِ ضریبِ اندازه‌ی مخصوصِ همان نوع (اگر لازم باشد) دورِ
    // همان نقطهِ x,y — علاوه بر اسکیلِ هم‌اندازه‌سازی با تایل که در BoardAnimator اعمال می‌شود
    private void drawClipForKind(Batch batch, SpecialTileKind kind, ClipRef clip, float stateTime, float x, float y) {
        float extraScale = getExtraScaleFor(kind);
        boolean needsExtraScale = Math.abs(extraScale - 1f) > 0.001f;

        Matrix4 oldTransform = null;
        if (needsExtraScale) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                    .translate(x, y, 0)
                    .scale(extraScale, extraScale, 1f)
                    .translate(-x, -y, 0));
        }

        pamPlayer.draw(batch, clip, stateTime, x, y, true);

        if (needsExtraScale) {
            batch.setTransformMatrix(oldTransform);
        }
    }

    // ضریبِ اضافه‌ی اندازه‌ی مخصوصِ هر نوع، مستقل از اسکیلِ هم‌اندازه‌سازی با تایل (فقط LOW_BEACH فعلاً
    // ضریبی غیرِ ۱ دارد، چون انیمیشنش ذاتیً بزرگ‌تر از یک تایل طراحی شده).
    // توجه: برای تغییرِ اندازه‌ی LOW_BEACH، فقط مقدارِ ثابتِ LOW_BEACH_ANIMATION_SCALE در بالای همین
    // فایل را عوض کنید؛ عددِ «return 1f» زیر مخصوصِ همه‌ی نوع‌های دیگر (SLIPPERY_UP/DOWN، NECROMANCY)
    // است و تغییرِ آن هیچ اثری روی اندازه‌ی LOW_BEACH ندارد.
    private float getExtraScaleFor(SpecialTileKind kind) {
        if (kind == SpecialTileKind.LOW_BEACH) return LOW_BEACH_ANIMATION_SCALE;
        return 1f;
    }

    /** آیا این Tile حداقل یک نوعِ خاصِ دارایِ انیمیشنِ لودشده است؟ (برای رد کردنِ سریعِ تایل‌های عادی) */
    public boolean hasAnyAnimation(Tile tile) {
        for (SpecialTileKind kind : resolveKinds(tile)) {
            if (clips.get(kind) != null) return true;
        }
        return false;
    }
}
