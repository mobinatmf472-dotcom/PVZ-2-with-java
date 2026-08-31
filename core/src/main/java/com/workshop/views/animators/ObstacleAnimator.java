package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.enums.IntegrityState;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class ObstacleAnimator {
    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_SPAWN = "spawn";
    private static final String[] GRAVE_DAMAGE_PARTS = {
        "undamaged",
        "damage1",
        "damage2",
        "damage3",
        "damage4",
    };
    private static final String BARREL_PART_INTACT = null;
    private static final String BARREL_PART_DMG = null;
    private static final String BARREL_PART_CRIT = null;
    private static final String BARREL_CLIP_ROLL = "roll";

    private final Map<Grave.GraveBonus, Map<String, ClipRef>> graveAnimations = new EnumMap<>(Grave.GraveBonus.class);
    private final Map<String, ClipRef> barrelAnimations = new HashMap<>();
    private final Map<Grave.GraveBonus, Map<String, Rectangle>> graveBounds = new EnumMap<>(Grave.GraveBonus.class);
    private final Map<String, Rectangle> barrelBounds = new HashMap<>();
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ObstacleAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        for (Grave.GraveBonus bonus : Grave.GraveBonus.values()) {
            String pamPath = getPamPathForGrave(bonus);
            LoadedClips loaded = loadClips(pamPath, "GRAVE(" + bonus + ")",
                CLIP_IDLE, "undamaged", "main", "animation", "gravestone", "grave");
            if (!loaded.clips.isEmpty()) {
                graveAnimations.put(bonus, loaded.clips);
                graveBounds.put(bonus, loadBoundsForClips(pamPath, loaded.clips, loaded.realNames));
            }
        }
        String barrelPamPath = getPamPathForBarrel();
        LoadedClips barrelLoaded = loadClips(barrelPamPath, "BARREL", CLIP_IDLE, BARREL_CLIP_ROLL);
        if (!barrelLoaded.clips.isEmpty()) {
            barrelAnimations.putAll(barrelLoaded.clips);
            barrelBounds.putAll(loadBoundsForClips(barrelPamPath, barrelLoaded.clips, barrelLoaded.realNames));
        }
    }

    private Map<String, Rectangle> loadBoundsForClips(String pamPath, Map<String, ClipRef> clips,
                                                      Map<String, String> realClipNames) {
        Map<String, Rectangle> bounds = new HashMap<>();
        if (pamPath == null) return bounds;
        for (String clipName : clips.keySet()) {
            String realName = realClipNames.getOrDefault(clipName, clipName);
            try {
                Rectangle b = pamPlayer.bounds(pamPath, realName);
                if (b != null && b.width > 0 && b.height > 0) bounds.put(clipName, b);
            } catch (Exception e) {
                Gdx.app.error("ObstacleAnimator", "Could not read bounds for " + clipName + " (real clip: "
                    + realName + "): " + pamPath, e);
            }
        }
        return bounds;
    }

    private static final class LoadedClips {
        final Map<String, ClipRef> clips = new HashMap<>();
        final Map<String, String> realNames = new HashMap<>();
    }

    private static final class ClipMatch {
        final String clipName;
        final ClipRef clip;
        ClipMatch(String clipName, ClipRef clip) {
            this.clipName = clipName;
            this.clip = clip;
        }
    }

    private LoadedClips loadClips(String pamPath, String debugLabel, String... idleCandidates) {
        LoadedClips result = new LoadedClips();
        if (pamPath == null) return result;
        boolean loadFailed = false;
        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            loadFailed = true;
        }
        ClipMatch idleMatch = tryGetClipAnyWithName(pamPath, idleCandidates);
        if (idleMatch != null) {
            result.clips.put(CLIP_IDLE, idleMatch.clip);
            result.realNames.put(CLIP_IDLE, idleMatch.clipName);
        }
        ClipMatch spawnMatch = tryGetClipAnyWithName(pamPath, CLIP_SPAWN, "raise", "idle");
        if (spawnMatch != null) {
            result.clips.put(CLIP_SPAWN, spawnMatch.clip);
            result.realNames.put(CLIP_SPAWN, spawnMatch.clipName);
        }
        for (String stageName : GRAVE_DAMAGE_PARTS) {
            if (stageName == null) continue;
            ClipRef stageClip = tryGetClip(pamPath, stageName);
            if (stageClip != null) {
                result.clips.put(stageName, stageClip);
                result.realNames.put(stageName, stageName);
            }
        }
        if (result.clips.isEmpty()) {
            if (loadFailed) {
                Gdx.app.error("ObstacleAnimator", "Could not load PAM for " + debugLabel + ": " + pamPath
                    + " — فایل در این مسیر پیدا نشد؛ نام پوشه/فایل را در فولدر GRAVESTONES چک کنید");
            } else {
                Gdx.app.error("ObstacleAnimator", "PAM loaded but no clip matched for " + debugLabel + ": "
                    + pamPath + " — فایل هست ولی نام کلیپ‌هایش با کاندیدها نمی‌خواند؛ نام کلیپ داخل PAM را چک کنید");
            }
        }
        return result;
    }

    private ClipMatch tryGetClipAnyWithName(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return new ClipMatch(name, clip);
        }
        return null;
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            return null;
        }
    }

    private float scaleXFor(Rectangle bounds) {
        return UniversalPamScale.scaleX(pamPlayer, mapServices);
    }

    private float scaleYFor(Rectangle bounds) {
        return UniversalPamScale.scaleY(pamPlayer, mapServices);
    }

    public void drawGrave(Batch batch, Grave grave, String state, float stateTime, float x, float y) {
        if (grave.getHp() <= 0) return;
        Map<String, ClipRef> clips = graveAnimations.get(grave.getBonus());
        Map<String, Rectangle> bounds = graveBounds.get(grave.getBonus());
        if (clips == null || clips.isEmpty()) {
            for (Map.Entry<Grave.GraveBonus, Map<String, ClipRef>> entry : graveAnimations.entrySet()) {
                Map<String, ClipRef> other = entry.getValue();
                if (other != null && !other.isEmpty()) {
                    clips = other;
                    bounds = graveBounds.get(entry.getKey());
                    break;
                }
            }
        }
        int stage = resolveGraveDamageStage(grave);
        String stageClipName = GRAVE_DAMAGE_PARTS[stage];
        ClipRef clip = null;
        String usedClipKey = null;
        boolean stageClipUsed = false;

        if (clips != null) {
            if (stageClipName != null && clips.containsKey(stageClipName)) {
                clip = clips.get(stageClipName);
                usedClipKey = stageClipName;
                stageClipUsed = true;
            } else {
                usedClipKey = clips.containsKey(state) ? state : CLIP_IDLE;
                clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
            }
        }

        if (clip == null) {
            drawFallbackGrave(batch, grave, stage, x, y);
            return;
        }

        Map<String, Boolean> visibilityMap = stageClipUsed ? null : buildGraveVisibilityMap(grave);
        boolean hitFlash = grave.isHit();
        if (hitFlash) HitFlashShader.begin(batch);
        Rectangle clipBounds = (bounds != null && usedClipKey != null) ? bounds.get(usedClipKey) : null;
        pamPlayer.draw(batch, clip, stateTime, x, y,
            scaleXFor(clipBounds), scaleYFor(clipBounds), true, visibilityMap);
        if (hitFlash) HitFlashShader.end(batch);
    }

    private void drawFallbackGrave(Batch batch, Grave grave, int stage, float x, float y) {
        Texture fallback = getFallbackGraveTexture();
        float shade = 1f - 0.15f * stage;
        boolean hitFlash = grave.isHit();
        Color oldColor = new Color(batch.getColor());
        batch.setColor(shade, shade, shade, oldColor.a);
        if (hitFlash) HitFlashShader.begin(batch);
        batch.draw(fallback, x - 28f, y - 36f, 56f, 72f);
        if (hitFlash) HitFlashShader.end(batch);
        batch.setColor(oldColor);
    }

    public void drawBarrel(Batch batch, Barrel barrel, String state, float stateTime, float x, float y) {
        if (barrel.getHp() <= 0) return;
        ClipRef clip = barrelAnimations.getOrDefault(state, barrelAnimations.get(CLIP_IDLE));
        if (clip == null) {
            Texture fallback = getFallbackBarrelTexture();
            batch.draw(fallback, x - 28f, y - 28f, 56f, 56f);
            return;
        }
        Map<String, Boolean> visibilityMap = buildBarrelVisibilityMap(barrel.getIntegrityState());
        String usedClipKey = barrelAnimations.containsKey(state) ? state : CLIP_IDLE;
        Rectangle clipBounds = barrelBounds.get(usedClipKey);
        pamPlayer.draw(batch, clip, stateTime, x, y,
            scaleXFor(clipBounds), scaleYFor(clipBounds), true, visibilityMap);
    }

    private Texture fallbackGraveTexture = null;
    private Texture fallbackBarrelTexture = null;

    private Texture getFallbackGraveTexture() {
        if (fallbackGraveTexture == null) {
            int w = 56;
            int h = 72;
            Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.55f, 0.55f, 0.6f, 1f);
            pixmap.fillCircle(w / 2, 20, (w - 8) / 2);
            pixmap.fillRectangle(4, 20, w - 8, h - 20);
            fallbackGraveTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        return fallbackGraveTexture;
    }

    private Texture getFallbackBarrelTexture() {
        if (fallbackBarrelTexture == null) {
            int size = 56;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.5f, 0.35f, 0.15f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackBarrelTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        return fallbackBarrelTexture;
    }

    private Map<String, Boolean> buildGraveVisibilityMap(Grave grave) {
        Map<String, Boolean> visibilityMap = new HashMap<>();
        int stage = resolveGraveDamageStage(grave);
        for (int i = 0; i < GRAVE_DAMAGE_PARTS.length; i++) {
            String part = GRAVE_DAMAGE_PARTS[i];
            if (part != null) visibilityMap.put(part, i == stage);
        }
        return visibilityMap;
    }

    private int resolveGraveDamageStage(Grave grave) {
        int firstHp = grave.getFirstHp();
        float ratio = firstHp > 0 ? (float) grave.getHp() / firstHp : 0f;
        ratio = Math.max(0f, Math.min(1f, ratio));
        int stageCount = GRAVE_DAMAGE_PARTS.length;
        int stage = (int) Math.floor((1f - ratio) * stageCount);
        return Math.max(0, Math.min(stageCount - 1, stage));
    }

    private Map<String, Boolean> buildBarrelVisibilityMap(IntegrityState state) {
        Map<String, Boolean> visibilityMap = new HashMap<>();
        if (state == IntegrityState.INTACT && BARREL_PART_INTACT != null) {
            visibilityMap.put(BARREL_PART_INTACT, true);
        } else if (state == IntegrityState.DAMAGED && BARREL_PART_DMG != null) {
            visibilityMap.put(BARREL_PART_DMG, true);
        } else if (state == IntegrityState.CRITICALLY_DAMAGED && BARREL_PART_CRIT != null) {
            visibilityMap.put(BARREL_PART_CRIT, true);
        }
        return visibilityMap;
    }

    private String getPamPathForGrave(Grave.GraveBonus bonus) {
        if (bonus == null) return null;
        switch (bonus) {
            case NONE:
                return "768/FULL/GRAVESTONES/DARK_NOOP/DARK_NOOP.PAM";
            case SUN_50:
                return "768/FULL/GRAVESTONES/DARK_SUN/DARK_SUN.PAM";
            case PLANT_FOOD:
                return "768/FULL/GRAVESTONES/DARK_PLANTFOOD/DARK_PLANTFOOD.PAM";
            default:
                return null;
        }
    }

    private String getPamPathForBarrel() {
        return "768/FULL/ZOMBIE/ZOMBIE_PIRATE_BARREL_PUSHER_BARREL/ZOMBIE_PIRATE_BARREL_PUSHER_BARREL.PAM";
    }
}
