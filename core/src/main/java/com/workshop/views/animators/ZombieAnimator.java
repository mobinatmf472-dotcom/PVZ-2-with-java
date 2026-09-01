package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.effects.Butter;
import com.workshop.models.gameModels.effects.Chilled;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;
import java.util.*;

public class ZombieAnimator {
    private static final String CLIP_WALK = "walk";
    private static final String CLIP_EAT = "eat";
    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_DEATH = "death";
    private static final String CLIP_SPECIAL_ABILITY = "special_ability";
    private static final String CLIP_WALK_NEWSPAPER = "walk_newspaper";
    private static final String CLIP_EAT_NEWSPAPER = "eat_newspaper";
    private static final String CLIP_IDLE_NEWSPAPER = "idle_newspaper";

    private static final List<String> CLIP_WALK_NAMES = Arrays.asList(
        "walk_newspaper", CLIP_WALK, "walking", "run", "push", "animation", "idle"
    );
    private static final List<String> CLIP_EAT_NAMES = Arrays.asList(
        "eat_newspaper", CLIP_EAT, "attack", "bite", "chew"
    );
    private static final List<String> CLIP_IDLE_NAMES = Arrays.asList(
        "idle_newspaper", CLIP_IDLE, "loop", "animation", "play"
    );
    private static final List<String> CLIP_DEATH_NAMES = Arrays.asList(
        CLIP_DEATH, "die", "normal_death", "death_normal", "dying", "death_newspaper"
    );

    private static final float ARM_LOSS_HEALTH_PERCENT = 0f;
    private static final float DAMAGED_ARMOR_PERCENT = 2f / 3f;
    private static final float CRITICAL_ARMOR_PERCENT = 1f / 3f;
    private static final String ARM_PART = "zombie_arm_outer_lower";
    private static final String HEAD_PART = "zombie_skull";
    private static final String BUTTER_PART = "butter";

    private static final Map<ArmorType, String[]> ARMOR_PARTS = new EnumMap<>(ArmorType.class);
    static {
        ARMOR_PARTS.put(ArmorType.CONE, new String[]{
            "zombie_armor_cone_norm", "zombie_armor_cone_damage_01", "zombie_armor_cone_damage_02"
        });
        ARMOR_PARTS.put(ArmorType.BUCKET, new String[]{
            "zombie_armor_bucket_norm", "zombie_armor_bucket_damage_01", "zombie_armor_bucket_damage_02"
        });
        ARMOR_PARTS.put(ArmorType.BLOCK, new String[]{
            "zombie_armor_brick_norm", "zombie_armor_brick_damage_01", "zombie_armor_brick_damage_02"
        });
        ARMOR_PARTS.put(ArmorType.HELMET, new String[]{
            "zombie_crown_armor", "_zombie_crown_armor", "zombie_armor_crown", "_zombie_armor_crown",
            "_zombie_armor_crown_states", "zombie_armor_crown_states", "zombie_dark_crown_armor",
            "_zombie_dark_armor_crown", "zombie_armor_crown_norm", "zombie_crown_armor_norm",
            "zombie_dark_armor_crown_norm", "_zombie_dark_armor_crown_states", "_zombie_armor_crown_norm",
            "zombie_helmet_armor", "_zombie_helmet_armor", "zombie_armor_helmet", "_zombie_armor_helmet",
            "_zombie_armor_helmet_states", "zombie_armor_helmet_norm", "zombie_dark_helmet_armor",
            "_zombie_dark_armor_helmet", "zombie_helmet_armor_norm", "zombie_dark_armor_helmet_norm",
            "_zombie_dark_armor_helmet_states", "zombie_knight_armor", "_zombie_knight_armor",
            "zombie_armor_knight", "_zombie_armor_knight", "_zombie_armor_knight_states",
            "zombie_dark_knight_armor", "_zombie_dark_armor_knight", "zombie_armor_knight_norm",
            "zombie_knight_armor_norm", "zombie_armor_knight_helmet", "_zombie_armor_knight_helmet",
            "zombie_knight_helmet", "_zombie_knight_helmet", "zombie_dark_knight_helmet",
            "_zombie_dark_knight_helmet", "zombie_armor_helmet_dark"
        });
        ARMOR_PARTS.put(ArmorType.CHAIN_MAIL, new String[]{
            "zombie_shoulder_armor", "_zombie_shoulder_armor", "zombie_armor_shoulder",
            "_zombie_armor_shoulder", "_zombie_armor_shoulder_states", "zombie_dark_shoulder_armor",
            "_zombie_dark_armor_shoulder", "zombie_armor_chainmail", "zombie_shoulder_armor_norm"
        });
        ARMOR_PARTS.put(ArmorType.NEWSPAPER, new String[]{
            "_zombie_newspaper", "_zombie_newspaper_dmg1", "_zombie_newspaper_dmg2"
        });
        ARMOR_PARTS.put(ArmorType.BARREL, new String[]{
            "zombie_armor_barrel_norm", "zombie_armor_barrel_dmg1", "zombie_armor_barrel_dmg2"
        });
        ARMOR_PARTS.put(ArmorType.ARCADE_MACHINE, new String[]{
            "zombie_armor_arcade_norm", "zombie_armor_arcade_dmg1", "zombie_armor_arcade_dmg2"
        });
        ARMOR_PARTS.put(ArmorType.ICE_BLOCK, new String[]{
            "zombie_armor_iceblock_norm", "zombie_armor_iceblock_dmg1", "zombie_armor_iceblock_dmg2"
        });
    }

