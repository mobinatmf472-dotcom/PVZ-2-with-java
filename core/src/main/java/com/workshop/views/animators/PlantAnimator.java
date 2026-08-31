package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlantAnimator {


    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_SHOOT = "shoot";
    private static final String CLIP_ATTACK = "attack";
    private static final String CLIP_EXPLODE = "explode";
    private static final String CLIP_SPECIAL = "special";
    private static final String CLIP_PLANT_FOOD = "plantfood";
    private static final String CLIP_INTRO = "intro";
    private static final String CLIP_OUT = "outro";
    private static final String CLIP_PLANT_IDLE = "plant_idle";
    private static final List<String> CLIP_IDLE_NAMES = Arrays.asList(CLIP_IDLE, "idle_stage1", "stage1_idle", "attack1", "loop", "idle1_1", "idle_stage1_");
    private static final List<String> CLIP_SHOOT_NAMES = Arrays.asList(CLIP_SHOOT, "special_stage1");
    private static final List<String> CLIP_ATTACK_NAMES = Arrays.asList(CLIP_ATTACK, "attack_stage1");
    private static final List<String> CLIP_EXPLODE_NAMES = Arrays.asList(CLIP_EXPLODE);
    private static final List<String> CLIP_SPECIAL_NAMES = Arrays.asList(CLIP_SPECIAL, "special_stage1");
    private static final List<String> CLIP_PLANT_FOOD_NAMES = Arrays.asList(CLIP_PLANT_FOOD, "idle_plantfood", "plantfood_loop");
    private static final List<String> CLIP_INTRO_NAMES = Arrays.asList(CLIP_INTRO);
    private static final List<String> CLIP_OUT_NAMES = Arrays.asList(CLIP_OUT, "out");
    private static final List<String> CLIP_PLANT_IDLE_NAMES = Arrays.asList(CLIP_PLANT_IDLE, "plantfood_stage1");
    private static final String CLIP_SPLIT_PEA_FRONT = "attack";
    private static final String CLIP_SPLIT_PEA_BACK = "attack3";
    private static final String CLIP_SPLIT_PEA_BOTH = "attack2";

    private static final List<String> CLIP_SPLIT_PEA_FRONT_NAMES = Arrays.asList(CLIP_SPLIT_PEA_FRONT);
    private static final List<String> CLIP_SPLIT_PEA_BACK_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BACK);
    private static final List<String> CLIP_SPLIT_PEA_BOTH_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BOTH);

    private static final String CLIP_KERNEL_PULT_KERNEL = "kernel_pult_attack";
    private static final String CLIP_KERNEL_PULT_BUTTER = "kernel_pult_attack2";
    private static final List<String> CLIP_KERNEL_PULT_KERNEL_NAMES = Arrays.asList("attack");
    private static final List<String> CLIP_KERNEL_PULT_BUTTER_NAMES = Arrays.asList("attack2");

    private static final String CLIP_BOWLING_BULB_CYAN = "bowling_bulb_attack_cyan";
    private static final String CLIP_BOWLING_BULB_BLUE = "bowling_bulb_attack_blue";
    private static final String CLIP_BOWLING_BULB_ORANGE = "bowling_bulb_attack_orange";
    private static final List<String> CLIP_BOWLING_BULB_CYAN_NAMES = Arrays.asList("special");
    private static final List<String> CLIP_BOWLING_BULB_BLUE_NAMES = Arrays.asList("special2");
    private static final List<String> CLIP_BOWLING_BULB_ORANGE_NAMES = Arrays.asList("special3");


    private static final String CLIP_SQUASH_FRONT = "squash_front";
    private static final String CLIP_SQUASH_BACK = "squash_back";
    private static final String CLIP_SQUASH_FOOD_RIGHT = "squash_food_right";
    private static final String CLIP_SQUASH_FOOD_LEFT = "squash_food_left";
    private static final List<String> CLIP_SQUASH_FRONT_NAMES = Arrays.asList("jump_down_right");
    private static final List<String> CLIP_SQUASH_BACK_NAMES = Arrays.asList("jump_down_left");
    private static final List<String> CLIP_SQUASH_FOOD_RIGHT_NAMES = Arrays.asList("plantfood_jump_down_right");
    private static final List<String> CLIP_SQUASH_FOOD_LEFT_NAMES = Arrays.asList("plantfood_jump_down_left");


    private static final String CLIP_WASABI_WHIP_FRONT = "wasabi_whip_front";
    private static final String CLIP_WASABI_WHIP_BACK = "wasabi_whip_back";
    private static final List<String> CLIP_WASABI_WHIP_FRONT_NAMES = Arrays.asList("attack");
    private static final List<String> CLIP_WASABI_WHIP_BACK_NAMES = Arrays.asList("attack2");


    private static final String CLIP_WALLNUT_PLANT_FOOD = "wallnut_plantfood_on";
    private static final List<String> CLIP_WALLNUT_PLANT_FOOD_NAMES = Arrays.asList("plantfood_on");


    private static final String CLIP_WALLNUT_DAMAGE1 = "wallnut_damage1";
    private static final String CLIP_WALLNUT_DAMAGE2 = "wallnut_damage2";
    private static final String CLIP_WALLNUT_DAMAGE3 = "wallnut_damage3";
    private static final List<String> CLIP_WALLNUT_DAMAGE1_NAMES = Arrays.asList("damage", "idle2_damage", "idle2");
    private static final List<String> CLIP_WALLNUT_DAMAGE2_NAMES = Arrays.asList("damage2", "idle2_damage2", "idle3");
    private static final List<String> CLIP_WALLNUT_DAMAGE3_NAMES = Arrays.asList("damage3", "idle2_damage3");


    private static final List<String> PLANT_ARMOR_PARTICLE_NAMES = Arrays.asList(
        "wallnut_plantfood_armor_01",
        "_tallnut_plantfood_armor",
        "armor_damage_1",
        "pumpkin_armor_01",
        "_custom",
        "custom",
        "armor");


    private static final String ICE_EFFECT_LEVEL_1_2_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_CHILL_PLANT/FROSTBITE_CHILL_PLANT.PAM";
    private static final String ICE_EFFECT_LEVEL_1_CLIP_NAME = "chill_stage1";
    private static final String ICE_EFFECT_LEVEL_2_CLIP_NAME = "chill_stage2";


    private static final String ICE_EFFECT_LEVEL_3_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_ICE_BLOCK_PLANT/FROSTBITE_ICE_BLOCK_PLANT.PAM";
    private static final String ICE_EFFECT_LEVEL_3_CLIP_NAME = "freeze_idle";

    private static final float ICE_LEVEL_1_2_Y_OFFSET_PIXELS = 15f;

    private static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);
    private static final Color CAT_CURSE_TINT = new Color(0.75f, 0.55f, 1f, 1f);


    private final ClipRef[] iceEffectClips = new ClipRef[3];

    private final Rectangle[] iceEffectBounds = new Rectangle[3];


    private static final String OCTOPUS_EFFECT_PAM_PATH = "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM";
    private static final String OCTOPUS_EFFECT_CLIP_NAME = "animation3";

    private ClipRef octopusEffectClip;

    private Rectangle octopusEffectBounds;


    private static final String KIWIBEAST_SOUND_RING_PAM_PATH = "768/INITIAL/EFFECTS/KIWIBEAST_PF_PULSE/KIWIBEAST_PF_PULSE.PAM";
    private static final String KIWIBEAST_SOUND_RING_CLIP_NAME = "animation";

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
            Gdx.app.error("PlantAnimator", "Could not load kiwi beast sound-ring PAM: "
                + KIWIBEAST_SOUND_RING_PAM_PATH, e);
        }
    }


    private void drawKiwiBeastSoundRing(Batch batch, Plant plant, float stateTime, float x, float y) {
        if (kiwiBeastSoundRingClip == null) return;
        int radiusTiles = 1;
        com.workshop.models.gameModels.entities.plants.actions.PlantAction action =
            plant != null ? plant.getNormalAction() : null;
        if (action instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
            radiusTiles = Math.max(1,
                ((com.workshop.models.gameModels.entities.plants.actions.MeleeAction) action).getAoeRadiusTiles());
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
            Map<String, ClipRef> clips = new HashMap<>();


            String pamPath = getPamPathForPlant(type);
            if (pamPath == null) pamPath = findPamPathByNormalizedName(type);

            if (pamPath != null) {


                try {
                    pamPlayer.loadSync(pamPath);
                } catch (Exception e) {
                    Gdx.app.error("PlantAnimator", "Could not load PAM for " + type + ": " + pamPath, e);
                    continue;
                }


                MatchedClip idleMatch = tryGetFirstMatchingClip(pamPath, CLIP_IDLE_NAMES);
                if (idleMatch != null) {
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


                MatchedClip plantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_FOOD_NAMES);
                if (plantFoodMatch != null) {
                    clips.put(CLIP_PLANT_FOOD, plantFoodMatch.clip);
                }

                MatchedClip wallNutPlantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_PLANT_FOOD_NAMES);
                if (wallNutPlantFoodMatch != null) clips.put(CLIP_WALLNUT_PLANT_FOOD, wallNutPlantFoodMatch.clip);


                MatchedClip shootMatch = tryGetFirstMatchingClip(pamPath, CLIP_SHOOT_NAMES);
                if (shootMatch != null) clips.put(CLIP_SHOOT, shootMatch.clip);

                MatchedClip attackMatch = tryGetFirstMatchingClip(pamPath, CLIP_ATTACK_NAMES);
                if (attackMatch != null) clips.put(CLIP_ATTACK, attackMatch.clip);

                MatchedClip explodeMatch = tryGetFirstMatchingClip(pamPath, CLIP_EXPLODE_NAMES);
                if (explodeMatch != null) clips.put(CLIP_EXPLODE, explodeMatch.clip);


                MatchedClip specialMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPECIAL_NAMES);
                if (specialMatch != null) clips.put(CLIP_SPECIAL, specialMatch.clip);


                MatchedClip introMatch = tryGetFirstMatchingClip(pamPath, CLIP_INTRO_NAMES);
                if (introMatch != null) clips.put(CLIP_INTRO, introMatch.clip);

                MatchedClip outMatch = tryGetFirstMatchingClip(pamPath, CLIP_OUT_NAMES);
                if (outMatch != null) clips.put(CLIP_OUT, outMatch.clip);


                MatchedClip plantIdleMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_IDLE_NAMES);
                if (plantIdleMatch != null) clips.put(CLIP_PLANT_IDLE, plantIdleMatch.clip);


                MatchedClip splitPeaFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_FRONT_NAMES);
                if (splitPeaFrontMatch != null) clips.put(CLIP_SPLIT_PEA_FRONT, splitPeaFrontMatch.clip);

                MatchedClip splitPeaBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_BACK_NAMES);
                if (splitPeaBackMatch != null) clips.put(CLIP_SPLIT_PEA_BACK, splitPeaBackMatch.clip);

                MatchedClip splitPeaBothMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_BOTH_NAMES);
                if (splitPeaBothMatch != null) clips.put(CLIP_SPLIT_PEA_BOTH, splitPeaBothMatch.clip);


                MatchedClip kernelPultKernelMatch = tryGetFirstMatchingClip(pamPath, CLIP_KERNEL_PULT_KERNEL_NAMES);
                if (kernelPultKernelMatch != null) clips.put(CLIP_KERNEL_PULT_KERNEL, kernelPultKernelMatch.clip);

                MatchedClip kernelPultButterMatch = tryGetFirstMatchingClip(pamPath, CLIP_KERNEL_PULT_BUTTER_NAMES);
                if (kernelPultButterMatch != null) clips.put(CLIP_KERNEL_PULT_BUTTER, kernelPultButterMatch.clip);


                MatchedClip bowlingBulbCyanMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_CYAN_NAMES);
                if (bowlingBulbCyanMatch != null) clips.put(CLIP_BOWLING_BULB_CYAN, bowlingBulbCyanMatch.clip);

                MatchedClip bowlingBulbBlueMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_BLUE_NAMES);
                if (bowlingBulbBlueMatch != null) clips.put(CLIP_BOWLING_BULB_BLUE, bowlingBulbBlueMatch.clip);

                MatchedClip bowlingBulbOrangeMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_ORANGE_NAMES);
                if (bowlingBulbOrangeMatch != null) clips.put(CLIP_BOWLING_BULB_ORANGE, bowlingBulbOrangeMatch.clip);


                MatchedClip wallNutDamage1Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE1_NAMES);
                if (wallNutDamage1Match != null) clips.put(CLIP_WALLNUT_DAMAGE1, wallNutDamage1Match.clip);

                MatchedClip wallNutDamage2Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE2_NAMES);
                if (wallNutDamage2Match != null) clips.put(CLIP_WALLNUT_DAMAGE2, wallNutDamage2Match.clip);

                MatchedClip wallNutDamage3Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE3_NAMES);
                if (wallNutDamage3Match != null) clips.put(CLIP_WALLNUT_DAMAGE3, wallNutDamage3Match.clip);

                MatchedClip squashFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FRONT_NAMES);
                if (squashFrontMatch != null) clips.put(CLIP_SQUASH_FRONT, squashFrontMatch.clip);
                MatchedClip squashBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_BACK_NAMES);
                if (squashBackMatch != null) clips.put(CLIP_SQUASH_BACK, squashBackMatch.clip);
                MatchedClip squashFoodRightMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FOOD_RIGHT_NAMES);
                if (squashFoodRightMatch != null) clips.put(CLIP_SQUASH_FOOD_RIGHT, squashFoodRightMatch.clip);
                MatchedClip squashFoodLeftMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FOOD_LEFT_NAMES);
                if (squashFoodLeftMatch != null) clips.put(CLIP_SQUASH_FOOD_LEFT, squashFoodLeftMatch.clip);

                MatchedClip wasabiFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_WASABI_WHIP_FRONT_NAMES);
                if (wasabiFrontMatch != null) clips.put(CLIP_WASABI_WHIP_FRONT, wasabiFrontMatch.clip);
                MatchedClip wasabiBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_WASABI_WHIP_BACK_NAMES);
                if (wasabiBackMatch != null) clips.put(CLIP_WASABI_WHIP_BACK, wasabiBackMatch.clip);

                if (gainsArmorFromPlantFood(type)) {
                    bindPlantArmor(type, pamPath, wallNutPlantFoodMatch, plantFoodMatch, plantIdleMatch, idleMatch);
                }

                plantAnimations.put(type, clips);
            }
        }
    }


    private String findPamPathByNormalizedName(PlantType type) {
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        names.add(type.name().replace("_", ""));
        names.add(type.name());
        String[] roots = {"768/FULL/PLANT/", "768/INITIAL/PLANT/"};
        for (String root : roots) {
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


    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y, float scale) {
        drawPlant(batch, type, state, stateTime, x, y, scale, false);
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


    private static final class MatchedClip {
        final String matchedName;
        final ClipRef clip;

        MatchedClip(String matchedName, ClipRef clip) {
            this.matchedName = matchedName;
            this.clip = clip;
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
            case FOOD_EFFECTING: {
                Map<String, ClipRef> foodClips = plantAnimations.get(plant.getPlantType());
                if (plant.getPlantType() == PlantType.SQUASH && foodClips != null) {
                    com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect food =
                        plant.getPlantFoodEffect();
                    boolean jumpLeft = food instanceof com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect
                        && ((com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) food).isJumpingLeft();
                    if (jumpLeft && foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
                    if (foodClips.containsKey(CLIP_SQUASH_FOOD_RIGHT)) return CLIP_SQUASH_FOOD_RIGHT;
                    if (foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
                }
                if (foodClips != null && foodClips.containsKey(CLIP_WALLNUT_PLANT_FOOD)) {
                    return CLIP_WALLNUT_PLANT_FOOD;
                }
                return CLIP_PLANT_FOOD;
            }
            case INTRO: {

                Map<String, ClipRef> introClips = plantAnimations.get(plant.getPlantType());
                if (introClips != null && introClips.containsKey(CLIP_INTRO)) return CLIP_INTRO;
                return CLIP_IDLE;
            }
            case OUT: {
                Map<String, ClipRef> outClips = plantAnimations.get(plant.getPlantType());
                if (outClips != null && outClips.containsKey(CLIP_OUT)) return CLIP_OUT;
                return CLIP_IDLE;
            }
            case ACTIONING:

                Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());

                if (plant.getPlantType() == PlantType.SQUASH && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction squashAction = plant.getNormalAction();
                    boolean crushBack = squashAction instanceof com.workshop.models.gameModels.entities.plants.actions.SquashAction
                        && ((com.workshop.models.gameModels.entities.plants.actions.SquashAction) squashAction).isCrushingBack();
                    if (crushBack && clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
                    if (clips.containsKey(CLIP_SQUASH_FRONT)) return CLIP_SQUASH_FRONT;
                    if (clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
                }


                if (plant.getPlantType() == PlantType.WASABI_WHIP && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction wasabiAction = plant.getNormalAction();
                    if (wasabiAction instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
                        com.workshop.models.gameModels.entities.plants.actions.MeleeAction wasabiMelee =
                            (com.workshop.models.gameModels.entities.plants.actions.MeleeAction) wasabiAction;
                        if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()
                            && clips.containsKey(CLIP_WASABI_WHIP_BACK)) {
                            return CLIP_WASABI_WHIP_BACK;
                        }
                        if (clips.containsKey(CLIP_WASABI_WHIP_FRONT)) return CLIP_WASABI_WHIP_FRONT;
                    }
                }

                if (plant.getPlantType() == PlantType.SPLIT_PEA && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction splitPeaAction = plant.getNormalAction();
                    if (splitPeaAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction splitPeaShootAction =
                            (com.workshop.models.gameModels.entities.plants.actions.ShootAction) splitPeaAction;
                        boolean splitFront = splitPeaShootAction.isSplitPeaFrontActive();
                        boolean splitBack = splitPeaShootAction.isSplitPeaBackActive();
                        if (splitFront && splitBack && clips.containsKey(CLIP_SPLIT_PEA_BOTH))
                            return CLIP_SPLIT_PEA_BOTH;
                        if (splitFront && !splitBack && clips.containsKey(CLIP_SPLIT_PEA_FRONT))
                            return CLIP_SPLIT_PEA_FRONT;
                        if (splitBack && !splitFront && clips.containsKey(CLIP_SPLIT_PEA_BACK))
                            return CLIP_SPLIT_PEA_BACK;
                    }
                }


                if (plant.getPlantType() == PlantType.KERNEL_PULT && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction kernelPultAction = plant.getNormalAction();
                    if (kernelPultAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction kernelPultShootAction =
                            (com.workshop.models.gameModels.entities.plants.actions.ShootAction) kernelPultAction;
                        if (kernelPultShootAction.isShootingAltProjectile()
                            && clips.containsKey(CLIP_KERNEL_PULT_BUTTER)) {
                            return CLIP_KERNEL_PULT_BUTTER;
                        }
                        if (clips.containsKey(CLIP_KERNEL_PULT_KERNEL)) {
                            return CLIP_KERNEL_PULT_KERNEL;
                        }
                    }
                }


                if (plant.getPlantType() == PlantType.BOWLING_BULB && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction bowlingBulbAction = plant.getNormalAction();
                    if (bowlingBulbAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction bowlingBulbShootAction =
                            (com.workshop.models.gameModels.entities.plants.actions.ShootAction) bowlingBulbAction;
                        PlantProjectileType pendingBulbType = bowlingBulbShootAction.getPendingBulbOverrideType();
                        if (pendingBulbType == PlantProjectileType.BULB_ORANGE
                            && clips.containsKey(CLIP_BOWLING_BULB_ORANGE)) {
                            return CLIP_BOWLING_BULB_ORANGE;
                        }
                        if (pendingBulbType == PlantProjectileType.BULB_BLUE
                            && clips.containsKey(CLIP_BOWLING_BULB_BLUE)) {
                            return CLIP_BOWLING_BULB_BLUE;
                        }
                        if (clips.containsKey(CLIP_BOWLING_BULB_CYAN)) {
                            return CLIP_BOWLING_BULB_CYAN;
                        }
                    }
                }

                if (clips != null) {
                    if (clips.containsKey(CLIP_SHOOT)) return CLIP_SHOOT;
                    if (clips.containsKey(CLIP_ATTACK)) return CLIP_ATTACK;
                    if (clips.containsKey(CLIP_EXPLODE)) return CLIP_EXPLODE;
                    if (clips.containsKey(CLIP_SPECIAL)) return CLIP_SPECIAL;
                }
                return CLIP_IDLE;
            case HIT:

            case IDLE:


                if (plant.getState() == PlantState.IDLE && isArmingUp(plant)) {
                    Map<String, ClipRef> armingClips = plantAnimations.get(plant.getPlantType());
                    if (armingClips != null && armingClips.containsKey(CLIP_PLANT_IDLE)) return CLIP_PLANT_IDLE;
                }
                String wallNutIdle = resolveWallNutIdleClip(plant);
                if (wallNutIdle != null) return wallNutIdle;
            case DEAD:
            default:
                return CLIP_IDLE;
        }
    }


    private boolean isArmingUp(Plant plant) {
        com.workshop.models.gameModels.entities.plants.actions.PlantAction action = plant.getNormalAction();
        if (action instanceof com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction) {
            return !((com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction) action).isArmed();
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
            com.workshop.models.gameModels.entities.plants.actions.PlantAction wasabiAction = plant.getNormalAction();
            if (wasabiAction instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
                com.workshop.models.gameModels.entities.plants.actions.MeleeAction wasabiMelee =
                    (com.workshop.models.gameModels.entities.plants.actions.MeleeAction) wasabiAction;
                if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()) return base + "_back";
                return base + "_front";
            }
        }
        if (plant.getPlantType() == PlantType.SQUASH) {
            com.workshop.models.gameModels.entities.plants.actions.PlantAction squashAction = plant.getNormalAction();
            if (plant.getState() == PlantState.ACTIONING
                && squashAction instanceof com.workshop.models.gameModels.entities.plants.actions.SquashAction) {
                return base + (((com.workshop.models.gameModels.entities.plants.actions.SquashAction) squashAction).isCrushingBack() ? "_back" : "_front");
            }
            com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect food = plant.getPlantFoodEffect();
            if (plant.getState() == PlantState.FOOD_EFFECTING
                && food instanceof com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) {
                return base + (((com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) food).isJumpingLeft() ? "_left" : "_right");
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
        switch (plant.getPlantType()) {
            case SUN_BEAN:
                return 1;
            case WALL_NUT:
            case ENDURIAN:
            case SWEET_POTATO:
            case EXPLODE_O_NUT:
                return 4;
            default:
                return 3;
        }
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
        if (type == null) return false;
        switch (type) {
            case WALL_NUT:
            case TALL_NUT:
            case ENDURIAN:
            case EXPLODE_O_NUT:
            case PUMPKIN:
            case SUN_BEAN:
                return true;
            default:
                return false;
        }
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

    private static final class ArmorOverlay {
        final String pamPath;
        final String clipName;
        final String partName;
        final float holdTime;

        ArmorOverlay(String pamPath, String clipName, String partName, float holdTime) {
            this.pamPath = pamPath;
            this.clipName = clipName;
            this.partName = partName;
            this.holdTime = holdTime;
        }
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
        if (type == null) return 1f;
        switch (type) {
            default:
                return 1f;
        }
    }

    private String getPamPathForPlant(PlantType type) {

        switch (type) {
            case SUNFLOWER:
                return "768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM";
            case TWIN_SUNFLOWER:
                return "768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM";
            case SUN_SHROOM:
                return "768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM";
            case PRIMAL_SUNFLOWER:
                return "768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM";
            case GOLD_BLOOM:
                return "768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM";

            case PEASHOOTER:
                return "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM";
            case REPEATER:
                return "768/INITIAL/PLANT/REPEATER/REPEATER.PAM";
            case THREEPEATER:
                return "768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM";
            case SNOW_PEA:
                return "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM";
            case ROTOBAGA:
                return "768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM";
            case PEA_POD:
                return "768/FULL/PLANT/PEAPOD/PEAPOD.PAM";
            case SPLIT_PEA:
                return "768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM";
            case CITRON:
                return "768/FULL/PLANT/CITRON/CITRON.PAM";
            case CAULIPOWER:
                return "768/INITIAL/PLANT/CAULIPOWER/CAULIPOWER.PAM";
            case ELECTRIC_BLUEBERRY:
                return "768/INITIAL/PLANT/ELECTRICBLUEBERRY/ELECTRICBLUEBERRY.PAM";
            case BOWLING_BULB:
                return "768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM";
            case CACTUS:
                return "768/INITIAL/PLANT/CACTUS/CACTUS.PAM";
            case FIRE_PEASHOOTER:
                return "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM";
            case STARFRUIT:
                return "768/INITIAL/PLANT/STARFRUIT/STARFRUIT.PAM";
            case GOO_PEASHOOTER:
                return "768/INITIAL/PLANT/GOOPEASHOOTER/GOOPEASHOOTER.PAM";
            case MEGA_GATLING_PEA:
                return "768/INITIAL/PLANT/MEGAGATLING/MEGAGATLING.PAM";
            case SEA_SHROOM:
                return "768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM";
            case PUFF_SHROOM:
                return "768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM";
            case FUME_SHROOM:
                return "768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM";

            case CABBAGE_PULT:
                return "768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM";
            case KERNEL_PULT:
                return "768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM";
            case MELON_PULT:
                return "768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM";
            case WINTER_MELON:
                return "768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM";
            case PEPPER_PULT:
                return "768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM";

            case POTATO_MINE:
                return "768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM";
            case PRIMAL_POTATO_MINE:
                return "768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM";
            case CHERRY_BOMB:
                return "768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM";
            case SQUASH:
                return "768/INITIAL/PLANT/SQUASH/SQUASH.PAM";
            case GRAPESHOT:
                return "768/INITIAL/PLANT/GRAPESHOT/GRAPESHOT.PAM";
            case JALAPENO:
                return "768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM";
            case DOOM_SHROOM:
                return "768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM";
            case TANGLE_KELP:
                return "768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM";
            case ICEBERG_LETTUCE:
                return "768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM";

            case BONK_CHOY:
                return "768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM";
            case PHAT_BEET:
                return "768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM";
            case CHOMPER:
                return "768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM";
            case WASABI_WHIP:
                return "768/INITIAL/PLANT/WASABIWHIP/WASABIWHIP.PAM";
            case KIWIBEAST:
                return "768/INITIAL/PLANT/KIWIBEAST/KIWIBEAST.PAM";

            case WALL_NUT:
                return "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM";
            case TALL_NUT:
                return "768/FULL/PLANT/TALLNUT/TALLNUT.PAM";
            case ENDURIAN:
                return "768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM";
            case GARLIC:
                return "768/FULL/PLANT/GARLIC/GARLIC.PAM";
            case SWEET_POTATO:
                return "768/INITIAL/PLANT/SWEETPOTATO/SWEETPOTATO.PAM";
            case EXPLODE_O_NUT:
                return "768/INITIAL/PLANT/EXPLODEONUT/EXPLODEONUT.PAM";
            case PUMPKIN:
                return "768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM";
            case SUN_BEAN:
                return "768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM";

            case TORCHWOOD:
                return "768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM";
            case MAGNET_SHROOM:
                return "768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM";
            case HYPNO_SHROOM:
                return "768/INITIAL/PLANT/HYPNOSHROOM/HYPNOSHROOM.PAM";
            case CAT_TAIL:
                return "768/FULL/PLANT/SWEETHEARTSNARE/SWEETHEARTSNARE.PAM";
            case IMITATER:
                return "768/INITIAL/PLANT/IMITATER/IMITATER.PAM";
            case ICE_SHROOM:
                return "768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM";
            case LILY_PAD:
                return "768/FULL/PLANT/LILYPAD/LILYPAD.PAM";
            case HOT_POTATO:
                return "768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM";
            case GRAVE_BUSTER:
                return "768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM";

            case ENLIGHTEN_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM";
            case APPEASE_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM";
            case ARMA_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM";
            case BOMBARD_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM";
            case ENFORCE_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM";
            case REINFORCE_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM";
            case ENCHANT_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM";
            case PIERCE_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/CONTAINMINT/CONTAINMINT.PAM";
            case CAT_TAIL_MINT:
                return "768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM";

            default:
                return null;
        }
    }
}
