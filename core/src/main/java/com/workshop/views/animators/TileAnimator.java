package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.TileType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * کلاس مسئول رندرِ انیمیشنِ تایل‌های خاص (ویژه) که در فصل‌های مختلف ماجراجویی مشخص می‌شوند:
 *  - SLIPPERY   : خانه‌های لیز              (فصل غارهای یخی      - FrozenCavesChapter)
 *  - NECROMANCY : خانه‌های نکرومنسی         (فصل قرون تاریک      - DarkAgesChapter)
 *  - LOW_BEACH  : ساحل‌های پست              (فصل ساحل موج‌دار    - BigWaveBeachChapter، پرچمِ Tile.isLowBeach())
 *
 * طبق قرارداد این پروژه (مثل PlantAnimator/ObstacleAnimator)، هر نوع تایلِ خاص دقیقاً یک
 * فایل PAM و یک کلیپِ انیمیشن دارد. مسیر فایل PAM و نامِ کلیپِ هرکدام را در بخشِ TODO زیر
 * (متد getPamPathFor / getClipNameFor) جداگانه وارد کنید.
 */
public class TileAnimator {

    // نوع‌های تایلِ خاصی که این انیمیتور پشتیبانی می‌کند.
    // توجه: LOW_BEACH یک TileType نیست (پرچمِ جداگانه‌ی Tile.isLowBeach() است)، برای همین
    // این enum مخصوصِ خودِ انیمیتور تعریف شده، نه استفاده‌ی مستقیم از TileType.
    public enum SpecialTileKind {
        SLIPPERY,
        NECROMANCY,
        LOW_BEACH
    }

    // کش کلیپ‌های لودشده — هر کدام از این سه نوع حداکثر یک ClipRef دارد
    private final Map<SpecialTileKind, ClipRef> clips = new EnumMap<>(SpecialTileKind.class);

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
            case SLIPPERY:
                // TODO: آدرس فایلِ PAM انیمیشنِ خانه‌ی لیز را اینجا وارد کنید
                return null;
            case NECROMANCY:
                // TODO: آدرس فایلِ PAM انیمیشنِ خانه‌ی نکرومنسی را اینجا وارد کنید
                return null;
            case LOW_BEACH:
                // TODO: آدرس فایلِ PAM انیمیشنِ ساحلِ پست را اینجا وارد کنید
                return null;
            default:
                return null;
        }
    }

    private String getClipNameFor(SpecialTileKind kind) {
        switch (kind) {
            case SLIPPERY:
                // TODO: نامِ کلیپِ انیمیشنِ خانه‌ی لیز را اینجا وارد کنید (مثلاً "idle")
                return null;
            case NECROMANCY:
                // TODO: نامِ کلیپِ انیمیشنِ خانه‌ی نکرومنسی را اینجا وارد کنید
                return null;
            case LOW_BEACH:
                // TODO: نامِ کلیپِ انیمیشنِ ساحلِ پست را اینجا وارد کنید
                return null;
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
        if (tile.getType() == TileType.SLIPPERY) kinds.add(SpecialTileKind.SLIPPERY);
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
            pamPlayer.draw(batch, clip, stateTime, x, y, true);
        }
    }

    /** رسمِ مستقیم با نوعِ مشخص، برای وقتی خودتان (بدونِ تشخیصِ خودکار از روی Tile) نوع را می‌دهید. */
    public void drawTileKind(Batch batch, SpecialTileKind kind, float stateTime, float x, float y) {
        ClipRef clip = clips.get(kind);
        if (clip == null) return;
        pamPlayer.draw(batch, clip, stateTime, x, y, true);
    }

    /** آیا این Tile حداقل یک نوعِ خاصِ دارایِ انیمیشنِ لودشده است؟ (برای رد کردنِ سریعِ تایل‌های عادی) */
    public boolean hasAnyAnimation(Tile tile) {
        for (SpecialTileKind kind : resolveKinds(tile)) {
            if (clips.get(kind) != null) return true;
        }
        return false;
    }
}
