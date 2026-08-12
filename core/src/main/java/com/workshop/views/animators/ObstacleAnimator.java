package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.enums.IntegrityState;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن موانع ثابت محیطی مثل قبر و دبه.
 */
public class ObstacleAnimator {

    // اسم کلیپ ها
    private static final String CLIP_IDLE = "idle";

    // انیمیشن بیرون آمدن از زمین (مخصوص قبر در زمان اسپاون)
    private static final String CLIP_SPAWN = "spawn";

    // =================================================================
    // TODO: نام لایه‌های ظاهری (Parts) در فایل PAM را اینجا وارد کنید.
    // این نام‌ها باید دقیقاً با نام لایه‌ها در فایل PAM قبر و دبه تطابق داشته باشند.
    // =================================================================
    private static final String GRAVE_PART_INTACT = null; // مثلاً "grave_norm"
    private static final String GRAVE_PART_DMG = null;    // مثلاً "grave_dmg1"
    private static final String GRAVE_PART_CRIT = null;   // مثلاً "grave_dmg2"

    private static final String BARREL_PART_INTACT = null;
    private static final String BARREL_PART_DMG = null;
    private static final String BARREL_PART_CRIT = null;

    private final Map<String, Map<String, ClipRef>> obstacleAnimations = new HashMap<>();
    private final PamPlayer pamPlayer;

    public ObstacleAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        String[] obstacleTypes = {"GRAVE", "BARREL"};
        for (String type : obstacleTypes) {
            Map<String, ClipRef> clips = new HashMap<>();
            String pamPath =null;// getPamPathForObstacle(type);

            if (pamPath != null) {
                try {
                    pamPlayer.loadSync(pamPath);
                } catch (Exception e) {
                    Gdx.app.error("ObstacleAnimator", "Could not load PAM for " + type, e);
                    continue;
                }

                ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
                if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

                ClipRef spawnClip = tryGetClip(pamPath, CLIP_SPAWN);
                if (spawnClip != null) clips.put(CLIP_SPAWN, spawnClip);

                obstacleAnimations.put(type, clips);
            }
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * رسم موجودیت قبر.
     */
    public void drawGrave(Batch batch, Grave grave, String state, float stateTime, float x, float y) {
        if (grave.getHp() <= 0) return; // اگر از بین رفته رسم نشود[cite: 10]

        // ساخت مپ ویزیبیلیتی بر اساس استیت مدل[cite: 10]
        Map<String, Boolean> visibilityMap = buildVisibilityMap(
            grave.getIntegrityState(),
            GRAVE_PART_INTACT, GRAVE_PART_DMG, GRAVE_PART_CRIT
        );

        drawObstacleInternal(batch, "GRAVE", state, stateTime, x, y, visibilityMap);
    }

    /**
     * رسم موجودیت دبه (بشکه).
     */
    public void drawBarrel(Batch batch, Barrel barrel, String state, float stateTime, float x, float y) {
        if (barrel.getHp() <= 0) return; // اگر از بین رفته رسم نشود[cite: 11]

        // ساخت مپ ویزیبیلیتی بر اساس استیت مدل[cite: 11]
        Map<String, Boolean> visibilityMap = buildVisibilityMap(
            barrel.getIntegrityState(),
            BARREL_PART_INTACT, BARREL_PART_DMG, BARREL_PART_CRIT
        );

        drawObstacleInternal(batch, "BARREL", state, stateTime, x, y, visibilityMap);
    }

    private void drawObstacleInternal(Batch batch, String type, String state, float stateTime, float x, float y, Map<String, Boolean> visibilityMap) {
        Map<String, ClipRef> clips = obstacleAnimations.get(type);
        if (clips == null) return;

        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        pamPlayer.draw(batch, clip, stateTime, x, y, true, visibilityMap);
    }

    /**
     * روشن کردن لایه مناسب بر اساس وضعیت سلامت مانع.
     */
    private Map<String, Boolean> buildVisibilityMap(IntegrityState state, String intactPart, String dmgPart, String critPart) {
        Map<String, Boolean> visibilityMap = new HashMap<>();

        // در صورت null بودن نام پارت‌ها (پر نشدن TODOها)، کتابخانه PAM خطا نمی‌دهد
        if (state == IntegrityState.INTACT && intactPart != null) {
            visibilityMap.put(intactPart, true);
        } else if (state == IntegrityState.DAMAGED && dmgPart != null) {
            visibilityMap.put(dmgPart, true);
        } else if (state == IntegrityState.CRITICALLY_DAMAGED && critPart != null) {
            visibilityMap.put(critPart, true);
        }

        return visibilityMap;
    }

    /**
     * متد مخصوص گرفتن مسیر فایل‌های PAM قبر بر اساس نوع پاداش (Bonus)
     */
    private String getPamPathForGrave(Grave.GraveBonus bonus) {
        if (bonus == null) return null;

        switch (bonus) {
            case NONE:
                // TODO: مسیر دقیق فایل PAM قبر معمولی را جایگزین null کنید
                return null;
            case SUN_50:
                // TODO: مسیر دقیق فایل PAM قبری که نشان خورشید دارد
                return null;
            case PLANT_FOOD:
                // TODO: مسیر دقیق فایل PAM قبری که نشان غذای گیاه (برگ) دارد
                return null;
            default:
                return null;
        }
    }

    /**
     * متد مخصوص گرفتن مسیر فایل PAM دبه (بشکه)
     */
    private String getPamPathForBarrel() {
        // TODO: مسیر دقیق فایل PAM دبه را جایگزین null کنید
        return null;
    }
}
