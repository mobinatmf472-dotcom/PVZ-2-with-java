package com.workshop.views.pam;

import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.EnumMap;
import java.util.Map;

public class CreatureAssets {

    public static class PamRef {
        public final String path;
        public final String clip;

        public final String[] alternatePaths;

        public PamRef(String path, String clip) {
            this(path, clip, new String[0]);
        }

        public PamRef(String path, String clip, String... alternatePaths) {
            this.path = path;
            this.clip = clip;
            this.alternatePaths = alternatePaths == null ? new String[0] : alternatePaths;
        }

        public String[] allPaths() {
            String[] all = new String[1 + alternatePaths.length];
            all[0] = path;
            System.arraycopy(alternatePaths, 0, all, 1, alternatePaths.length);
            return all;
        }
    }

    private static final Map<PlantType, PamRef> PLANTS = new EnumMap<>(PlantType.class);
    private static final Map<ZombieType, PamRef> ZOMBIES = new EnumMap<>(ZombieType.class);

    static {
        initPlants();
        initZombies();
    }

    public static PamRef forPlant(PlantType type) {
        return PLANTS.get(type);
    }

    public static PamRef forZombie(ZombieType type) {
        return ZOMBIES.get(type);
    }

    private static void initPlants() {
        initPlantsPart1();
        initPlantsPart2();
        initPlantsPart3();
        initPlantsPart4();
        initPlantsPart5();
    }