    private static final Map<ZombieType, String> SPECIAL_ABILITY_CLIP_NAMES = new EnumMap<>(ZombieType.class);
    static {
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.GARGANTUAR, "fire");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.ALLSTAR, "kick");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.RA, "power");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.TURQUOISE, "power");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.SNORKEL, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.HUNTER, "throw");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.OCTOPUS, "toss");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.TOMB_RAISER, "power");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.JALAPENO_ZOMBIE, "fire_breath_start");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.FISHERMAN, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.JUGGLER, "spin");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.WIZARD, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.KING, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.PIANO, "play");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.BARREL_ROLLER, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.PEASHOOTER_ZOMBIE, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.SQUASH_ZOMBIE, null);
    }

    private static final Set<ZombieType> SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES = EnumSet.of(
        ZombieType.GARGANTUAR, ZombieType.ALLSTAR, ZombieType.RA, ZombieType.TURQUOISE,
        ZombieType.SNORKEL, ZombieType.HUNTER, ZombieType.OCTOPUS, ZombieType.PIANO, ZombieType.JUGGLER
    );

    private static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);
    private static final Color CHILLED_TINT = new Color(0.62f, 0.98f, 1f, 1f);
    private static final Color NEAR_FINISH_TINT = new Color(1f, 0.65f, 0.65f, 1f);
    private static final Color HYPNOTIZED_TINT = new Color(0.85f, 0.7f, 1f, 1f);
    private static final Color SUBMERGED_TINT = new Color(0.18f, 0.42f, 0.78f, 1f);
    private static final Color GLOWING_TINT = new Color(0.45f, 1f, 0.45f, 1f);
    private static final Color SUN_ZOMBIE_TINT = new Color(1f, 0.85f, 0.1f, 1f);

    private static final String ICE_EFFECT_PAM_PATH =
        "768/INITIAL/EFFECTS/ICEBLOOM_ICE_BLOCK_ZOMBIE/ICEBLOOM_ICE_BLOCK_ZOMBIE.PAM";
    private static final String ICE_EFFECT_CLIP_NAME = "idle";
    private ClipRef iceEffectClip;

    private static final String TORNADO_EFFECT_PAM_PATH = "768/INITIAL/EFFECTS/SANDSTORM_TOP/SANDSTORM_TOP.PAM";
    private static final String TORNADO_EFFECT_CLIP_NAME = "loop";
    private ClipRef tornadoEffectClip;

    private static final String ARCADE_MACHINE_PAM_PATH = "768/FULL/EFFECTS/80S_ARCADE_CABINET/80S_ARCADE_CABINET.PAM";
    private static final String ARCADE_MACHINE_CLIP_NAME = "idle";
    private static final float ARCADE_MACHINE_FRONT_OFFSET_TILES = 1.0f;
    private static final float ARCADE_MACHINE_EXTRA_PIXELS = 20f;
    private ClipRef arcadeMachineClip;

    private static final String PIANO_INSTRUMENT_PAM_PATH = "768/FULL/ZOMBIE/PIANO/PIANO.PAM";
    private static final String PIANO_INSTRUMENT_IDLE_CLIP = "idle";
    private static final String PIANO_INSTRUMENT_PLAY_CLIP = "play";
    private ClipRef pianoInstrumentIdleClip;
    private ClipRef pianoInstrumentPlayClip;

    private static final String ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH =
        "768/INITIAL/EFFECTS/ELECTRICBLUEBERRY_CLOUD_PROJECTILE/"
            + "ELECTRICBLUEBERRY_CLOUD_PROJECTILE.PAM";
    private static final String ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME = "start";

    private static final String CAULIPOWER_TARGET_FX_PAM_PATH =
        "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM";
    private static final String CAULIPOWER_TARGET_FX_CLIP_NAME = "animation3";

    private static final String MAGNET_TARGET_FX_PAM_PATH =
        "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM";
    private static final String MAGNET_TARGET_FX_CLIP_NAME = "animation";

    private ClipRef electricBlueberryCloudClip;
    private Rectangle electricBlueberryCloudBounds;
    private ClipRef caulipowerTargetFxClip;
    private Rectangle caulipowerTargetFxBounds;
    private ClipRef magnetTargetFxClip;
    private Rectangle magnetTargetFxBounds;

    private final Map<ZombieType, Map<String, ClipRef>> zombieAnimations = new HashMap<>();
    private Map<String, ClipRef> fallbackClips = null;
    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ZombieAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllZombieAnimations();
        loadIceEffectClip();
        loadTornadoEffectClip();
        loadAttackFxClips();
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

    private void loadIceEffectClip() {
        if (ICE_EFFECT_PAM_PATH == null || ICE_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ICE_EFFECT_PAM_PATH);
            iceEffectClip = pamPlayer.getClip(ICE_EFFECT_PAM_PATH, ICE_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load ice effect PAM: " + ICE_EFFECT_PAM_PATH, e);
        }
    }

    private void drawIceEffect(Batch batch, float stateTime, float x, float y) {
        if (iceEffectClip == null) return;
        pamPlayer.draw(batch, iceEffectClip, stateTime, x, y,
            UniversalPamScale.scaleX(pamPlayer, mapServices),
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    private void loadAttackFxClips() {
        electricBlueberryCloudClip = loadAttackFxClip(ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH,
            ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME, "electric blueberry cloud");
        if (electricBlueberryCloudClip != null && ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH != null) {
            try {
                electricBlueberryCloudBounds = pamPlayer.bounds(ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH,
                    ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME);
            } catch (Exception ignored) { }
        }
        caulipowerTargetFxClip = loadAttackFxClip(CAULIPOWER_TARGET_FX_PAM_PATH,
            CAULIPOWER_TARGET_FX_CLIP_NAME, "caulipower target fx");
        if (caulipowerTargetFxClip != null && CAULIPOWER_TARGET_FX_PAM_PATH != null) {
            try {
                caulipowerTargetFxBounds = pamPlayer.bounds(CAULIPOWER_TARGET_FX_PAM_PATH,
                    CAULIPOWER_TARGET_FX_CLIP_NAME);
            } catch (Exception ignored) { }
        }
        magnetTargetFxClip = loadAttackFxClip(MAGNET_TARGET_FX_PAM_PATH,
            MAGNET_TARGET_FX_CLIP_NAME, "magnet target fx");
        if (magnetTargetFxClip != null && MAGNET_TARGET_FX_PAM_PATH != null) {
            try {
                magnetTargetFxBounds = pamPlayer.bounds(MAGNET_TARGET_FX_PAM_PATH, MAGNET_TARGET_FX_CLIP_NAME);
            } catch (Exception ignored) { }
        }
    }

    private ClipRef loadAttackFxClip(String pamPath, String clipName, String label) {
        if (pamPath == null || clipName == null) return null;
        try {
            pamPlayer.loadSync(pamPath);
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load " + label + " PAM: " + pamPath, e);
            return null;
        }
    }

    private void drawAttackFx(Batch batch, Zombie zombie, float x, float y) {
        if (zombie == null) return;
        ZombieAttackFx fx = zombie.getAttackFx();
        if (fx == null || fx == ZombieAttackFx.NONE) return;
        float fxTime = zombie.getAttackFxSeconds();
        switch (fx) {
            case THUNDER_CLOUD:
                drawAttackFxClip(batch, electricBlueberryCloudClip, electricBlueberryCloudBounds,
                    fxTime, x, y + mapServices.getTileHeight() * 0.7f);
                break;
            case CAULIPOWER_FRONT:
                drawAttackFxClip(batch, caulipowerTargetFxClip, caulipowerTargetFxBounds,
                    fxTime, x + frontOffsetX(zombie), y);
                break;
            case MAGNET_FRONT:
                drawAttackFxClip(batch, magnetTargetFxClip, magnetTargetFxBounds,
                    fxTime, x + frontOffsetX(zombie), y);
                break;
            default:
                break;
        }
    }

    private float frontOffsetX(Zombie zombie) {
        float offset = mapServices.getTileWidth() * 0.4f;
        return zombie != null && zombie.isHypnotized() ? offset : -offset;
    }

    private void drawAttackFxClip(Batch batch, ClipRef clip, Rectangle bounds, float stateTime, float x, float y) {
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void loadTornadoEffectClip() {
        if (TORNADO_EFFECT_PAM_PATH == null || TORNADO_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(TORNADO_EFFECT_PAM_PATH);
            tornadoEffectClip = pamPlayer.getClip(TORNADO_EFFECT_PAM_PATH, TORNADO_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load tornado effect PAM: " + TORNADO_EFFECT_PAM_PATH, e);
        }
    }

    public void drawTornadoEffect(Batch batch, float stateTime, float x, float y) {
        if (tornadoEffectClip == null) return;
        pamPlayer.draw(batch, tornadoEffectClip, stateTime, x, y,
            UniversalPamScale.scaleX(pamPlayer, mapServices),
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    private void loadAllZombieAnimations() {
        for (ZombieType type : ZombieType.values()) {
            String pamPath = loadFirstAvailablePamPath(type);
            if (pamPath != null) {
                loadZombieClipsForType(type, pamPath);
            }
        }
    }

    private void loadZombieClipsForType(ZombieType type, String pamPath) {
        Map<String, ClipRef> clips = new HashMap<>();
        putClipIfPresent(clips, pamPath, CLIP_WALK_NEWSPAPER);
        putClipIfPresent(clips, pamPath, CLIP_EAT_NEWSPAPER);
        putClipIfPresent(clips, pamPath, CLIP_IDLE_NEWSPAPER);
        ClipRef walkClip = tryGetClipExcluding(pamPath, CLIP_WALK_NAMES, CLIP_WALK_NEWSPAPER);
        if (walkClip != null) clips.put(CLIP_WALK, walkClip);
        ClipRef eatClip = tryGetClipExcluding(pamPath, CLIP_EAT_NAMES, CLIP_EAT_NEWSPAPER);
        if (eatClip != null) clips.put(CLIP_EAT, eatClip);
        ClipRef idleClip = tryGetClipExcluding(pamPath, CLIP_IDLE_NAMES, CLIP_IDLE_NEWSPAPER);
        if (idleClip != null) clips.put(CLIP_IDLE, idleClip);
        ClipRef deathClip = tryGetFirstMatchingClip(pamPath, CLIP_DEATH_NAMES);
        if (deathClip != null) clips.put(CLIP_DEATH, deathClip);
        String specialAbilityClipName = SPECIAL_ABILITY_CLIP_NAMES.get(type);
        if (specialAbilityClipName != null) {
            ClipRef specialAbilityClip = tryGetClip(pamPath, specialAbilityClipName);
            if (specialAbilityClip != null) {
                clips.put(CLIP_SPECIAL_ABILITY, specialAbilityClip);
                clips.put(specialAbilityClipName, specialAbilityClip);
            }
        }
        if (type == ZombieType.GARGANTUAR) {
            putClipIfPresent(clips, pamPath, "smash_left");
            putClipIfPresent(clips, pamPath, "cannon_fire");
            putClipIfPresent(clips, pamPath, "fire");
        }
        fillMissingBodyClips(clips);
        if (!clips.isEmpty()) {
            zombieAnimations.put(type, clips);
            if (fallbackClips == null) fallbackClips = clips;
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

    private ClipRef tryGetFirstMatchingClip(String pamPath, List<String> candidateNames) {
        if (candidateNames == null) return null;
        for (String candidateName : candidateNames) {
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return clip;
        }
        return null;
    }

    private void putClipIfPresent(Map<String, ClipRef> clips, String pamPath, String clipName) {
        ClipRef clip = tryGetClip(pamPath, clipName);
        if (clip != null) clips.put(clipName, clip);
    }

    private boolean isOneShotClip(String state) {
        return "smash_left".equals(state) || "cannon_fire".equals(state) || "fire".equals(state);
    }

    private ClipRef tryGetClipExcluding(String pamPath, List<String> candidateNames, String excludedName) {
        if (candidateNames == null) return null;
        for (String candidateName : candidateNames) {
            if (candidateName == null || candidateName.equals(excludedName)) continue;
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return clip;
        }
        return null;
    }

    private boolean hasNewspaperArmor(Zombie zombie) {
        return zombie != null && zombie.getType() == ZombieType.NEWS_PAPER
            && zombie.getArmors() != null && zombie.getArmors().contains(ArmorType.NEWSPAPER);
    }

    private boolean hasNewspaperArmor(List<ArmorType> armors) {
        return armors != null && armors.contains(ArmorType.NEWSPAPER);
    }

    private String loadFirstAvailablePamPath(ZombieType type) {
        for (String path : getPamPathsForZombie(type)) {
            if (path == null) continue;
            try {
                pamPlayer.loadSync(path);
                return path;
            } catch (Exception e) {
                Gdx.app.error("ZombieAnimator", "Could not load PAM for " + type + ": " + path, e);
            }
        }
        return null;
    }

    private String[] getPamPathsForZombie(ZombieType type) {
        String primary = getPamPathForZombie(type);
        if (type == ZombieType.PIANO) {
            return new String[]{"768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM", primary};
        }
        if (type == ZombieType.KING) {
            return new String[]{
                primary, "768/FULL/ZOMBIE/ZOMBIE_KING/ZOMBIE_KING.PAM", "768/FULL/ZOMBIE/KING/KING.PAM"
            };
        }
        return primary == null ? new String[0] : new String[]{primary};
    }

    private void fillMissingBodyClips(Map<String, ClipRef> clips) {
        ClipRef any = null;
        for (ClipRef clip : clips.values()) {
            if (clip != null) {
                any = clip;
                break;
            }
        }
        if (any == null) return;
        if (!clips.containsKey(CLIP_WALK)) clips.put(CLIP_WALK, any);
        if (!clips.containsKey(CLIP_IDLE)) clips.put(CLIP_IDLE, any);
        if (!clips.containsKey(CLIP_EAT)) clips.put(CLIP_EAT, any);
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

    private void drawPianoInstrument(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (zombie == null || zombie.getType() != ZombieType.PIANO) return;
        boolean playing = zombie.getZombieState() == ZombieState.USING_ABILITY;
        ClipRef clip = playing ? pianoInstrumentPlayClip : pianoInstrumentIdleClip;
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX,
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    private void drawArcadeMachine(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (arcadeMachineClip == null || zombie == null || !zombie.isPushingArcadeMachine()) return;
        float offset = mapServices.getTileWidth() * ARCADE_MACHINE_FRONT_OFFSET_TILES + ARCADE_MACHINE_EXTRA_PIXELS;
        float machineX = zombie.isHypnotized() ? x + offset : x - offset;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, arcadeMachineClip, stateTime, machineX, y, scaleX,
            UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    public void drawZombie(Batch batch, ZombieType type, String state, float stateTime, float x, float y) {
        paintZombieInternal(batch, type, state, stateTime, x, y, 1f, null, null,
            false, false, null, false, false, null);
    }

    public void drawZombie(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        paintZombie(batch, zombie, resolveState(zombie), stateTime, x, y);
    }

    public void paintZombie(Batch batch, Zombie zombie, String state, float stateTime, float x, float y) {
        float healthPercent = zombie.getFirstHp() > 0 ?
            Math.max(0f, (float) zombie.getHp() / zombie.getFirstHp()) : 1f;
        boolean dead = zombie.isDeadOrDying();
        boolean buttered = false;
        boolean chilled = false;
        boolean frozen = zombie.isFrozenSolid();

        for (com.workshop.models.gameModels.effects.Effect effect : zombie.getEffects()) {
            if (effect instanceof Butter) buttered = true;
            else if (effect instanceof Chilled) chilled = true;
            else if (effect instanceof ZombieFrozen) frozen = true;
        }

        Color tint = resolveTint(zombie, frozen, chilled);
        boolean submerged = zombie.isSubmerged();
        boolean hitFlash = !frozen && !chilled && !submerged && !dead && zombie.isHit();

        if (frozen) {
            drawIceEffect(batch, stateTime, x, y);
        }

        drawPianoInstrument(batch, zombie, stateTime, x, y);
        boolean flipX = zombie.isHypnotized() ^ zombie.isComingFromBehind();
        paintZombieInternal(batch, zombie.getType(), state, stateTime, x, y,
            healthPercent, zombie.getArmors(), zombie.getArmorsHp(),
            dead, buttered, tint, hitFlash, flipX, zombie);

        drawArcadeMachine(batch, zombie, stateTime, x, y);
        drawAttackFx(batch, zombie, x, y);
    }

    private String resolveState(Zombie zombie) {
        return resolveClipForState(zombie, zombie.getZombieState());
    }

    private String resolveClipForState(Zombie zombie, ZombieState state) {
        boolean newspaper = hasNewspaperArmor(zombie);
        switch (state) {
            case ATTACKING:
                String attackClip = zombie != null ? zombie.getAttackAnimClipName() : null;
                if (attackClip != null) return attackClip;
                return newspaper ? CLIP_EAT_NEWSPAPER : CLIP_EAT;
            case IDLE:
                return newspaper ? CLIP_IDLE_NEWSPAPER : CLIP_IDLE;
            case DEAD:
            case POWDERED:
                return CLIP_DEATH;
            case USING_ABILITY:
                String abilityClip = zombie != null ? zombie.getAbilityAnimClipName() : null;
                if (abilityClip != null) return abilityClip;
                return SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES.contains(zombie.getType())
                    ? CLIP_SPECIAL_ABILITY : CLIP_IDLE;
            case MOVING:
            case HIT:
            case FLYING:
            default:
                if (zombie != null && zombie.getType() == ZombieType.PIANO) return CLIP_IDLE;
                return newspaper ? CLIP_WALK_NEWSPAPER : CLIP_WALK;
        }
    }

    public String resolveAnimStateKey(Zombie zombie) {
        String key = zombie.getZombieState().name();
        if (hasNewspaperArmor(zombie)) key += "_newspaper";
        String clip = resolveClipForState(zombie, zombie.getZombieState());
        if (clip != null) key += "_" + clip;
        return key;
    }

    private Color resolveTint(Zombie zombie, boolean frozen, boolean chilled) {
        if (frozen) return FROZEN_TINT;
        if (zombie != null && zombie.isSubmerged()) return SUBMERGED_TINT;
        if (chilled) return CHILLED_TINT;
        if (zombie.isNearFinishLine()) return NEAR_FINISH_TINT;
        if (zombie.isHypnotized()) return HYPNOTIZED_TINT;
        if (zombie != null && zombie.isGlowing()) return GLOWING_TINT;
        if (zombie != null && zombie.getType() == ZombieType.SUN_ZOMBIE) return SUN_ZOMBIE_TINT;
        return null;
    }

    private void paintZombieInternal(Batch batch, ZombieType type, String state, float stateTime, float x, float y,
                                     float healthPercent, List<ArmorType> armors, List<Integer> armorsHp,
                                     boolean dead, boolean buttered, Color tint, boolean hitFlash, boolean flipX,
                                     Zombie zombie) {
        ClipRef clip = getZombieClip(type, state);
        if (clip == null) return;
        Map<String, Boolean> visibilityMap = buildVisibilityMap(
            type, healthPercent, armors, armorsHp, dead, buttered, zombie);
        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }
        if (hitFlash) HitFlashShader.begin(batch);
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (flipX) scaleX = -scaleX;
        boolean loop = !isOneShotClip(state);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX,
            UniversalPamScale.scaleY(pamPlayer, mapServices), loop, visibilityMap);
        if (hitFlash) HitFlashShader.end(batch);
        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }

    private ClipRef getZombieClip(ZombieType type, String state) {
        Map<String, ClipRef> clips = zombieAnimations.get(type);
        if (clips == null || clips.isEmpty()) {
            ZombieType baseType = getBaseZombieType(type);
            if (baseType != type) clips = zombieAnimations.get(baseType);
        }
        if (clips == null || clips.isEmpty()) clips = fallbackClips;
        if (clips == null) return null;

        ClipRef clip = clips.get(state);
        if (clip == null && CLIP_WALK_NEWSPAPER.equals(state)) clip = clips.get(CLIP_WALK);
        if (clip == null && CLIP_EAT_NEWSPAPER.equals(state)) clip = clips.get(CLIP_EAT);
        if (clip == null && CLIP_IDLE_NEWSPAPER.equals(state)) clip = clips.get(CLIP_IDLE);
        if (clip == null && CLIP_SPECIAL_ABILITY.equals(state)) clip = clips.get(CLIP_IDLE);
        if (clip == null && "cannon_fire".equals(state)) {
            clip = clips.get(CLIP_SPECIAL_ABILITY);
            if (clip == null) clip = clips.get("fire");
        }
        if (clip == null && "smash_left".equals(state)) clip = clips.get(CLIP_EAT);
        if (clip == null) clip = clips.get(CLIP_WALK);
        if (clip == null) clip = clips.get(CLIP_IDLE);
        if (clip == null) {
            for (ClipRef candidate : clips.values()) {
                if (candidate != null) {
                    clip = candidate;
                    break;
                }
            }
        }
        if (clip == null && fallbackClips != null && fallbackClips != clips) {
            clip = fallbackClips.get(CLIP_WALK);
            if (clip == null) clip = fallbackClips.get(CLIP_IDLE);
        }
        return clip;
    }

    private Map<String, Boolean> buildVisibilityMap(ZombieType type, float healthPercent, List<ArmorType> armors,
                                                    List<Integer> armorsHp, boolean dead, boolean buttered,
                                                    Zombie zombie) {
        ZombiePartVisibility visibilityMap = new ZombiePartVisibility();
        List<ArmorType> effectiveArmors = armors;
        if (type == ZombieType.KNIGHT && (effectiveArmors == null || effectiveArmors.isEmpty())) {
            effectiveArmors = List.of(ArmorType.HELMET, ArmorType.CHAIN_MAIL);
        }
        buildArmorVisibility(visibilityMap, effectiveArmors, armorsHp);
        if (!hasNewspaperArmor(effectiveArmors)) {
            String[] newspaperParts = ARMOR_PARTS.get(ArmorType.NEWSPAPER);
            if (newspaperParts != null) {
                for (String part : newspaperParts) {
                    visibilityMap.put(part, false);
                }
            }
        }
        if (dead || healthPercent <= ARM_LOSS_HEALTH_PERCENT) visibilityMap.put(ARM_PART, false);
        if (dead) visibilityMap.put(HEAD_PART, false);
        if (buttered) visibilityMap.put(BUTTER_PART, true);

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
        return visibilityMap;
    }

    private void buildArmorVisibility(ZombiePartVisibility visibilityMap, List<ArmorType> armors,
                                      List<Integer> armorsHp) {
        if (armors == null) return;
        for (int i = 0; i < armors.size(); i++) {
            ArmorType armor = armors.get(i);
            if (armor == ArmorType.ARCADE_MACHINE || armor == ArmorType.BARREL) continue;
            String[] parts = ARMOR_PARTS.get(armor);
            if (parts == null) continue;
            int maxHp = armor.getHp();
            int currentHp = (armorsHp != null && i < armorsHp.size()) ? armorsHp.get(i) : maxHp;
            float armorRatio = maxHp > 0 ? (float) currentHp / maxHp : 0f;
            if (armor == ArmorType.HELMET || armor == ArmorType.CHAIN_MAIL) {
                for (String part : parts) {
                    if (part != null && !part.isEmpty()) visibilityMap.put(part, true);
                }
                continue;
            }
            String armorPart;
            if (armorRatio > DAMAGED_ARMOR_PERCENT) armorPart = parts[0];
            else if (armorRatio > CRITICAL_ARMOR_PERCENT) armorPart = parts[1];
            else armorPart = parts[2];
            for (String part : parts) visibilityMap.put(part, false);
            visibilityMap.put(armorPart, true);
        }
    }

    private ZombieType getBaseZombieType(ZombieType type) {
        switch (type) {
            case CONE_HEAD:
            case BUCKET_HEAD:
            case BRICK_HEAD:
            case KNIGHT: return ZombieType.DEFAULT;
            default: return type;
        }
    }

    private String getPamPathForZombie(ZombieType type) {
        String path = getPamPathForBasicAndSpecialZombies(type);
        if (path != null) return path;
        path = getPamPathForBeachAndIceAgeZombies(type);
        if (path != null) return path;
        return getPamPathForModernAndOtherZombies(type);
    }

    private String getPamPathForBasicAndSpecialZombies(ZombieType type) {
        switch (type) {
            case DEFAULT:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_BASIC_BRICK/ZOMBIE_DARK_BASIC_BRICK.PAM";
            case CONE_HEAD: return null;
            case BUCKET_HEAD: return null;
            case BRICK_HEAD: return null;
            case KNIGHT: return null;
            case GARGANTUAR:
                return "768/FULL/ZOMBIE/DARK_GARGANTUAR/DARK_GARGANTUAR.PAM";
            case IMP:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_MONK/ZOMBIE_DARK_IMP_MONK.PAM";
            case RA:
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM";
            case EXPLORER:
                return "768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM";
            case TOMB_RAISER:
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM";
            default:
                return null;
        }
    }

    private String getPamPathForBeachAndIceAgeZombies(ZombieType type) {
        switch (type) {
            case DODO:
                return "768/FULL/ZOMBIE/ZOMBIE_STPATRICKS_DODORIDER/"
                    + "ZOMBIE_STPATRICKS_DODORIDER.PAM";
            case HUNTER:
                return "768/FULL/ZOMBIE/ZOMBIE_ICEAGE_HUNTER/ZOMBIE_ICEAGE_HUNTER.PAM";
            case TROGLOBITE:
                return "768/FULL/ZOMBIE/ZOMBIE_DINO_TROGLOBITE/ZOMBIE_DINO_TROGLOBITE.PAM";
            case FISHERMAN:
                return "768/FULL/ZOMBIE/ZOMBIE_BEACH_FISHERMAN/ZOMBIE_BEACH_FISHERMAN.PAM";
            case OCTOPUS:
                return "768/FULL/ZOMBIE/ZOMBIE_BEACH_OCTOPUS/ZOMBIE_BEACH_OCTOPUS.PAM";
            case SNORKEL:
                return "768/FULL/ZOMBIE/ZOMBIE_BEACH_SNORKELER/ZOMBIE_BEACH_SNORKELER.PAM";
            case JUGGLER:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_JESTER/ZOMBIE_DARK_JESTER.PAM";
            case WIZARD:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_WIZARD/ZOMBIE_DARK_WIZARD.PAM";
            case KING:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_KING/ZOMBIE_DARK_KING.PAM";
            case IMP_DRAGON:
                return "768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_DRAGON/ZOMBIE_DARK_IMP_DRAGON.PAM";
            default:
                return null;
        }
    }

    private String getPamPathForModernAndOtherZombies(ZombieType type) {
        switch (type) {
            case ALLSTAR:
                return "768/FULL/ZOMBIE/ZOMBIE_MODERN_ALLSTAR/ZOMBIE_MODERN_ALLSTAR.PAM";
            case ARCADE:
                return "768/FULL/ZOMBIE/ZOMBIE_80S_ARCADE/ZOMBIE_80S_ARCADE.PAM";
            case PARASOL:
                return "768/FULL/ZOMBIE/ZOMBIE_LOSTCITY_JANE/ZOMBIE_LOSTCITY_JANE.PAM";
            case TURQUOISE:
                return "768/FULL/ZOMBIE/ZOMBIE_LOSTCITY_CRYSTALSKULL/ZOMBIE_LOSTCITY_CRYSTALSKULL.PAM";
            case PROSPECTOR:
                return "768/FULL/ZOMBIE/ZOMBIE_PROSPECTOR/ZOMBIE_PROSPECTOR.PAM";
            case PIANO:
                return "768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM";
            case NEWS_PAPER:
                return "768/FULL/ZOMBIE/ZOMBIE_MODERN_NEWSPAPER/ZOMBIE_MODERN_NEWSPAPER.PAM";
            case BARREL_ROLLER:
                return "768/FULL/ZOMBIE/ZOMBIE_PIRATE_BARREL_PUSHER/"
                    + "ZOMBIE_PIRATE_BARREL_PUSHER.PAM";
            case PEASHOOTER_ZOMBIE: return null;
            case WALLNUT_ZOMBIE: return null;
            case JALAPENO_ZOMBIE: return null;
            case SQUASH_ZOMBIE: return null;
            default: return null;
        }
    }
}
