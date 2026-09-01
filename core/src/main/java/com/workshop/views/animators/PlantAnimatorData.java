package com.workshop.views.animators;

import com.badlogic.gdx.graphics.Color;
import com.workshop.models.gameModels.enums.PlantType;
import pvz.libpvz.pam.ClipRef;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class PlantAnimatorData {
    static final String CLIP_IDLE = "idle";
    static final String CLIP_SHOOT = "shoot";
    static final String CLIP_ATTACK = "attack";
    static final String CLIP_EXPLODE = "explode";
    static final String CLIP_SPECIAL = "special";
    static final String CLIP_PLANT_FOOD = "plantfood";
    static final String CLIP_INTRO = "intro";
    static final String CLIP_OUT = "outro";
    static final String CLIP_PLANT_IDLE = "plant_idle";
    static final List<String> CLIP_IDLE_NAMES = Arrays.asList(
        CLIP_IDLE, "idle_stage1", "stage1_idle", "attack1", "loop",
        "idle1_1", "idle_stage1_"
    );
    static final List<String> CLIP_SHOOT_NAMES = Arrays.asList(
        CLIP_SHOOT, "special_stage1"
    );
    static final List<String> CLIP_ATTACK_NAMES = Arrays.asList(
        CLIP_ATTACK, "attack_stage1"
    );
    static final List<String> CLIP_EXPLODE_NAMES = Arrays.asList(CLIP_EXPLODE);
    static final List<String> CLIP_SPECIAL_NAMES = Arrays.asList(
        CLIP_SPECIAL, "special_stage1"
    );
    static final List<String> CLIP_PLANT_FOOD_NAMES = Arrays.asList(
        CLIP_PLANT_FOOD, "idle_plantfood", "plantfood_loop"
    );
    static final List<String> CLIP_INTRO_NAMES = Arrays.asList(CLIP_INTRO);
    static final List<String> CLIP_OUT_NAMES = Arrays.asList(CLIP_OUT, "out");
    static final List<String> CLIP_PLANT_IDLE_NAMES = Arrays.asList(
        CLIP_PLANT_IDLE, "plantfood_stage1"
    );
    static final String CLIP_SPLIT_PEA_FRONT = "attack";
    static final String CLIP_SPLIT_PEA_BACK = "attack3";
    static final String CLIP_SPLIT_PEA_BOTH = "attack2";
    static final List<String> CLIP_SPLIT_PEA_FRONT_NAMES = Arrays.asList(CLIP_SPLIT_PEA_FRONT);
    static final List<String> CLIP_SPLIT_PEA_BACK_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BACK);
    static final List<String> CLIP_SPLIT_PEA_BOTH_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BOTH);
    static final String CLIP_KERNEL_PULT_KERNEL = "kernel_pult_attack";
    static final String CLIP_KERNEL_PULT_BUTTER = "kernel_pult_attack2";
    static final List<String> CLIP_KERNEL_PULT_KERNEL_NAMES = Arrays.asList("attack");
    static final List<String> CLIP_KERNEL_PULT_BUTTER_NAMES = Arrays.asList("attack2");
    static final String CLIP_BOWLING_BULB_CYAN = "bowling_bulb_attack_cyan";
    static final String CLIP_BOWLING_BULB_BLUE = "bowling_bulb_attack_blue";
    static final String CLIP_BOWLING_BULB_ORANGE = "bowling_bulb_attack_orange";
    static final List<String> CLIP_BOWLING_BULB_CYAN_NAMES = Arrays.asList("special");
    static final List<String> CLIP_BOWLING_BULB_BLUE_NAMES = Arrays.asList("special2");
    static final List<String> CLIP_BOWLING_BULB_ORANGE_NAMES = Arrays.asList("special3");
    static final String CLIP_SQUASH_FRONT = "squash_front";
    static final String CLIP_SQUASH_BACK = "squash_back";
    static final String CLIP_SQUASH_FOOD_RIGHT = "squash_food_right";
    static final String CLIP_SQUASH_FOOD_LEFT = "squash_food_left";
    static final List<String> CLIP_SQUASH_FRONT_NAMES = Arrays.asList("jump_down_right");
    static final List<String> CLIP_SQUASH_BACK_NAMES = Arrays.asList("jump_down_left");
    static final List<String> CLIP_SQUASH_FOOD_RIGHT_NAMES = Arrays.asList("plantfood_jump_down_right");
    static final List<String> CLIP_SQUASH_FOOD_LEFT_NAMES = Arrays.asList("plantfood_jump_down_left");
    static final String CLIP_WASABI_WHIP_FRONT = "wasabi_whip_front";
    static final String CLIP_WASABI_WHIP_BACK = "wasabi_whip_back";
    static final List<String> CLIP_WASABI_WHIP_FRONT_NAMES = Arrays.asList("attack");
    static final List<String> CLIP_WASABI_WHIP_BACK_NAMES = Arrays.asList("attack2");
    static final String CLIP_WALLNUT_PLANT_FOOD = "wallnut_plantfood_on";
    static final List<String> CLIP_WALLNUT_PLANT_FOOD_NAMES = Arrays.asList("plantfood_on");
    static final String CLIP_WALLNUT_DAMAGE1 = "wallnut_damage1";
    static final String CLIP_WALLNUT_DAMAGE2 = "wallnut_damage2";
    static final String CLIP_WALLNUT_DAMAGE3 = "wallnut_damage3";
    static final List<String> CLIP_WALLNUT_DAMAGE1_NAMES = Arrays.asList(
        "damage", "idle2_damage", "idle2"
    );
    static final List<String> CLIP_WALLNUT_DAMAGE2_NAMES = Arrays.asList(
        "damage2", "idle2_damage2", "idle3"
    );
    static final List<String> CLIP_WALLNUT_DAMAGE3_NAMES = Arrays.asList(
        "damage3", "idle2_damage3"
    );
    static final List<String> PLANT_ARMOR_PARTICLE_NAMES = Arrays.asList(
        "wallnut_plantfood_armor_01", "_tallnut_plantfood_armor", "armor_damage_1",
        "pumpkin_armor_01", "_custom", "custom", "armor"
    );

    static final String ICE_EFFECT_LEVEL_1_2_PAM_PATH =
        "768/FULL/EFFECTS/FROSTBITE_CHILL_PLANT/FROSTBITE_CHILL_PLANT.PAM";
    static final String ICE_EFFECT_LEVEL_1_CLIP_NAME = "chill_stage1";
    static final String ICE_EFFECT_LEVEL_2_CLIP_NAME = "chill_stage2";
    static final String ICE_EFFECT_LEVEL_3_PAM_PATH =
        "768/FULL/EFFECTS/FROSTBITE_ICE_BLOCK_PLANT/FROSTBITE_ICE_BLOCK_PLANT.PAM";
    static final String ICE_EFFECT_LEVEL_3_CLIP_NAME = "freeze_idle";
    static final float ICE_LEVEL_1_2_Y_OFFSET_PIXELS = 15f;
    static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);
    static final Color CAT_CURSE_TINT = new Color(0.75f, 0.55f, 1f, 1f);
    static final String OCTOPUS_EFFECT_PAM_PATH =
        "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM";
    static final String OCTOPUS_EFFECT_CLIP_NAME = "animation3";
    static final String KIWIBEAST_SOUND_RING_PAM_PATH =
        "768/INITIAL/EFFECTS/KIWIBEAST_PF_PULSE/KIWIBEAST_PF_PULSE.PAM";
    static final String KIWIBEAST_SOUND_RING_CLIP_NAME = "animation";
    static final String[] PAM_ROOT_PREFIXES = {"768/FULL/PLANT/", "768/INITIAL/PLANT/"};

    static final Set<PlantType> ARMOR_FROM_PLANT_FOOD_TYPES = EnumSet.of(
        PlantType.WALL_NUT, PlantType.TALL_NUT, PlantType.ENDURIAN,
        PlantType.EXPLODE_O_NUT, PlantType.PUMPKIN, PlantType.SUN_BEAN
    );

    static final Map<String, List<String>> SIMPLE_CLIP_CANDIDATE_NAMES = buildSimpleClipCandidateNames();
    static final Map<PlantType, Integer> WALL_NUT_IDLE_STAGE_COUNTS = buildWallNutIdleStageCounts();

    private PlantAnimatorData() {
    }

    private static Map<String, List<String>> buildSimpleClipCandidateNames() {
        Map<String, List<String>> names = new LinkedHashMap<>();
        names.put(CLIP_PLANT_FOOD, CLIP_PLANT_FOOD_NAMES);
        names.put(CLIP_SHOOT, CLIP_SHOOT_NAMES);
        names.put(CLIP_ATTACK, CLIP_ATTACK_NAMES);
        names.put(CLIP_EXPLODE, CLIP_EXPLODE_NAMES);
        names.put(CLIP_WALLNUT_PLANT_FOOD, CLIP_WALLNUT_PLANT_FOOD_NAMES);
        names.put(CLIP_SPECIAL, CLIP_SPECIAL_NAMES);
        names.put(CLIP_INTRO, CLIP_INTRO_NAMES);
        names.put(CLIP_OUT, CLIP_OUT_NAMES);
        names.put(CLIP_PLANT_IDLE, CLIP_PLANT_IDLE_NAMES);
        names.put(CLIP_WALLNUT_DAMAGE1, CLIP_WALLNUT_DAMAGE1_NAMES);
        names.put(CLIP_WALLNUT_DAMAGE2, CLIP_WALLNUT_DAMAGE2_NAMES);
        names.put(CLIP_WALLNUT_DAMAGE3, CLIP_WALLNUT_DAMAGE3_NAMES);
        names.put(CLIP_SPLIT_PEA_FRONT, CLIP_SPLIT_PEA_FRONT_NAMES);
        names.put(CLIP_SPLIT_PEA_BACK, CLIP_SPLIT_PEA_BACK_NAMES);
        names.put(CLIP_SPLIT_PEA_BOTH, CLIP_SPLIT_PEA_BOTH_NAMES);
        names.put(CLIP_KERNEL_PULT_KERNEL, CLIP_KERNEL_PULT_KERNEL_NAMES);
        names.put(CLIP_KERNEL_PULT_BUTTER, CLIP_KERNEL_PULT_BUTTER_NAMES);
        names.put(CLIP_BOWLING_BULB_CYAN, CLIP_BOWLING_BULB_CYAN_NAMES);
        names.put(CLIP_BOWLING_BULB_BLUE, CLIP_BOWLING_BULB_BLUE_NAMES);
        names.put(CLIP_BOWLING_BULB_ORANGE, CLIP_BOWLING_BULB_ORANGE_NAMES);
        names.put(CLIP_SQUASH_FRONT, CLIP_SQUASH_FRONT_NAMES);
        names.put(CLIP_SQUASH_BACK, CLIP_SQUASH_BACK_NAMES);
        names.put(CLIP_SQUASH_FOOD_RIGHT, CLIP_SQUASH_FOOD_RIGHT_NAMES);
        names.put(CLIP_SQUASH_FOOD_LEFT, CLIP_SQUASH_FOOD_LEFT_NAMES);
        names.put(CLIP_WASABI_WHIP_FRONT, CLIP_WASABI_WHIP_FRONT_NAMES);
        names.put(CLIP_WASABI_WHIP_BACK, CLIP_WASABI_WHIP_BACK_NAMES);
        return names;
    }

    private static Map<PlantType, Integer> buildWallNutIdleStageCounts() {
        Map<PlantType, Integer> counts = new EnumMap<>(PlantType.class);
        counts.put(PlantType.SUN_BEAN, 1);
        counts.put(PlantType.WALL_NUT, 4);
        counts.put(PlantType.ENDURIAN, 4);
        counts.put(PlantType.SWEET_POTATO, 4);
        counts.put(PlantType.EXPLODE_O_NUT, 4);
        return counts;
    }

    static final class MatchedClip {
        final String matchedName;
        final ClipRef clip;
        MatchedClip(String matchedName, ClipRef clip) {
            this.matchedName = matchedName;
            this.clip = clip;
        }
    }

    static final class ArmorOverlay {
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

    static String getPamPathForPlant(PlantType type) {
        String path = getPamPathForDayAndNightPlants(type);
        if (path != null) return path;
        path = getPamPathForPoolAndFogPlants(type);
        if (path != null) return path;
        path = getPamPathForRoofAndMints(type);
        if (path != null) return path;
        return getPamPathForOtherPlants(type);
    }

    private static String getPamPathForDayAndNightPlants(PlantType type) {
        switch (type) {
            case SUNFLOWER: return "768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM";
            case TWIN_SUNFLOWER: return "768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM";
            case SUN_SHROOM: return "768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM";
            case PRIMAL_SUNFLOWER: return "768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM";
            case GOLD_BLOOM: return "768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM";
            case PEASHOOTER: return "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM";
            case REPEATER: return "768/INITIAL/PLANT/REPEATER/REPEATER.PAM";
            case THREEPEATER: return "768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM";
            case SNOW_PEA: return "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM";
            case ROTOBAGA: return "768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM";
            case PEA_POD: return "768/FULL/PLANT/PEAPOD/PEAPOD.PAM";
            case SPLIT_PEA: return "768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM";
            case SEA_SHROOM: return "768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM";
            case PUFF_SHROOM: return "768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM";
            case FUME_SHROOM: return "768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM";
            default: return null;
        }
    }

    private static String getPamPathForPoolAndFogPlants(PlantType type) {
        switch (type) {
            case POTATO_MINE: return "768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM";
            case PRIMAL_POTATO_MINE: return "768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM";
            case CHERRY_BOMB: return "768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM";
            case SQUASH: return "768/INITIAL/PLANT/SQUASH/SQUASH.PAM";
            case GRAPESHOT: return "768/INITIAL/PLANT/GRAPESHOT/GRAPESHOT.PAM";
            case JALAPENO: return "768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM";
            case DOOM_SHROOM: return "768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM";
            case TANGLE_KELP: return "768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM";
            case ICEBERG_LETTUCE: return "768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM";
            case BONK_CHOY: return "768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM";
            case PHAT_BEET: return "768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM";
            case CHOMPER: return "768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM";
            case WASABI_WHIP: return "768/INITIAL/PLANT/WASABIWHIP/WASABIWHIP.PAM";
            case KIWIBEAST: return "768/INITIAL/PLANT/KIWIBEAST/KIWIBEAST.PAM";
            default: return null;
        }
    }

    private static String getPamPathForRoofAndMints(PlantType type) {
        switch (type) {
            case CABBAGE_PULT: return "768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM";
            case KERNEL_PULT: return "768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM";
            case MELON_PULT: return "768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM";
            case WINTER_MELON: return "768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM";
            case PEPPER_PULT: return "768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM";
            case ENLIGHTEN_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM";
            case APPEASE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM";
            case ARMA_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM";
            case BOMBARD_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM";
            case ENFORCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM";
            case REINFORCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM";
            case ENCHANT_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM";
            case PIERCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/CONTAINMINT/CONTAINMINT.PAM";
            case CAT_TAIL_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM";
            default: return null;
        }
    }

    private static String getPamPathForOtherPlants(PlantType type) {
        switch (type) {
            case CITRON: return "768/FULL/PLANT/CITRON/CITRON.PAM";
            case CAULIPOWER: return "768/INITIAL/PLANT/CAULIPOWER/CAULIPOWER.PAM";
            case ELECTRIC_BLUEBERRY: return "768/INITIAL/PLANT/ELECTRICBLUEBERRY/ELECTRICBLUEBERRY.PAM";
            case BOWLING_BULB: return "768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM";
            case CACTUS: return "768/INITIAL/PLANT/CACTUS/CACTUS.PAM";
            case FIRE_PEASHOOTER: return "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM";
            case STARFRUIT: return "768/INITIAL/PLANT/STARFRUIT/STARFRUIT.PAM";
            case GOO_PEASHOOTER: return "768/INITIAL/PLANT/GOOPEASHOOTER/GOOPEASHOOTER.PAM";
            case MEGA_GATLING_PEA: return "768/INITIAL/PLANT/MEGAGATLING/MEGAGATLING.PAM";
            case WALL_NUT: return "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM";
            case TALL_NUT: return "768/FULL/PLANT/TALLNUT/TALLNUT.PAM";
            case ENDURIAN: return "768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM";
            case GARLIC: return "768/FULL/PLANT/GARLIC/GARLIC.PAM";
            case SWEET_POTATO: return "768/INITIAL/PLANT/SWEETPOTATO/SWEETPOTATO.PAM";
            case EXPLODE_O_NUT: return "768/INITIAL/PLANT/EXPLODEONUT/EXPLODEONUT.PAM";
            case PUMPKIN: return "768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM";
            case SUN_BEAN: return "768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM";
            case TORCHWOOD: return "768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM";
            case MAGNET_SHROOM: return "768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM";
            case HYPNO_SHROOM: return "768/INITIAL/PLANT/HYPNOSHROOM/HYPNOSHROOM.PAM";
            case CAT_TAIL: return "768/FULL/PLANT/SWEETHEARTSNARE/SWEETHEARTSNARE.PAM";
            case IMITATER: return "768/INITIAL/PLANT/IMITATER/IMITATER.PAM";
            case ICE_SHROOM: return "768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM";
            case LILY_PAD: return "768/FULL/PLANT/LILYPAD/LILYPAD.PAM";
            case HOT_POTATO: return "768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM";
            case GRAVE_BUSTER: return "768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM";
            default: return null;
        }
    }
}
