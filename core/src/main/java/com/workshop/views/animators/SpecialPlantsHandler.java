package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.MeleeAction;
import com.workshop.models.gameModels.entities.plants.actions.PlantAction;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.plants.actions.SquashAction;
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
import java.util.Map;

public class SpecialPlantsHandler {
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations;
    private ClipRef kiwiBeastSoundRingClip;
    private Rectangle kiwiBeastSoundRingBounds;

    public SpecialPlantsHandler(PamPlayer pamPlayer, HandleMapServices mapServices,
                                Map<PlantType, Map<String, ClipRef>> plantAnimations) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        this.plantAnimations = plantAnimations;
        loadKiwiBeastSoundRingClip();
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

    public void drawKiwiBeastSoundRing(Batch batch, Plant plant, float stateTime, float x, float y) {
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

    public String resolveFoodEffectingState(Plant plant) {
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

    public String resolveSquashAndWasabiAction(Plant plant, Map<String, ClipRef> clips) {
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

    public String resolvePeasAndPultsAction(Plant plant, Map<String, ClipRef> clips) {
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

    public String resolveWallNutIdleClip(Plant plant) {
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
}
