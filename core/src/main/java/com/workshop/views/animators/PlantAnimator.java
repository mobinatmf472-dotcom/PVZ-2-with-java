package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.MeleeAction;
import com.workshop.models.gameModels.entities.plants.actions.PlantAction;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.plants.actions.SquashAction;
import com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction;
import com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import static com.workshop.views.animators.PlantAnimatorData.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlantAnimator {
    private final ClipRef[] iceEffectClips = new ClipRef[3];
    private final Rectangle[] iceEffectBounds = new Rectangle[3];
    private ClipRef octopusEffectClip;
    private Rectangle octopusEffectBounds;
    private ClipRef kiwiBeastSoundRingClip;
    private Rectangle kiwiBeastSoundRingBounds;
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations = new HashMap<>();
    private final Map<PlantType, Rectangle> plantBounds = new HashMap<>();
    private final Map<PlantType, String> plantArmorParticle = new HashMap<>();
    private final Map<PlantType, ArmorOverlay> plantArmorOverlay = new HashMap<>();
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public PlantAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllPlantAnimations();
        loadIceEffectClips();
        loadOctopusEffectClip();
        loadKiwiBeastSoundRingClip();
    }

    private void loadIceEffectClips() {
        loadIceEffectClip(0, ICE_EFFECT_LEVEL_1_2_PAM_PATH, ICE_EFFECT_LEVEL_1_CLIP_NAME);
        loadIceEffectClip(1, ICE_EFFECT_LEVEL_1_2_PAM_PATH, ICE_EFFECT_LEVEL_2_CLIP_NAME);
        loadIceEffectClip(2, ICE_EFFECT_LEVEL_3_PAM_PATH, ICE_EFFECT_LEVEL_3_CLIP_NAME);
    }

    private void loadIceEffectClip(int index, String pamPath, String clipName) {
        if (pamPath == null || clipName == null) return;
        try {
            pamPlayer.loadSync(pamPath);
            iceEffectClips[index] = pamPlayer.getClip(pamPath, clipName);
            iceEffectBounds[index] = pamPlayer.bounds(pamPath, clipName);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load ice effect PAM: " + pamPath, e);
        }
    }

    private void loadOctopusEffectClip() {
        if (OCTOPUS_EFFECT_PAM_PATH == null || OCTOPUS_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(OCTOPUS_EFFECT_PAM_PATH);
            octopusEffectClip = pamPlayer.getClip(OCTOPUS_EFFECT_PAM_PATH, OCTOPUS_EFFECT_CLIP_NAME);
            octopusEffectBounds = pamPlayer.bounds(OCTOPUS_EFFECT_PAM_PATH, OCTOPUS_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load octopus effect PAM: " + OCTOPUS_EFFECT_PAM_PATH, e);
        }
    }

    private void drawIceEffect(int frozenLevel, Batch batch, float stateTime, float x, float y) {
        if (frozenLevel < 1 || frozenLevel > iceEffectClips.length) return;
        ClipRef clip = iceEffectClips[frozenLevel - 1];
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void drawOctopusEffect(Batch batch, float stateTime, float x, float y) {
        if (octopusEffectClip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, octopusEffectClip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void loadKiwiBeastSoundRingClip() {
        if (KIWIBEAST_SOUND_RING_PAM_PATH == null || KIWIBEAST_SOUND_RING_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(KIWIBEAST_SOUND_RING_PAM_PATH);
            kiwiBeastSoundRingClip = pamPlayer.getClip(KIWIBEAST_SOUND_RING_PAM_PATH, KIWIBEAST_SOUND_RING_CLIP_NAME);
            kiwiBeastSoundRingBounds = pamPlayer.bounds(KIWIBEAST_SOUND_RING_PAM_PATH, KIWIBEAST_SOUND_RING_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load kiwi beast sound-ring PAM", e);
        }
    }

    private void drawKiwiBeastSoundRing(Batch batch, Plant plant, float stateTime, float x, float y) {
        if (kiwiBeastSoundRingClip == null) return;
        int radiusTiles = 1;
        PlantAction action = plant != null ? plant.getNormalAction() : null;
        if (action instanceof MeleeAction) {
            radiusTiles = Math.max(1, ((MeleeAction) action).getAoeRadiusTiles());
        }
        int diameterTiles = 2 * radiusTiles + 1;
        float targetW = mapServices.getTileWidth() * diameterTiles;
        float targetH = mapServices.getTileHeight() * diameterTiles;
        float scaleX = (kiwiBeastSoundRingBounds != null && kiwiBeastSoundRingBounds.width > 0)
            ? targetW / kiwiBeastSoundRingBounds.width : mapServices.getEntityScaleX() * diameterTiles;
        float scaleY = (kiwiBeastSoundRingBounds != null && kiwiBeastSoundRingBounds.height > 0)
            ? targetH / kiwiBeastSoundRingBounds.height : mapServices.getEntityScaleY() * diameterTiles;
        pamPlayer.draw(batch, kiwiBeastSoundRingClip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void loadAllPlantAnimations() {
        for (PlantType type : PlantType.values()) {
            String pamPath = getPamPathForPlant(type);
            if (pamPath == null) pamPath = findPamPathByNormalizedName(type);
            if (pamPath != null) {
                loadPlantClipsForType(type, pamPath);
            }
        }
    }

    private void loadPlantClipsForType(PlantType type, String pamPath) {
        Map<String, ClipRef> clips = new HashMap<>();
        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load PAM for " + type + ": " + pamPath, e);
            return;
        }
        loadIdleClipAndBounds(type, pamPath, clips);
        loadSimpleClips(pamPath, clips);
        bindArmorIfNecessary(type, pamPath);
        plantAnimations.put(type, clips);
    }

    private void loadIdleClipAndBounds(PlantType type, String pamPath, Map<String, ClipRef> clips) {
        MatchedClip idleMatch = tryGetFirstMatchingClip(pamPath, CLIP_IDLE_NAMES);
        if (idleMatch == null) return;
        clips.put(CLIP_IDLE, idleMatch.clip);
        try {
            Rectangle idleBounds = pamPlayer.bounds(pamPath, idleMatch.matchedName);
            if (idleBounds != null && idleBounds.width > 0 && idleBounds.height > 0) {
                plantBounds.put(type, idleBounds);
            }
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not read bounds for " + type + ": " + pamPath, e);
        }
    }

    private void loadSimpleClips(String pamPath, Map<String, ClipRef> clips) {
        for (Map.Entry<String, List<String>> entry : SIMPLE_CLIP_CANDIDATE_NAMES.entrySet()) {
            MatchedClip match = tryGetFirstMatchingClip(pamPath, entry.getValue());
            if (match != null) clips.put(entry.getKey(), match.clip);
        }
    }

    private void bindArmorIfNecessary(PlantType type, String pamPath) {
        if (!gainsArmorFromPlantFood(type)) return;
        MatchedClip wallNutPlantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_PLANT_FOOD_NAMES);
        MatchedClip plantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_FOOD_NAMES);
        MatchedClip plantIdleMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_IDLE_NAMES);
        MatchedClip idleMatch = tryGetFirstMatchingClip(pamPath, CLIP_IDLE_NAMES);
        bindPlantArmor(type, pamPath, wallNutPlantFoodMatch, plantFoodMatch, plantIdleMatch, idleMatch);
    }

    private String findPamPathByNormalizedName(PlantType type) {
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        names.add(type.name().replace("_", ""));
        names.add(type.name());
        for (String root : PAM_ROOT_PREFIXES) {
            for (String folder : names) {
                for (String file : names) {
                    String candidate = root + folder + "/" + file + ".PAM";
                    try {
                        pamPlayer.loadSync(candidate);
                        return candidate;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return null;
    }

    public boolean hasAnimationFor(PlantType type) {
        Map<String, ClipRef> clips = plantAnimations.get(type);
        return clips != null && clips.get(CLIP_IDLE) != null;
    }

    public Rectangle getPlantBounds(PlantType type) {
        return plantBounds.get(type);
    }

    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y, float scale,
                          boolean grayscale) {
        if (grayscale) GrayscaleShader.begin(batch);
        if (Math.abs(scale - 1f) > 0.001f) {
            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(scale, scale, 1f)
                .translate(-x, -y, 0));
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false, null);
            batch.setTransformMatrix(oldTransform);
        } else {
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false, null);
        }
        if (grayscale) GrayscaleShader.end(batch);
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private MatchedClip tryGetFirstMatchingClip(String pamPath, List<String> candidateNames) {
        for (String candidateName : candidateNames) {
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return new MatchedClip(candidateName, clip);
        }
        return null;
    }

    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y) {
        drawPlantInternal(batch, type, state, stateTime, x, y, false, true, null);
    }

    public void drawPlant(Batch batch, Plant plant, float stateTime, float x, float y) {
        drawPlant(batch, plant, resolveState(plant), stateTime, x, y);
    }

    public void drawPlant(Batch batch, Plant plant, String state, float stateTime, float x, float y) {
        int frozenLevel = 0;
        PlantFrozen frozenEffect = plant.getFrozenEffect();
        if (frozenEffect != null) {
            frozenLevel = frozenEffect.getLevel();
        }
        boolean fullyFrozen = frozenLevel >= 3;
        boolean catCursed = plant.isCatCursed();
        boolean hitFlash = frozenLevel == 0 && !catCursed && plant.getState() == PlantState.HIT;
        Color tint = catCursed ? CAT_CURSE_TINT : (fullyFrozen ? FROZEN_TINT : null);
        if (plant.isOctopused()) {
            drawOctopusEffect(batch, stateTime, x, y);
            return;
        }
        if (fullyFrozen) {
            drawIceEffect(frozenLevel, batch, stateTime, x, y);
        }
        drawPlantInternal(batch, plant.getPlantType(), state, stateTime, x, y, hitFlash, true, plant, tint);
        if (plant.getPlantType() == PlantType.KIWIBEAST && plant.getState() == PlantState.ACTIONING && !catCursed) {
            drawKiwiBeastSoundRing(batch, plant, stateTime, x, y);
        }
        if (frozenLevel > 0 && !fullyFrozen) {
            float iceY = y + ICE_LEVEL_1_2_Y_OFFSET_PIXELS;
            drawIceEffect(frozenLevel, batch, stateTime, x, iceY);
        }
    }

    private String resolveState(Plant plant) {
        if (plant != null && plant.isCatCursed()) return CLIP_IDLE;
        switch (plant.getState()) {
            case FOOD_EFFECTING:
                return resolveFoodEffectingState(plant);
            case INTRO:
                return resolveIntroState(plant);
            case OUT:
                return resolveOutState(plant);
            case ACTIONING:
                return resolveActioningState(plant);
            case HIT:
            case IDLE:
                return resolveIdleState(plant);
            case DEAD:
            default:
                return CLIP_IDLE;
        }
    }

    private String resolveFoodEffectingState(Plant plant) {
        Map<String, ClipRef> foodClips = plantAnimations.get(plant.getPlantType());
        if (plant.getPlantType() == PlantType.SQUASH && foodClips != null) {
            PlantFoodEffect food = plant.getPlantFoodEffect();
            boolean isSquashFood = food instanceof SquashFoodEffect;
            boolean jumpLeft = isSquashFood && ((SquashFoodEffect) food).isJumpingLeft();
            if (jumpLeft && foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
            if (foodClips.containsKey(CLIP_SQUASH_FOOD_RIGHT)) return CLIP_SQUASH_FOOD_RIGHT;
            if (foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
        }
        if (foodClips != null && foodClips.containsKey(CLIP_WALLNUT_PLANT_FOOD)) {
            return CLIP_WALLNUT_PLANT_FOOD;
        }
        return CLIP_PLANT_FOOD;
    }

    private String resolveIntroState(Plant plant) {
        Map<String, ClipRef> introClips = plantAnimations.get(plant.getPlantType());
        if (introClips != null && introClips.containsKey(CLIP_INTRO)) return CLIP_INTRO;
        return CLIP_IDLE;
    }

    private String resolveOutState(Plant plant) {
        Map<String, ClipRef> outClips = plantAnimations.get(plant.getPlantType());
        if (outClips != null && outClips.containsKey(CLIP_OUT)) return CLIP_OUT;
        return CLIP_IDLE;
    }

    private String resolveActioningState(Plant plant) {
        Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());
        if (clips == null) return CLIP_IDLE;
        String state = resolveSquashAndWasabiAction(plant, clips);
        if (state != null) return state;
        state = resolvePeasAndPultsAction(plant, clips);
        if (state != null) return state;
        if (clips.containsKey(CLIP_SHOOT)) return CLIP_SHOOT;
        if (clips.containsKey(CLIP_ATTACK)) return CLIP_ATTACK;
        if (clips.containsKey(CLIP_EXPLODE)) return CLIP_EXPLODE;
        if (clips.containsKey(CLIP_SPECIAL)) return CLIP_SPECIAL;
        return CLIP_IDLE;
    }

    private String resolveSquashAndWasabiAction(Plant plant, Map<String, ClipRef> clips) {
        if (plant.getPlantType() == PlantType.SQUASH) {
            PlantAction squashAction = plant.getNormalAction();
            boolean isSquash = squashAction instanceof SquashAction;
            boolean crushBack = isSquash && ((SquashAction) squashAction).isCrushingBack();
            if (crushBack && clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
            if (clips.containsKey(CLIP_SQUASH_FRONT)) return CLIP_SQUASH_FRONT;
            if (clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
        }
        if (plant.getPlantType() == PlantType.WASABI_WHIP) {
            PlantAction wasabiAction = plant.getNormalAction();
            if (wasabiAction instanceof MeleeAction) {
                MeleeAction wasabiMelee = (MeleeAction) wasabiAction;
                if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()
                    && clips.containsKey(CLIP_WASABI_WHIP_BACK)) {
                    return CLIP_WASABI_WHIP_BACK;
                }
                if (clips.containsKey(CLIP_WASABI_WHIP_FRONT)) return CLIP_WASABI_WHIP_FRONT;
            }
        }
        return null;
    }

    private String resolvePeasAndPultsAction(Plant plant, Map<String, ClipRef> clips) {
        if (plant.getPlantType() == PlantType.SPLIT_PEA) {
            PlantAction splitPeaAction = plant.getNormalAction();
            if (splitPeaAction instanceof ShootAction) {
                ShootAction shootAction = (ShootAction) splitPeaAction;
                boolean splitFront = shootAction.isSplitPeaFrontActive();
                boolean splitBack = shootAction.isSplitPeaBackActive();
                if (splitFront && splitBack && clips.containsKey(CLIP_SPLIT_PEA_BOTH)) return CLIP_SPLIT_PEA_BOTH;
                if (splitFront && !splitBack && clips.containsKey(CLIP_SPLIT_PEA_FRONT)) return CLIP_SPLIT_PEA_FRONT;
                if (splitBack && !splitFront && clips.containsKey(CLIP_SPLIT_PEA_BACK)) return CLIP_SPLIT_PEA_BACK;
            }
        }
        if (plant.getPlantType() == PlantType.KERNEL_PULT) {
            PlantAction kernelAction = plant.getNormalAction();
            if (kernelAction instanceof ShootAction) {
                ShootAction shootAction = (ShootAction) kernelAction;
                if (shootAction.isShootingAltProjectile() && clips.containsKey(CLIP_KERNEL_PULT_BUTTER)) {
                    return CLIP_KERNEL_PULT_BUTTER;
                }
                if (clips.containsKey(CLIP_KERNEL_PULT_KERNEL)) return CLIP_KERNEL_PULT_KERNEL;
            }
        }
        if (plant.getPlantType() == PlantType.BOWLING_BULB) {
            PlantAction bulbAction = plant.getNormalAction();
            if (bulbAction instanceof ShootAction) {
                ShootAction shootAction = (ShootAction) bulbAction;
                PlantProjectileType pendingBulbType = shootAction.getPendingBulbOverrideType();
                if (pendingBulbType == PlantProjectileType.BULB_ORANGE && clips.containsKey(CLIP_BOWLING_BULB_ORANGE)) {
                    return CLIP_BOWLING_BULB_ORANGE;
                }
                if (pendingBulbType == PlantProjectileType.BULB_BLUE && clips.containsKey(CLIP_BOWLING_BULB_BLUE)) {
                    return CLIP_BOWLING_BULB_BLUE;
                }
                if (clips.containsKey(CLIP_BOWLING_BULB_CYAN)) return CLIP_BOWLING_BULB_CYAN;
            }
        }
        return null;
    }

    private String resolveIdleState(Plant plant) {
        if (plant.getState() == PlantState.IDLE && isArmingUp(plant)) {
            Map<String, ClipRef> armingClips = plantAnimations.get(plant.getPlantType());
            if (armingClips != null && armingClips.containsKey(CLIP_PLANT_IDLE)) return CLIP_PLANT_IDLE;
        }
        String wallNutIdle = resolveWallNutIdleClip(plant);
        if (wallNutIdle != null) return wallNutIdle;
        return CLIP_IDLE;
    }

    private boolean isArmingUp(Plant plant) {
        PlantAction action = plant.getNormalAction();
        if (action instanceof TrapExplodeAction) {
            return !((TrapExplodeAction) action).isArmed();
        }
        return false;
    }

    public String resolveAnimStateKey(Plant plant) {
        if (plant != null && plant.isCatCursed()) return PlantState.IDLE.name() + "_cat";
        String base = plant.getState() == PlantState.HIT ? PlantState.IDLE.name() : plant.getState().name();
        if (isWallNutFamily(plant) && (plant.getState() == PlantState.IDLE || plant.getState() == PlantState.HIT)) {
            return base + "_" + wallNutDamageStage(plant);
        }
        if (plant.getPlantType() == PlantType.WASABI_WHIP && plant.getState() == PlantState.ACTIONING) {
            PlantAction wasabiAction = plant.getNormalAction();
            if (wasabiAction instanceof MeleeAction) {
                MeleeAction wasabiMelee = (MeleeAction) wasabiAction;
                if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()) return base + "_back";
                return base + "_front";
            }
        }
        if (plant.getPlantType() == PlantType.SQUASH) {
            PlantAction squashAction = plant.getNormalAction();
            if (plant.getState() == PlantState.ACTIONING && squashAction instanceof SquashAction) {
                boolean crushBack = ((SquashAction) squashAction).isCrushingBack();
                return base + (crushBack ? "_back" : "_front");
            }
            PlantFoodEffect food = plant.getPlantFoodEffect();
            if (plant.getState() == PlantState.FOOD_EFFECTING && food instanceof SquashFoodEffect) {
                boolean jumpLeft = ((SquashFoodEffect) food).isJumpingLeft();
                return base + (jumpLeft ? "_left" : "_right");
            }
        }
        return base;
    }

    private boolean isWallNutFamily(Plant plant) {
        return plant != null && plant.getPlantType() != null
            && plant.getPlantType().getFamily() == PlantCategory.WALL_NUT;
    }

    private int wallNutIdleStageCount(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return 0;
        return WALL_NUT_IDLE_STAGE_COUNTS.getOrDefault(plant.getPlantType(), 3);
    }

    private int wallNutDamageStage(Plant plant) {
        int stages = wallNutIdleStageCount(plant);
        if (stages <= 1) return 1;
        int firstHp = Math.max(1, plant.getFirstHp());
        int hp = Math.max(0, plant.getHp());
        for (int stage = stages; stage > 1; stage--) {
            if (hp * stages > firstHp * (stage - 1)) return stage;
        }
        return 1;
    }

    private String resolveWallNutIdleClip(Plant plant) {
        if (!isWallNutFamily(plant) || plant.getState() == PlantState.DEAD) return null;
        Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());
        if (clips == null) return null;
        int stages = wallNutIdleStageCount(plant);
        if (stages <= 1) return CLIP_IDLE;
        int stage = wallNutDamageStage(plant);
        if (stage == stages) return CLIP_IDLE;
        if (stage == stages - 1 && clips.containsKey(CLIP_WALLNUT_DAMAGE1)) return CLIP_WALLNUT_DAMAGE1;
        if (stage == stages - 2 && clips.containsKey(CLIP_WALLNUT_DAMAGE2)) return CLIP_WALLNUT_DAMAGE2;
        if (stages >= 4 && stage == 1 && clips.containsKey(CLIP_WALLNUT_DAMAGE3)) return CLIP_WALLNUT_DAMAGE3;
        return CLIP_IDLE;
    }

    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   boolean hitFlash, boolean applyTileScale, Plant plant) {
        drawPlantInternal(batch, type, state, stateTime, x, y, hitFlash, applyTileScale, plant, null);
    }

    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   boolean hitFlash, boolean applyTileScale, Plant plant, Color tint) {
        Map<String, ClipRef> clips = plantAnimations.get(type);
        if (clips == null) return;
        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;
        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }
        if (hitFlash) HitFlashShader.begin(batch);
        float scaleX = 1f;
        float scaleY = 1f;
        if (applyTileScale) {
            float manualScale = manualScaleFor(type);
            scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices) * manualScale;
            scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices) * manualScale;
        }
        boolean drawingFoodClip = CLIP_PLANT_FOOD.equals(state) || CLIP_WALLNUT_PLANT_FOOD.equals(state);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true,
            drawingFoodClip ? buildPlantVisibilityMap(plant, type) : null);
        if (plant != null && plant.hasArmor() && gainsArmorFromPlantFood(type) && !drawingFoodClip) {
            drawArmorOverlay(batch, type, x, y, scaleX, scaleY);
        }
        if (hitFlash) HitFlashShader.end(batch);
        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }

    private boolean gainsArmorFromPlantFood(PlantType type) {
        return type != null && ARMOR_FROM_PLANT_FOOD_TYPES.contains(type);
    }

    private Map<String, Boolean> buildPlantVisibilityMap(Plant plant, PlantType type) {
        if (plant == null || !plant.hasArmor() || !gainsArmorFromPlantFood(type)) return null;
        Map<String, Boolean> visibilityMap = new HashMap<>();
        String cached = plantArmorParticle.get(type);
        if (cached != null) visibilityMap.put(cached, true);
        for (String candidateName : PLANT_ARMOR_PARTICLE_NAMES) {
            if (candidateName == null || candidateName.isEmpty()) continue;
            visibilityMap.put(candidateName, true);
        }
        if (visibilityMap.isEmpty()) return null;
        return visibilityMap;
    }

    private void bindPlantArmor(PlantType type, String pamPath,
                                MatchedClip plantfoodOn, MatchedClip plantfood,
                                MatchedClip plantIdle, MatchedClip idle) {
        if (tryBindArmor(type, pamPath, plantfoodOn)) return;
        if (tryBindArmor(type, pamPath, plantfood)) return;
        if (tryBindArmor(type, pamPath, plantIdle)) return;
        tryBindArmor(type, pamPath, idle);
    }

    private boolean tryBindArmor(PlantType type, String pamPath, MatchedClip match) {
        if (type == null || pamPath == null || match == null || match.clip == null) return false;
        String part = findFirstVisibleArmorParticle(match.clip);
        if (part == null) return false;
        Rectangle[] frames = pamPlayer.partBoundsByFrame(match.clip, part);
        int last = 0;
        if (frames != null) {
            for (int i = 0; i < frames.length; i++) {
                if (frames[i] != null) last = i;
            }
        }
        int span = (frames == null || frames.length == 0) ? 1 : frames.length;
        float duration = pamPlayer.clipDurationSeconds(pamPath, match.matchedName);
        float holdTime = (last + 0.5f) * duration / span;
        plantArmorParticle.put(type, part);
        plantArmorOverlay.put(type, new ArmorOverlay(pamPath, match.matchedName, part, holdTime));
        return true;
    }

    private void drawArmorOverlay(Batch batch, PlantType type, float x, float y, float scaleX, float scaleY) {
        ArmorOverlay overlay = plantArmorOverlay.get(type);
        if (overlay == null || overlay.partName == null) return;
        boolean scaled = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;
        Matrix4 oldTransform = null;
        if (scaled) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(scaleX, scaleY, 1f)
                .translate(-x, -y, 0));
        }
        pamPlayer.drawPart(batch, overlay.pamPath, overlay.clipName, overlay.holdTime, x, y, overlay.partName);
        if (oldTransform != null) {
            batch.setTransformMatrix(oldTransform);
        }
    }

    private String findFirstVisibleArmorParticle(ClipRef clip) {
        if (clip == null) return null;
        for (String candidateName : PLANT_ARMOR_PARTICLE_NAMES) {
            if (candidateName == null || candidateName.isEmpty()) continue;
            try {
                Rectangle[] frames = pamPlayer.partBoundsByFrame(clip, candidateName);
                if (frames == null) continue;
                for (Rectangle frame : frames) {
                    if (frame != null) return candidateName;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private float manualScaleFor(PlantType type) {
        return 1f;
    }

}
