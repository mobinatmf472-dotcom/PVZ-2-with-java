package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.workshop.models.gameModels.enums.ZombieProjectileType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import java.util.HashMap;
import java.util.Map;

public class ProjectileAnimator {
    private static final String DEFAULT_CLIP_NAME = "animation";
    private static final int BLINK_EVERY_N_FRAMES = 2;

    private static final class ProjectileVisualConfig {
        final String idlePamPath;
        final String idleClipName;
        final String impactPamPath;
        final String impactClipName;
        ProjectileVisualConfig(String idlePamPath, String idleClipName,
                               String impactPamPath, String impactClipName) {
            this.idlePamPath = idlePamPath;
            this.idleClipName = idleClipName;
            this.impactPamPath = impactPamPath;
            this.impactClipName = impactClipName;
        }
    }

    private static final class LoadedProjectileVisual {
        ClipRef idleClip;
        ClipRef impactClip;
        boolean hasOwnImpactClip;
        Rectangle idleBounds;
        Rectangle impactBounds;
    }

    private final Map<PlantProjectileType, LoadedProjectileVisual> plantProjAnimations = new HashMap<>();
    private final Map<ZombieProjectileType, LoadedProjectileVisual> zombieProjAnimations = new HashMap<>();
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ProjectileAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        for (PlantProjectileType type : PlantProjectileType.values()) {
            LoadedProjectileVisual loaded = loadVisual(getVisualConfig(type), "plant projectile " + type);
            if (loaded.idleClip != null || loaded.impactClip != null) {
                plantProjAnimations.put(type, loaded);
            }
        }
        for (ZombieProjectileType type : ZombieProjectileType.values()) {
            LoadedProjectileVisual loaded = loadVisual(getVisualConfigForZombieProjectile(type),
                "zombie projectile " + type);
            if (loaded.idleClip != null || loaded.impactClip != null) {
                zombieProjAnimations.put(type, loaded);
            }
        }
    }

    private LoadedProjectileVisual loadVisual(ProjectileVisualConfig config, String debugLabel) {
        LoadedProjectileVisual loaded = new LoadedProjectileVisual();
        if (config.idlePamPath != null) {
            try {
                pamPlayer.loadSync(config.idlePamPath);
                loaded.idleClip = tryGetClip(config.idlePamPath, config.idleClipName);
                if (loaded.idleClip != null) {
                    loaded.idleBounds = tryGetBounds(config.idlePamPath, config.idleClipName, debugLabel);
                }
            } catch (Exception e) {
                Gdx.app.error("ProjectileAnimator", "Could not load idle PAM for " + debugLabel + ": "
                    + config.idlePamPath, e);
            }
        }
        if (config.impactPamPath != null) {
            try {
                pamPlayer.loadSync(config.impactPamPath);
                loaded.impactClip = tryGetClip(config.impactPamPath, config.impactClipName);
                loaded.hasOwnImpactClip = loaded.impactClip != null;
                if (loaded.impactClip != null) {
                    loaded.impactBounds = tryGetBounds(config.impactPamPath, config.impactClipName, debugLabel);
                }
            } catch (Exception e) {
                Gdx.app.error("ProjectileAnimator", "Could not load impact PAM for " + debugLabel + ": "
                    + config.impactPamPath, e);
            }
        }
        return loaded;
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        if (clipName == null) return null;
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Rectangle tryGetBounds(String pamPath, String clipName, String debugLabel) {
        try {
            Rectangle bounds = pamPlayer.bounds(pamPath, clipName);
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                return bounds;
            }
        } catch (Exception e) {
            Gdx.app.error("ProjectileAnimator", "Could not read bounds for " + debugLabel + ": " + pamPath, e);
        }
        return null;
    }

    private float scaleXFor(Rectangle bounds, float manualScale) {
        return UniversalPamScale.scaleX(pamPlayer, mapServices) * manualScale;
    }

    private float scaleYFor(Rectangle bounds, float manualScale) {
        return UniversalPamScale.scaleY(pamPlayer, mapServices) * manualScale;
    }

    private float drawScaleX(Rectangle bounds, float manualScale, boolean flipX) {
        float scaleX = scaleXFor(bounds, manualScale);
        return flipX ? -scaleX : scaleX;
    }

    private float manualScaleFor(PlantProjectileType type) {
        if (type == null) return 1f;
        switch (type) {
            case CABBAGE: return 0.6f;
            case BUTTER: return 0.5f;
            case BULB_FOOD_EFFECT: return 1.3f;
            default: return 1f;
        }
    }

    private float manualScaleFor(ZombieProjectileType type) {
        if (type == null) return 1f;
        switch (type) {
            case ICE: return 0.55f;
            default: return 1f;
        }
    }

    public void drawProjectile(Batch batch, Projectile projectile, float stateTime, float x, float y) {
        if (projectile.isDestroyed()) return;
        boolean impacting = projectile.getProjectileState() == ProjectileState.IMPACT;
        if (projectile instanceof PlantProjectile) {
            PlantProjectile plantProj = (PlantProjectile) projectile;
            LoadedProjectileVisual loaded = plantProjAnimations.get(plantProj.getType());
            drawProjectileInternal(batch, loaded, impacting, stateTime, x, y,
                manualScaleFor(plantProj.getType()), false);
        } else if (projectile instanceof ZombieProjectile) {
            ZombieProjectile zombieProj = (ZombieProjectile) projectile;
            LoadedProjectileVisual loaded = zombieProjAnimations.get(zombieProj.getType());
            boolean flipX = zombieProj.getType() == ZombieProjectileType.ICE;
            drawProjectileInternal(batch, loaded, impacting, stateTime, x, y,
                manualScaleFor(zombieProj.getType()), flipX);
        }
    }

    private void drawProjectileInternal(Batch batch, LoadedProjectileVisual loaded, boolean impacting,
                                        float stateTime, float x, float y, float manualScale, boolean flipX) {
        if (loaded == null || (loaded.idleClip == null && loaded.impactClip == null)) {
            drawFallbackProjectile(batch, x, y);
            return;
        }
        if (impacting) {
            if (loaded.hasOwnImpactClip) {
                pamPlayer.draw(batch, loaded.impactClip, stateTime, x, y,
                    drawScaleX(loaded.impactBounds, manualScale, flipX),
                    scaleYFor(loaded.impactBounds, manualScale), true, null);
                return;
            }
            if (loaded.idleClip != null) {
                if (Gdx.graphics.getFrameId() % BLINK_EVERY_N_FRAMES == 0) {
                    pamPlayer.draw(batch, loaded.idleClip, stateTime, x, y,
                        drawScaleX(loaded.idleBounds, manualScale, flipX),
                        scaleYFor(loaded.idleBounds, manualScale), true, null);
                }
                return;
            }
            drawFallbackProjectile(batch, x, y);
            return;
        }
        if (loaded.idleClip != null) {
            pamPlayer.draw(batch, loaded.idleClip, stateTime, x, y,
                drawScaleX(loaded.idleBounds, manualScale, flipX),
                scaleYFor(loaded.idleBounds, manualScale), true, null);
        } else {
            drawFallbackProjectile(batch, x, y);
        }
    }

    private Texture fallbackProjectileTexture = null;

    private void drawFallbackProjectile(Batch batch, float x, float y) {
        if (fallbackProjectileTexture == null) {
            int w = 32;
            int h = 20;
            Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.35f, 0.9f, 0.35f, 1f);
            pixmap.fillCircle(w / 2, h / 2, h / 2 - 1);
            fallbackProjectileTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        batch.draw(fallbackProjectileTexture, x - 16f, y - 10f, 32f, 20f);
    }

    private ProjectileVisualConfig getVisualConfig(PlantProjectileType type) {
        if (type == null) return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        ProjectileVisualConfig cfg = getPeaConfig(type);
        if (cfg != null) return cfg;
        cfg = getBulbAndSporeConfig(type);
        if (cfg != null) return cfg;
        cfg = getPultConfig(type);
        if (cfg != null) return cfg;
        cfg = getMiscConfig(type);
        if (cfg != null) return cfg;
        return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
    }

    private ProjectileVisualConfig getPeaConfig(PlantProjectileType type) {
        switch (type) {
            case PEA:
            case SPLIT_PEA:
            case THREE_PEA:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_PEA_PROJECTILE/T_PEA_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_SPLAT_PEA/T_SPLAT_PEA.PAM", DEFAULT_CLIP_NAME);
            case SNOW_PEA:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_SNOW_PEA/T_SNOW_PEA.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_SPLAT_SNOW_PEA/T_SPLAT_SNOW_PEA.PAM", DEFAULT_CLIP_NAME);
            case FIRE_PEA:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_FIRE_PEA/T_FIRE_PEA.PAM", "animation2",
                    "768/INITIAL/EFFECTS/T_SPLAT_FIRE_PEA/T_SPLAT_FIRE_PEA.PAM", DEFAULT_CLIP_NAME);
            case POISON_PEA:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/SHADOWPEASHOOTER_PROJECTILE/SHADOWPEASHOOTER_PROJECTILE.PAM",
                    DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SHADOWPEASHOOTER_PROJECTILE_HIT/SHADOWPEASHOOTER_PROJECTILE_HIT.PAM",
                    DEFAULT_CLIP_NAME);
            case DIAGONAL_PEA:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/ROTORUTABAGA_PROJECTILE2/ROTORUTABAGA_PROJECTILE2.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_ROTORUTABAGA_PROJECTILE_HIT/T_ROTORUTABAGA_PROJECTILE_HIT.PAM",
                    DEFAULT_CLIP_NAME);
            default:
                return null;
        }
    }

    private ProjectileVisualConfig getBulbAndSporeConfig(PlantProjectileType type) {
        switch (type) {
            case SPIKE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_CACTUS_PROJECTILE/T_CACTUS_PROJECTILE.PAM", "idle",
                    "768/INITIAL/EFFECTS/CACTUS_PROJECTILE_HIT/CACTUS_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);
            case HOMING_SPIKE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_HOMING_THISTLE_PROJECTILE/T_HOMING_THISTLE_PROJECTILE.PAM",
                    DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_HOMING_THISTLE_PROJECTILE_HIT/T_HOMING_THISTLE_PROJECTILE_HIT.PAM",
                    DEFAULT_CLIP_NAME);
            case SPORE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_PUFFSHROOM_PROJECTILE/T_PUFFSHROOM_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_PUFFSHROOM_HIT/T_PUFFSHROOM_HIT.PAM", DEFAULT_CLIP_NAME);
            case FUME:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/FUMESHROOM_BUBBLES/FUMESHROOM_BUBBLES.PAM", "special",
                    "768/INITIAL/EFFECTS/FUMESHROOM_BUBBLES_HIT/FUMESHROOM_BUBBLES_HIT.PAM", DEFAULT_CLIP_NAME);
            case BULB:
            case BULB_FOOD_EFFECT:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE1/BOWLINGBULB_PROJECTILE1.PAM",
                    DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
            case BULB_BLUE:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE2/BOWLINGBULB_PROJECTILE2.PAM",
                    DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
            case BULB_ORANGE:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE3/BOWLINGBULB_PROJECTILE3.PAM",
                    DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
            default:
                return null;
        }
    }

    private ProjectileVisualConfig getPultConfig(PlantProjectileType type) {
        switch (type) {
            case CABBAGE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_CABBAGEPULT_PROJECTILE/T_CABBAGEPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SPLAT_CABBAGEPULT/SPLAT_CABBAGEPULT.PAM", DEFAULT_CLIP_NAME);
            case KERNEL:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_KERNALPULT_PROJECTILE/T_KERNALPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SPLAT_KERNALPULT_BUTTER/SPLAT_KERNALPULT_BUTTER.PAM", DEFAULT_CLIP_NAME);
            case BUTTER:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/BUTTERCUP_BUTTER/BUTTERCUP_BUTTER.PAM", "animation2",
                    "768/INITIAL/EFFECTS/BUTTERCUP_BUTTER/BUTTERCUP_BUTTER.PAM", "animation3");
            case MELON:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_MELON_PROJECTILE/T_MELON_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_SPLAT_MELONPULT/T_SPLAT_MELONPULT.PAM", DEFAULT_CLIP_NAME);
            case WINTER_MELON:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/T_WINTERMELON_PROJECTILE/T_WINTERMELON_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_SPLAT_WINTERMELON/T_SPLAT_WINTERMELON.PAM", DEFAULT_CLIP_NAME);
            case PEPPER:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/T_PEPPERPULT_PROJECTILE/T_PEPPERPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_PEPPERPULT_PROJECTILE_SPLAT/T_PEPPERPULT_PROJECTILE_SPLAT.PAM",
                    DEFAULT_CLIP_NAME);
            default:
                return null;
        }
    }

    private ProjectileVisualConfig getMiscConfig(PlantProjectileType type) {
        switch (type) {
            case PLASMA:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/CITRON_CITRUS_ORB/CITRON_CITRUS_ORB.PAM", "Citron_Citrus_Orb",
                    "768/FULL/EFFECTS/CITRON_CITRUS_ORB_HIT/CITRON_CITRUS_ORB_HIT.PAM", DEFAULT_CLIP_NAME);
            case STAR:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_STARFRUIT_PROJECTILE/T_STARFRUIT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_STARFRUIT_PROJECTILE_HIT/T_STARFRUIT_PROJECTILE_HIT.PAM",
                    DEFAULT_CLIP_NAME);
            case GRAPE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/GRAPESHOT_PROJECTILE/GRAPESHOT_PROJECTILE.PAM", "animation_forward",
                    "768/INITIAL/EFFECTS/GRAPESHOT_HIT/GRAPESHOT_HIT.PAM", DEFAULT_CLIP_NAME);
            case LIGHTNING:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/ELECTRIC_PEASHOOTER_ELECTROBALL_EFFECTS/"
                        + "ELECTRIC_PEASHOOTER_ELECTROBALL_EFFECTS.PAM",
                    DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
            case MAGIC:
                return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
            default:
                return null;
        }
    }

    private ProjectileVisualConfig getVisualConfigForZombieProjectile(ZombieProjectileType type) {
        if (type == null) {
            return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }
        switch (type) {
            case ICE:
                return new ProjectileVisualConfig(
                    "768/INITIAL/EFFECTS/T_SNOW_PEA/T_SNOW_PEA.PAM", "animation",
                    "768/FULL/EFFECTS/ZOMBIE_HUNTER_SNOWBALL_SPLAT/ZOMBIE_HUNTER_SNOWBALL_SPLAT.PAM", "animation");
            case OCTOPUS:
                return new ProjectileVisualConfig(
                    "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM", "animation",
                    "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM", "animation2");
            default:
                return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }
    }
}
