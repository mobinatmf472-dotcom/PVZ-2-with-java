package com.workshop.views.animators;

import com.badlogic.gdx.graphics.Color;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ZombieAnimatorData {
    static final String CLIP_WALK = "walk";
    static final String CLIP_EAT = "eat";
    static final String CLIP_IDLE = "idle";
    static final String CLIP_DEATH = "death";
    static final String CLIP_SPECIAL_ABILITY = "special_ability";
    static final String CLIP_WALK_NEWSPAPER = "walk_newspaper";
    static final String CLIP_EAT_NEWSPAPER = "eat_newspaper";
    static final String CLIP_IDLE_NEWSPAPER = "idle_newspaper";

    static final List<String> CLIP_WALK_NAMES = Arrays.asList(
        "walk_newspaper", CLIP_WALK, "walking", "run", "push", "animation", "idle"
    );
    static final List<String> CLIP_EAT_NAMES = Arrays.asList(
        "eat_newspaper", CLIP_EAT, "attack", "bite", "chew"
    );
    static final List<String> CLIP_IDLE_NAMES = Arrays.asList(
        "idle_newspaper", CLIP_IDLE, "loop", "animation", "play"
    );
    static final List<String> CLIP_DEATH_NAMES = Arrays.asList(
        CLIP_DEATH, "die", "normal_death", "death_normal", "dying", "death_newspaper"
    );

    static final float ARM_LOSS_HEALTH_PERCENT = 0f;
    static final float DAMAGED_ARMOR_PERCENT = 2f / 3f;
    static final float CRITICAL_ARMOR_PERCENT = 1f / 3f;
    static final String ARM_PART = "zombie_arm_outer_lower";
    static final String HEAD_PART = "zombie_skull";
    static final String BUTTER_PART = "butter";

    static final Map<ArmorType, String[]> ARMOR_PARTS = buildArmorParts();
    static final Map<ZombieType, String> SPECIAL_ABILITY_CLIP_NAMES = buildSpecialAbilityClipNames();

    static final Set<ZombieType> SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES = EnumSet.of(
        ZombieType.GARGANTUAR, ZombieType.ALLSTAR, ZombieType.RA, ZombieType.TURQUOISE,
        ZombieType.SNORKEL, ZombieType.HUNTER, ZombieType.OCTOPUS, ZombieType.PIANO, ZombieType.JUGGLER
    );

    static final Set<ZombieType> USES_DEFAULT_BASE_TYPE = EnumSet.of(
        ZombieType.CONE_HEAD, ZombieType.BUCKET_HEAD, ZombieType.BRICK_HEAD, ZombieType.KNIGHT
    );

    static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);
    static final Color CHILLED_TINT = new Color(0.62f, 0.98f, 1f, 1f);
    static final Color NEAR_FINISH_TINT = new Color(1f, 0.65f, 0.65f, 1f);
    static final Color HYPNOTIZED_TINT = new Color(0.85f, 0.7f, 1f, 1f);
    static final Color SUBMERGED_TINT = new Color(0.18f, 0.42f, 0.78f, 1f);
    static final Color GLOWING_TINT = new Color(0.45f, 1f, 0.45f, 1f);
    static final Color SUN_ZOMBIE_TINT = new Color(1f, 0.85f, 0.1f, 1f);

    static final String ICE_EFFECT_PAM_PATH =
        "768/INITIAL/EFFECTS/ICEBLOOM_ICE_BLOCK_ZOMBIE/ICEBLOOM_ICE_BLOCK_ZOMBIE.PAM";
    static final String ICE_EFFECT_CLIP_NAME = "idle";

    static final String TORNADO_EFFECT_PAM_PATH = "768/INITIAL/EFFECTS/SANDSTORM_TOP/SANDSTORM_TOP.PAM";
    static final String TORNADO_EFFECT_CLIP_NAME = "loop";

    static final String ARCADE_MACHINE_PAM_PATH = "768/FULL/EFFECTS/80S_ARCADE_CABINET/80S_ARCADE_CABINET.PAM";
    static final String ARCADE_MACHINE_CLIP_NAME = "idle";
    static final float ARCADE_MACHINE_FRONT_OFFSET_TILES = 1.0f;
    static final float ARCADE_MACHINE_EXTRA_PIXELS = 20f;

    static final String PIANO_INSTRUMENT_PAM_PATH = "768/FULL/ZOMBIE/PIANO/PIANO.PAM";
    static final String PIANO_INSTRUMENT_IDLE_CLIP = "idle";
    static final String PIANO_INSTRUMENT_PLAY_CLIP = "play";

    static final String ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH =
        "768/INITIAL/EFFECTS/ELECTRICBLUEBERRY_CLOUD_PROJECTILE/"
            + "ELECTRICBLUEBERRY_CLOUD_PROJECTILE.PAM";
    static final String ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME = "start";

    static final String CAULIPOWER_TARGET_FX_PAM_PATH =
        "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM";
    static final String CAULIPOWER_TARGET_FX_CLIP_NAME = "animation3";

    static final String MAGNET_TARGET_FX_PAM_PATH =
        "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM";
    static final String MAGNET_TARGET_FX_CLIP_NAME = "animation";

    private ZombieAnimatorData() {
    }

    private static Map<ArmorType, String[]> buildArmorParts() {
        Map<ArmorType, String[]> parts = new EnumMap<>(ArmorType.class);
        parts.put(ArmorType.CONE, new String[]{
            "zombie_armor_cone_norm", "zombie_armor_cone_damage_01", "zombie_armor_cone_damage_02"
        });
        parts.put(ArmorType.BUCKET, new String[]{
            "zombie_armor_bucket_norm", "zombie_armor_bucket_damage_01", "zombie_armor_bucket_damage_02"
        });
        parts.put(ArmorType.BLOCK, new String[]{
            "zombie_armor_brick_norm", "zombie_armor_brick_damage_01", "zombie_armor_brick_damage_02"
        });
        parts.put(ArmorType.HELMET, new String[]{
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
        parts.put(ArmorType.CHAIN_MAIL, new String[]{
            "zombie_shoulder_armor", "_zombie_shoulder_armor", "zombie_armor_shoulder",
            "_zombie_armor_shoulder", "_zombie_armor_shoulder_states", "zombie_dark_shoulder_armor",
            "_zombie_dark_armor_shoulder", "zombie_armor_chainmail", "zombie_shoulder_armor_norm"
        });
        parts.put(ArmorType.NEWSPAPER, new String[]{
            "_zombie_newspaper", "_zombie_newspaper_dmg1", "_zombie_newspaper_dmg2"
        });
        parts.put(ArmorType.BARREL, new String[]{
            "zombie_armor_barrel_norm", "zombie_armor_barrel_dmg1", "zombie_armor_barrel_dmg2"
        });
        parts.put(ArmorType.ARCADE_MACHINE, new String[]{
            "zombie_armor_arcade_norm", "zombie_armor_arcade_dmg1", "zombie_armor_arcade_dmg2"
        });
        parts.put(ArmorType.ICE_BLOCK, new String[]{
            "zombie_armor_iceblock_norm", "zombie_armor_iceblock_dmg1", "zombie_armor_iceblock_dmg2"
        });
        return parts;
    }

    private static Map<ZombieType, String> buildSpecialAbilityClipNames() {
        Map<ZombieType, String> names = new EnumMap<>(ZombieType.class);
        names.put(ZombieType.GARGANTUAR, "fire");
        names.put(ZombieType.ALLSTAR, "kick");
        names.put(ZombieType.RA, "power");
        names.put(ZombieType.TURQUOISE, "power");
        names.put(ZombieType.SNORKEL, null);
        names.put(ZombieType.HUNTER, "throw");
        names.put(ZombieType.OCTOPUS, "toss");
        names.put(ZombieType.TOMB_RAISER, "power");
        names.put(ZombieType.JALAPENO_ZOMBIE, "fire_breath_start");
        names.put(ZombieType.FISHERMAN, null);
        names.put(ZombieType.JUGGLER, "spin");
        names.put(ZombieType.WIZARD, null);
        names.put(ZombieType.KING, null);
        names.put(ZombieType.PIANO, "play");
        names.put(ZombieType.BARREL_ROLLER, null);
        names.put(ZombieType.PEASHOOTER_ZOMBIE, null);
        names.put(ZombieType.SQUASH_ZOMBIE, null);
        return names;
    }

    static String getPamPathForZombie(ZombieType type) {
        String path = getPamPathForBasicAndSpecialZombies(type);
        if (path != null) return path;
        path = getPamPathForBeachAndIceAgeZombies(type);
        if (path != null) return path;
        return getPamPathForModernAndOtherZombies(type);
    }

    private static String getPamPathForBasicAndSpecialZombies(ZombieType type) {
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

    private static String getPamPathForBeachAndIceAgeZombies(ZombieType type) {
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

    private static String getPamPathForModernAndOtherZombies(ZombieType type) {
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
