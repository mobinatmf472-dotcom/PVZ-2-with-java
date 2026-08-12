package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.PlantFoodDrop;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.enums.PlantFoodDropState;
import com.workshop.models.gameModels.enums.SunState;
import com.workshop.models.gameModels.enums.SunType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن آیتم‌های قابل جمع‌آوری (خورشید و غذای گیاه).
 */
public class CollectibleAnimator {

    // =================================================================
    // TODO (نام کلیپ‌ها):
    // طراحان فایل PAM برای هر انیمیشن یک اسم می‌گذارند.
    // مثلاً خورشید وقتی از آسمان می‌افتد ممکن است اسم کلیپش "fall" یا "spawn" باشد
    // و وقتی روی زمین می‌تپد اسمش "idle" یا "pulse" باشد.
    // شما باید با ابزار PAM Viewer فایل خورشید را باز کنید، نام دقیق این دو حالت را پیدا کنید
    // و جایگزین مقادیر زیر کنید. (اگر در فایل PAM فقط یک انیمیشن کلیپ وجود داشت، هر دو را همان اسم بگذارید).
    // =================================================================
    private static final String CLIP_FALL = "spawn"; // انیمیشن افتادن از آسمان
    private static final String CLIP_IDLE = "idle";  // انیمیشن تپیدن روی زمین

    // کش کردن انیمیشن‌های خورشید به تفکیک نوع (نرمال، بزرگ، رادیواکتیو)
    private final Map<SunType, Map<String, ClipRef>> sunAnimations = new HashMap<>();

    // کش کردن انیمیشن غذای گیاه (چون فقط یک نوع است، نیازی به Map تودرتو نیست)
    private final Map<String, ClipRef> plantFoodAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;

    public CollectibleAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        // ۱. لود کردن انیمیشن‌های انواع خورشید
        for (SunType type : SunType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();
            String pamPath = getPamPathForSun(type);

            if (pamPath != null) {
                try {
                    pamPlayer.loadSync(pamPath);
                } catch (Exception e) {
                    Gdx.app.error("CollectibleAnimator", "Could not load PAM for SUN " + type, e);
                    continue;
                }

                ClipRef fallClip = tryGetClip(pamPath, CLIP_FALL);
                if (fallClip != null) clips.put(CLIP_FALL, fallClip);

                ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
                if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

                sunAnimations.put(type, clips);
            }
        }

        // ۲. لود کردن انیمیشن غذای گیاه
        String foodPamPath = getPamPathForPlantFood();
        if (foodPamPath != null) {
            try {
                pamPlayer.loadSync(foodPamPath);

                ClipRef fallClip = tryGetClip(foodPamPath, CLIP_FALL);
                if (fallClip != null) plantFoodAnimations.put(CLIP_FALL, fallClip);

                ClipRef idleClip = tryGetClip(foodPamPath, CLIP_IDLE);
                if (idleClip != null) plantFoodAnimations.put(CLIP_IDLE, idleClip);

            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for PLANT_FOOD", e);
            }
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null; // اگر کلیپ در فایل نبود، کرش نمی‌کند
        }
    }

    /**
     * رسم موجودیت خورشید در هر فریم.
     */
    public void drawSun(Batch batch, Sun sun, float stateTime, float x, float y) {
        // اگر جمع شده یا از بین رفته، نباید رسم شود[cite: 12, 15]
        if (sun.getSunState() == SunState.COLLECTED) return;

        Map<String, ClipRef> clips = sunAnimations.get(sun.getSunType());
        if (clips == null) return;

        // تشخیص انیمیشن بر اساس وضعیت روی زمین بودن یا در حال سقوط بودن[cite: 12, 15]
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;

        ClipRef clip = clips.getOrDefault(clipKey, clips.get(CLIP_IDLE));
        if (clip == null) return;

        pamPlayer.draw(batch, clip, stateTime, x, y, true, null);
    }

    /**
     * رسم موجودیت غذای گیاه در هر فریم.
     */
    public void drawPlantFood(Batch batch, PlantFoodDrop food, float stateTime, float x, float y) {
        // اگر جمع شده است، نباید رسم شود[cite: 13]
        if (food.getState() == PlantFoodDropState.COLLECTED) return;

        // تشخیص انیمیشن بر اساس وضعیت[cite: 13]
        String clipKey = (food.getState() == PlantFoodDropState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;

        ClipRef clip = plantFoodAnimations.getOrDefault(clipKey, plantFoodAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        pamPlayer.draw(batch, clip, stateTime, x, y, true, null);
    }

    // =================================================================
    // TODO (مسیر فایل‌های PAM):
    // شما باید در پوشه assets بازی خود بگردید و مسیر فایل‌های .PAM مربوط به
    // خورشید (در اندازه‌های مختلف) و غذای گیاه را پیدا کنید.
    // سپس آن مسیر را دقیقاً به شکل یک رشته (String) جایگزین کلمه null کنید.
    // =================================================================

    private String getPamPathForSun(SunType type) {
        switch (type) {
            case NORMAL:
                // مسیر خورشید معمولی (۲۵ امتیازی)
                return null;
            case SPECIAL:
                // مسیر خورشید بزرگ (۵۰ امتیازی)
                return null;
            case RADIO_ACTIVE:
                // مسیر خورشید رادیواکتیو (در صورت وجود)
                // اگر فایل جداگانه‌ای ندارد، می‌توانید همان مسیر NORMAL را ریترن کنید
                // و بعداً با یک Tint رنگ آن را در کد تغییر دهید.
                return null;
            default:
                return null;
        }
    }

    private String getPamPathForPlantFood() {
        // مسیر فایل PAM مربوط به برگ سبز رنگ غذای گیاه
        return null;
    }
}
