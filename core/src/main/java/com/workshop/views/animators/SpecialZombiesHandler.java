package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import static com.workshop.views.animators.ZombieAnimatorData.*;

public class SpecialZombiesHandler {
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;
    private ClipRef arcadeMachineClip;
    private ClipRef pianoInstrumentIdleClip;
    private ClipRef pianoInstrumentPlayClip;

    public SpecialZombiesHandler(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadArcadeMachineClip();
        loadPianoInstrumentClips();
    }

    private void loadArcadeMachineClip() {
        if (ARCADE_MACHINE_PAM_PATH == null || ARCADE_MACHINE_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ARCADE_MACHINE_PAM_PATH);
            arcadeMachineClip = pamPlayer.getClip(ARCADE_MACHINE_PAM_PATH, ARCADE_MACHINE_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load arcade machine PAM: " + ARCADE_MACHINE_PAM_PATH, e);
        }
    }

    public void drawArcadeMachine(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (arcadeMachineClip == null || zombie == null || !zombie.isPushingArcadeMachine()) return;
        float offset = mapServices.getTileWidth() * ARCADE_MACHINE_FRONT_OFFSET_TILES + ARCADE_MACHINE_EXTRA_PIXELS;
        float machineX = zombie.isHypnotized() ? x + offset : x - offset;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, arcadeMachineClip, stateTime, machineX, y, scaleX,
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    private void loadPianoInstrumentClips() {
        if (PIANO_INSTRUMENT_PAM_PATH == null) return;
        try {
            pamPlayer.loadSync(PIANO_INSTRUMENT_PAM_PATH);
            pianoInstrumentIdleClip = tryGetClip(PIANO_INSTRUMENT_PAM_PATH, PIANO_INSTRUMENT_IDLE_CLIP);
            pianoInstrumentPlayClip = tryGetClip(PIANO_INSTRUMENT_PAM_PATH, PIANO_INSTRUMENT_PLAY_CLIP);
            if (pianoInstrumentPlayClip == null) pianoInstrumentPlayClip = pianoInstrumentIdleClip;
            if (pianoInstrumentIdleClip == null) pianoInstrumentIdleClip = pianoInstrumentPlayClip;
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load piano instrument PAM: " + PIANO_INSTRUMENT_PAM_PATH, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void drawPianoInstrument(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (zombie == null || zombie.getType() != ZombieType.PIANO) return;
        boolean playing = zombie.getZombieState() == ZombieState.USING_ABILITY;
        ClipRef clip = playing ? pianoInstrumentPlayClip : pianoInstrumentIdleClip;
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX,
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    public void applySpecialVisibility(ZombiePartVisibility visibilityMap, ZombieType type, Zombie zombie) {
        if (zombie != null && type == ZombieType.EXPLORER && !zombie.isTorchLit()) {
            visibilityMap.hideContaining("torch_fire_");
        }
        if (zombie != null && type == ZombieType.PROSPECTOR && !zombie.isDynamiteLit()) {
            visibilityMap.hideContaining("dynamite");
        }
        if (zombie != null && type == ZombieType.BARREL_ROLLER && !zombie.hasAttachedBarrel()) {
            visibilityMap.hideContaining("barrel", "zombie");
        }
        if (zombie != null && type == ZombieType.GARGANTUAR && zombie.hasThrownImp()) {
            visibilityMap.hideContaining("imp");
        }
    }
}