    private static void initPlantsPart1() {
        PLANTS.put(PlantType.APPEASE_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM", "intro"));
        PLANTS.put(PlantType.ARMA_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM", "intro"));
        PLANTS.put(PlantType.BOMBARD_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM", "intro"));
        PLANTS.put(PlantType.BONK_CHOY, new PamRef(
            "768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM", "idle"));
        PLANTS.put(PlantType.BOWLING_BULB, new PamRef(
            "768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM", "idle"));
        PLANTS.put(PlantType.CABBAGE_PULT, new PamRef(
            "768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM", "idle"));
        PLANTS.put(PlantType.CACTUS, new PamRef(
            "768/INITIAL/PLANT/CACTUS/CACTUS.PAM", "idle"));
        PLANTS.put(PlantType.CAULIPOWER, new PamRef(
            "768/INITIAL/PLANT/CAULIPOWER/CAULIPOWER.PAM", "idle1_1"));
        PLANTS.put(PlantType.CHERRY_BOMB, new PamRef(
            "768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM", "idle"));
        PLANTS.put(PlantType.CHOMPER, new PamRef(
            "768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM", "idle"));
        PLANTS.put(PlantType.CITRON, new PamRef(
            "768/FULL/PLANT/CITRON/CITRON.PAM", "idle"));
        PLANTS.put(PlantType.DOOM_SHROOM, new PamRef(
            "768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM", "stage1_spawn"));
        PLANTS.put(PlantType.ELECTRIC_BLUEBERRY, new PamRef(
            "768/INITIAL/PLANT/ELECTRICBLUEBERRY/ELECTRICBLUEBERRY.PAM", "idle1_1"));
        PLANTS.put(PlantType.ENCHANT_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM", "intro"));
        PLANTS.put(PlantType.ENDURIAN, new PamRef(
            "768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM", "idle"));
        PLANTS.put(PlantType.ENFORCE_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM", "intro"));
        PLANTS.put(PlantType.ENLIGHTEN_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM", "intro"));
        PLANTS.put(PlantType.EXPLODE_O_NUT, new PamRef(
            "768/INITIAL/PLANT/EXPLODEONUT/EXPLODEONUT.PAM", "idle"));
    }

    private static void initPlantsPart2() {
        PLANTS.put(PlantType.FIRE_PEASHOOTER, new PamRef(
            "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.FUME_SHROOM, new PamRef(
            "768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM", "idle"));
        PLANTS.put(PlantType.GARLIC, new PamRef(
            "768/FULL/PLANT/GARLIC/GARLIC.PAM", "idle"));
        PLANTS.put(PlantType.GOLD_BLOOM, new PamRef(
            "768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM", "idle"));
        PLANTS.put(PlantType.GOO_PEASHOOTER, new PamRef(
            "768/INITIAL/PLANT/GOOPEASHOOTER/GOOPEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.GRAPESHOT, new PamRef(
            "768/INITIAL/PLANT/GRAPESHOT/GRAPESHOT.PAM", "idle"));
        PLANTS.put(PlantType.GRAVE_BUSTER, new PamRef(
            "768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM", "attack"));
        PLANTS.put(PlantType.HOT_POTATO, new PamRef(
            "768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM", "idle"));
        PLANTS.put(PlantType.HYPNO_SHROOM, new PamRef(
            "768/INITIAL/PLANT/HYPNOSHROOM/HYPNOSHROOM.PAM", "idle"));
        PLANTS.put(PlantType.ICE_SHROOM, new PamRef(
            "768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM", "idle"));
        PLANTS.put(PlantType.IMITATER, new PamRef(
            "768/INITIAL/PLANT/IMITATER/IMITATER.PAM", "idle"));
        PLANTS.put(PlantType.JALAPENO, new PamRef(
            "768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM", "idle"));
        PLANTS.put(PlantType.KIWIBEAST, new PamRef(
            "768/INITIAL/PLANT/KIWIBEAST/KIWIBEAST.PAM", "idle_stage1_"));
        PLANTS.put(PlantType.LILY_PAD, new PamRef(
            "768/FULL/PLANT/LILYPAD/LILYPAD.PAM", "idle"));
        PLANTS.put(PlantType.MAGNET_SHROOM, new PamRef(
            "768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM", "idle"));
        PLANTS.put(PlantType.MELON_PULT, new PamRef(
            "768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM", "idle"));
        PLANTS.put(PlantType.PEASHOOTER, new PamRef(
            "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.PEA_POD, new PamRef(
            "768/FULL/PLANT/PEAPOD/PEAPOD.PAM", "idle"));
    }

    private static void initPlantsPart3() {
        PLANTS.put(PlantType.PEPPER_PULT, new PamRef(
            "768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM", "idle"));
        PLANTS.put(PlantType.PHAT_BEET, new PamRef(
            "768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM", "idle"));
        PLANTS.put(PlantType.POTATO_MINE, new PamRef(
            "768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM", "idle"));
        PLANTS.put(PlantType.PRIMAL_POTATO_MINE, new PamRef(
            "768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM", "idle"));
        PLANTS.put(PlantType.PRIMAL_SUNFLOWER, new PamRef(
            "768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM", "idle"));
        PLANTS.put(PlantType.PUFF_SHROOM, new PamRef(
            "768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM", "idle_stage1"));
        PLANTS.put(PlantType.PUMPKIN, new PamRef(
            "768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM", "idle"));
        PLANTS.put(PlantType.REINFORCE_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM", "intro"));
        PLANTS.put(PlantType.REPEATER, new PamRef(
            "768/INITIAL/PLANT/REPEATER/REPEATER.PAM", "idle"));
        PLANTS.put(PlantType.SEA_SHROOM, new PamRef(
            "768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM", "idle"));
        PLANTS.put(PlantType.SNOW_PEA, new PamRef(
            "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM", "idle"));
        PLANTS.put(PlantType.SPLIT_PEA, new PamRef(
            "768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM", "idle"));
    }

    private static void initPlantsPart4() {
        PLANTS.put(PlantType.SQUASH, new PamRef(
            "768/INITIAL/PLANT/SQUASH/SQUASH.PAM", "idle"));
        PLANTS.put(PlantType.STARFRUIT, new PamRef(
            "768/INITIAL/PLANT/STARFRUIT/STARFRUIT.PAM", "idle"));
        PLANTS.put(PlantType.SUNFLOWER, new PamRef(
            "768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM", "idle"));
        PLANTS.put(PlantType.SUN_BEAN, new PamRef(
            "768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM", "idle"));
        PLANTS.put(PlantType.SUN_SHROOM, new PamRef(
            "768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM", "idle_stage1"));
        PLANTS.put(PlantType.SWEET_POTATO, new PamRef(
            "768/INITIAL/PLANT/SWEETPOTATO/SWEETPOTATO.PAM", "idle"));
        PLANTS.put(PlantType.TALL_NUT, new PamRef(
            "768/FULL/PLANT/TALLNUT/TALLNUT.PAM", "idle"));
        PLANTS.put(PlantType.TANGLE_KELP, new PamRef(
            "768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM", "idle"));
        PLANTS.put(PlantType.THREEPEATER, new PamRef(
            "768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM", "idle"));
        PLANTS.put(PlantType.TORCHWOOD, new PamRef(
            "768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM", "idle"));
        PLANTS.put(PlantType.WALL_NUT, new PamRef(
            "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM", "idle"));
        PLANTS.put(PlantType.WASABI_WHIP, new PamRef(
            "768/INITIAL/PLANT/WASABIWHIP/WASABIWHIP.PAM", "idle"));
        PLANTS.put(PlantType.WINTER_MELON, new PamRef(
            "768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM", "idle"));
    }

    private static void initPlantsPart5() {
        PLANTS.put(PlantType.TWIN_SUNFLOWER, new PamRef(
            "768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM", "idle"));
        PLANTS.put(PlantType.ROTOBAGA, new PamRef(
            "768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM", "idle"));
        PLANTS.put(PlantType.MEGA_GATLING_PEA, new PamRef(
            "768/INITIAL/PLANT/MEGAGATLING/MEGAGATLING.PAM", "idle"));
        PLANTS.put(PlantType.KERNEL_PULT, new PamRef(
            "768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM", "idle"));
        PLANTS.put(PlantType.ICEBERG_LETTUCE, new PamRef(
            "768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM", "idle"));
        PLANTS.put(PlantType.CAT_TAIL, new PamRef(
            "768/FULL/PLANT/SWEETHEARTSNARE/SWEETHEARTSNARE.PAM", "idle"));
        PLANTS.put(PlantType.PIERCE_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/CONTAINMINT/CONTAINMINT.PAM", "intro"));
        PLANTS.put(PlantType.CAT_TAIL_MINT, new PamRef(
            "768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM", "intro"));
    }

    private static String zombiePam(String folder) {
        return "768/FULL/ZOMBIE/" + folder + "/" + folder + ".PAM";
    }

    public static String[] zombiePaths(ZombieType type) {
        PamRef ref = ZOMBIES.get(type);
        return ref == null ? new String[0] : ref.allPaths();
    }

    private static void initZombies() {
        String[] basicBodies = {
            zombiePam("ZOMBIE_DARK_BASIC"),
            zombiePam("ZOMBIE_LOSTCITY_BASIC"),
            zombiePam("ZOMBIE_PIRATE_BASIC"),
            zombiePam("ZOMBIE_ICEAGE_BASIC"),
        };
        initZombiesPart1(basicBodies);
        initZombiesPart2(basicBodies);
        initZombiesPart3(basicBodies);
    }

    private static void initZombiesPart1(String[] basicBodies) {
        ZOMBIES.put(ZombieType.DEFAULT, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle", basicBodies));
        ZOMBIES.put(ZombieType.CONE_HEAD, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle",
            zombiePam("LNY_CONEHEAD_ZOMBIE"), zombiePam("ZOMBIE_CARNIE_CONEHEAD"), basicBodies[0]));
        ZOMBIES.put(ZombieType.BUCKET_HEAD, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle",
            zombiePam("LNY_BUCKETHEAD_ZOMBIE"), zombiePam("ZOMBIE_CARNIE_BUCKETHEAD"), basicBodies[0]));
        ZOMBIES.put(ZombieType.BRICK_HEAD, new PamRef(
            zombiePam("ZOMBIE_DARK_BASIC_BRICK"), "idle",
            zombiePam("ZOMBIE_ICEAGE_BASIC_BRICK"), zombiePam("ZOMBIE_DINO_BASIC_BRICK"), basicBodies[0]));
        ZOMBIES.put(ZombieType.KNIGHT, new PamRef(
            zombiePam("ZOMBIE_ROMAN_SHIELD"), "idle",
            zombiePam("ZOMBIE_CARNIE_GRINDERHEAD"), basicBodies[0]));
        ZOMBIES.put(ZombieType.GARGANTUAR, new PamRef(
            zombiePam("VASE_GARGANTUAR"), "idle",
            zombiePam("DARK_GARGANTUAR"), zombiePam("GARGANTUAR")));
        ZOMBIES.put(ZombieType.IMP, new PamRef(
            zombiePam("GARGANTUAR_IMP"), "idle",
            zombiePam("ZOMBIE_DARK_IMP_MONK"), zombiePam("ZOMBIE_ICEAGE_IMP")));
        ZOMBIES.put(ZombieType.IMP_DRAGON, new PamRef(
            zombiePam("ZOMBIE_DARK_IMP_DRAGON"), "idle",
            zombiePam("ZOMBIE_DARK_IMP_MONK")));
        ZOMBIES.put(ZombieType.RA, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM", "idle",
            zombiePam("ZOMBIE_DARK_WIZARD")));
        ZOMBIES.put(ZombieType.EXPLORER, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM", "idle",
            zombiePam("ZOMBIE_LOSTCITY_RELICHUNTER"), zombiePam("ZOMBIE_LOSTCITY_EXCAVATOR")));
        ZOMBIES.put(ZombieType.TOMB_RAISER, new PamRef(
            "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM", "idle",
            zombiePam("ZOMBIE_DARK_WIZARD_VETERAN"), zombiePam("ZOMBIE_DARK_WIZARD")));
    }

    private static void initZombiesPart2(String[] basicBodies) {
        ZOMBIES.put(ZombieType.DODO, new PamRef(
            zombiePam("ZOMBIE_ICEAGE_DODORIDER"), "idle",
            zombiePam("ZOMBIE_STPATRICKS_DODORIDER")));
        ZOMBIES.put(ZombieType.HUNTER, new PamRef(
            zombiePam("ZOMBIE_ICEAGE_HUNTER"), "idle",
            zombiePam("ZOMBIE_LOSTCITY_RELICHUNTER")));
        ZOMBIES.put(ZombieType.TROGLOBITE, new PamRef(
            zombiePam("ZOMBIE_DINO_TROGLOBITE"), "idle",
            zombiePam("ZOMBIE_ICEAGE_TROGLOBITE")));
        ZOMBIES.put(ZombieType.FISHERMAN, new PamRef(
            zombiePam("ZOMBIE_BEACH_FISHERMAN"), "idle"));
        ZOMBIES.put(ZombieType.OCTOPUS, new PamRef(
            zombiePam("ZOMBIE_BEACH_OCTOPUS"), "idle"));
        ZOMBIES.put(ZombieType.SNORKEL, new PamRef(
            zombiePam("ZOMBIE_BEACH_SNORKELER"), "idle",
            zombiePam("ZOMBIE_BEACH_SURFER"), zombiePam("ZOMBIE_DUCKYTUBE_BASIC")));
        ZOMBIES.put(ZombieType.JUGGLER, new PamRef(
            zombiePam("ZOMBIE_DARK_JESTER"), "idle"));
        ZOMBIES.put(ZombieType.WIZARD, new PamRef(
            zombiePam("ZOMBIE_DARK_WIZARD"), "idle",
            zombiePam("ZOMBIE_DARK_WIZARD_VETERAN"), zombiePam("ZOMBIE_EASTER_WIZARD")));
        ZOMBIES.put(ZombieType.KING, new PamRef(
            zombiePam("ZOMBIE_DARK_KING"), "idle",
            zombiePam("ZOMBIE_ROMAN_GENERAL_CAESAR")));
        ZOMBIES.put(ZombieType.ALLSTAR, new PamRef(
            zombiePam("ZOMBIE_MODERN_ALLSTAR"), "idle",
            zombiePam("ZOMBIE_BIGHEAD_ALLSTAR")));
        ZOMBIES.put(ZombieType.ARCADE, new PamRef(
            zombiePam("ZOMBIE_80S_ARCADE"), "idle",
            zombiePam("ZOMBIE_80S_8BIT")));
    }

    private static void initZombiesPart3(String[] basicBodies) {
        ZOMBIES.put(ZombieType.PARASOL, new PamRef(
            zombiePam("ZOMBIE_RAINCOAT"), "idle",
            zombiePam("ZOMBIE_LOSTCITY_JANE"), zombiePam("ZOMBIE_SUMMERNIGHTS")));
        ZOMBIES.put(ZombieType.TURQUOISE, new PamRef(
            zombiePam("ZOMBIE_LOSTCITY_CRYSTALSKULL"), "idle",
            zombiePam("ZOMBIE_LOSTCITY_PACK")));
        ZOMBIES.put(ZombieType.PROSPECTOR, new PamRef(
            zombiePam("ZOMBIE_PROSPECTOR"), "idle",
            zombiePam("ZOMBIE_WEST_BASIC")));
        ZOMBIES.put(ZombieType.PIANO, new PamRef(
            zombiePam("ZOMBIE_PIANO"), "idle",
            zombiePam("PIANO"), zombiePam("ZOMBIE_PIANO_HOLIDAY")));
        ZOMBIES.put(ZombieType.NEWS_PAPER, new PamRef(
            zombiePam("ZOMBIE_MODERN_NEWSPAPER"), "idle",
            zombiePam("ZOMBIE_BIGHEAD_NEWSPAPER"), zombiePam("ZOMBIE_MODERN_VET_SUNDAYEDITION")));
        ZOMBIES.put(ZombieType.BARREL_ROLLER, new PamRef(
            zombiePam("ZOMBIE_PIRATE_BARREL_PUSHER"), "idle",
            zombiePam("ZOMBIE_PIRATE_BARREL_PUSHER_BARREL")));
        ZOMBIES.put(ZombieType.PEASHOOTER_ZOMBIE, new PamRef(
            zombiePam("ZOMBIE_PIRATE_CANNON"), "idle",
            zombiePam("ZOMBIE_CARNIE_CANNON"), basicBodies[0]));
        ZOMBIES.put(ZombieType.WALLNUT_ZOMBIE, new PamRef(
            zombiePam("ZOMBIE_NUTCRACKER"), "idle",
            zombiePam("ZOMBIE_DARK_BASIC_BRICK"), basicBodies[0]));
        ZOMBIES.put(ZombieType.JALAPENO_ZOMBIE, new PamRef(
            zombiePam("ZOMBIE_FIRE_BREATHER"), "idle",
            zombiePam("ZOMBIE_CHEFSTER"), basicBodies[0]));
        ZOMBIES.put(ZombieType.SQUASH_ZOMBIE, new PamRef(
            zombiePam("ZOMBIE_CARNIE_GRINDERHEAD"), "idle",
            zombiePam("ZOMBIE_CATAPULT"), basicBodies[0]));
    }
}
