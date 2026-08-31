package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.PlantFoodDrop;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.enums.PlantFoodDropState;
import com.workshop.models.gameModels.enums.SunState;
import com.workshop.models.gameModels.enums.SunType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import java.util.HashMap;
import java.util.Map;

public class CollectibleAnimator {
    private static final String CLIP_FALL = "spawn";
    private static final String CLIP_IDLE = "idle";
    private static final float NORMAL_SUN_SCALE = 1f;
    private static final float SPECIAL_SUN_SCALE = 1.4f;
    private static final float RADIOACTIVE_SUN_SCALE = 1.6f;
    private static final Color NORMAL_SUN_TINT = Color.WHITE;
    private static final String RADIOACTIVE_SUN_PAM_PATH = "768/FULL/EFFECTS/SUN_BOMB/SUN_BOMB.PAM";
    private static final String RADIOACTIVE_SUN_CLIP_NAME = "animation";

    private final Map<String, ClipRef> sunAnimations = new HashMap<>();
    private final Map<String, Rectangle> sunBounds = new HashMap<>();
    private final Map<String, ClipRef> radioactiveSunAnimations = new HashMap<>();
    private final Map<String, Rectangle> radioactiveSunBounds = new HashMap<>();
    private Texture plantFoodImageTexture = null;
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public CollectibleAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        loadSunAnimations();
        loadRadioactiveSunAnimations();
        loadPlantFoodImage();
    }

    private void loadSunAnimations() {
        String sunPamPath = getPamPathForSun();
        if (sunPamPath != null) {
            try {
                pamPlayer.loadSync(sunPamPath);
                ClipMatch fallMatch = tryGetClipAnyWithName(sunPamPath, CLIP_FALL, "fall", "falling", "drop", "idle");
                if (fallMatch != null) {
                    sunAnimations.put(CLIP_FALL, fallMatch.clip);
                    cacheBounds(sunBounds, sunPamPath, CLIP_FALL, fallMatch.clipName);
                }
                ClipMatch idleMatch = tryGetClipAnyWithName(sunPamPath, CLIP_IDLE, "main", "animation", "spawn");
                if (idleMatch != null) {
                    sunAnimations.put(CLIP_IDLE, idleMatch.clip);
                    cacheBounds(sunBounds, sunPamPath, CLIP_IDLE, idleMatch.clipName);
                }
            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for SUN", e);
            }
        }
    }

    private void loadRadioactiveSunAnimations() {
        String radioactiveSunPamPath = getPamPathForRadioactiveSun();
        if (radioactiveSunPamPath != null) {
            try {
                pamPlayer.loadSync(radioactiveSunPamPath);
                ClipMatch fallMatch = tryGetClipAnyWithName(radioactiveSunPamPath, CLIP_FALL,
                    RADIOACTIVE_SUN_CLIP_NAME, "fall", "falling", "drop", "idle");
                if (fallMatch != null) {
                    radioactiveSunAnimations.put(CLIP_FALL, fallMatch.clip);
                    cacheBounds(radioactiveSunBounds, radioactiveSunPamPath, CLIP_FALL, fallMatch.clipName);
                }
                ClipMatch idleMatch = tryGetClipAnyWithName(radioactiveSunPamPath, CLIP_IDLE,
                    RADIOACTIVE_SUN_CLIP_NAME, "main", "animation", "spawn");
                if (idleMatch != null) {
                    radioactiveSunAnimations.put(CLIP_IDLE, idleMatch.clip);
                    cacheBounds(radioactiveSunBounds, radioactiveSunPamPath, CLIP_IDLE, idleMatch.clipName);
                }
            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for RADIOACTIVE SUN", e);
            }
        }
    }

    private void loadPlantFoodImage() {
        String imagePath = getImagePathForPlantFood();
        if (imagePath == null) return;
        try {
            FileHandle file = Gdx.files.internal(imagePath);
            if (file.exists()) {
                plantFoodImageTexture = new Texture(file);
            } else {
                Gdx.app.error("CollectibleAnimator", "Plant food image not found: " + imagePath);
            }
        } catch (Exception e) {
            Gdx.app.error("CollectibleAnimator", "Could not load image for PLANT_FOOD: " + imagePath, e);
        }
    }

    private static final class ClipMatch {
        final String clipName;
        final ClipRef clip;
        ClipMatch(String clipName, ClipRef clip) {
            this.clipName = clipName;
            this.clip = clip;
        }
    }

    private ClipMatch tryGetClipAnyWithName(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return new ClipMatch(name, clip);
        }
        return null;
    }

    private void cacheBounds(Map<String, Rectangle> boundsMap, String pamPath,
                             String canonicalKey, String actualClipName) {
        try {
            Rectangle bounds = pamPlayer.bounds(pamPath, actualClipName);
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                boundsMap.put(canonicalKey, bounds);
            }
        } catch (Exception e) {
            Gdx.app.error("CollectibleAnimator", "Could not read bounds for " + actualClipName + ": " + pamPath, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return clip;
        }
        return null;
    }

    public void drawSun(Batch batch, Sun sun, float stateTime, float delta, float x, float y) {
        if (sun.getSunState() == SunState.COLLECTED) return;
        if (sun.getSunType() == SunType.RADIO_ACTIVE) {
            drawRadioactiveSun(batch, sun, stateTime, x, y);
            return;
        }
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = sunAnimations.getOrDefault(clipKey, sunAnimations.get(CLIP_IDLE));
        float scale = resolveScaleForType(sun.getSunType());
        if (clip == null) {
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, scale);
            return;
        }
        String usedClipKey = sunAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = sunBounds.get(usedClipKey);
        drawTintedAndScaled(batch, clip, bounds, stateTime, x, y, NORMAL_SUN_TINT, scale, true);
    }

    private void drawRadioactiveSun(Batch batch, Sun sun, float stateTime, float x, float y) {
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = radioactiveSunAnimations.getOrDefault(clipKey, radioactiveSunAnimations.get(CLIP_IDLE));
        if (clip == null) {
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, RADIOACTIVE_SUN_SCALE);
            return;
        }
        String usedClipKey = radioactiveSunAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = radioactiveSunBounds.get(usedClipKey);
        drawTintedAndScaled(batch, clip, bounds, stateTime, x, y, NORMAL_SUN_TINT, RADIOACTIVE_SUN_SCALE, true);
    }

    private float resolveScaleForType(SunType type) {
        switch (type) {
            case SPECIAL:
                return SPECIAL_SUN_SCALE;
            case RADIO_ACTIVE:
                return RADIOACTIVE_SUN_SCALE;
            case NORMAL:
            default:
                return NORMAL_SUN_SCALE;
        }
    }

    private String getPamPathForRadioactiveSun() {
        return RADIOACTIVE_SUN_PAM_PATH;
    }

    private Texture fallbackSunTexture = null;

    private void drawFallbackSun(Batch batch, float x, float y, Color tint, float scale) {
        if (fallbackSunTexture == null) {
            int size = 48;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(1f, 0.85f, 0.1f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackSunTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        float drawSize = 48f * scale;
        Color oldColor = new Color(batch.getColor());
        batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        batch.draw(fallbackSunTexture, x - drawSize / 2f, y - drawSize / 2f, drawSize, drawSize);
        batch.setColor(oldColor);
    }

    private void drawTintedAndScaled(Batch batch, ClipRef clip, Rectangle bounds, float stateTime, float x, float y,
                                     Color tint, float scale, boolean applyTileScale) {
        Color oldColor = new Color(batch.getColor());
        batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        float baseScaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float baseScaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        float scaleX = applyTileScale ? baseScaleX * scale : scale;
        float scaleY = applyTileScale ? baseScaleY * scale : scale;
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
        batch.setColor(oldColor);
    }

    public void drawSunIcon(Batch batch, float stateTime, float x, float y, float scale) {
        ClipRef clip = sunAnimations.get(CLIP_IDLE);
        if (clip == null) {
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, scale);
            return;
        }
        drawTintedAndScaled(batch, clip, sunBounds.get(CLIP_IDLE), stateTime, x, y, NORMAL_SUN_TINT, scale, false);
    }

    public void drawPlantFood(Batch batch, PlantFoodDrop food, float stateTime, float x, float y) {
        if (food.getState() == PlantFoodDropState.COLLECTED) return;
        if (plantFoodImageTexture == null) {
            drawFallbackPlantFood(batch, x, y);
            return;
        }
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        float drawWidth = plantFoodImageTexture.getWidth() * scaleX;
        float drawHeight = plantFoodImageTexture.getHeight() * scaleY;
        batch.draw(plantFoodImageTexture, x - drawWidth / 2f, y - drawHeight / 2f, drawWidth, drawHeight);
    }

    private Texture fallbackPlantFoodTexture = null;

    private void drawFallbackPlantFood(Batch batch, float x, float y) {
        if (fallbackPlantFoodTexture == null) {
            int size = 40;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.25f, 0.85f, 0.25f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackPlantFoodTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        float drawSize = 40f;
        batch.draw(fallbackPlantFoodTexture, x - drawSize / 2f, y - drawSize / 2f, drawSize, drawSize);
    }

    private String getPamPathForSun() {
        return "768/INITIAL/EFFECTS/SUN/SUN.PAM";
    }

    private String getImagePathForPlantFood() {
        return "Exports/plantfood_icon.png";
    }
}
