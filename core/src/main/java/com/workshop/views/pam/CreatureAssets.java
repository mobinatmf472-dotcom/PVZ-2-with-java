package com.workshop.views.pam;

import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.EnumMap;
import java.util.Map;

/**
 * ‫نگاشت PlantType/ZombieType به مسیر فایل PAM و اسم کلیپ idle واقعی‌شون، ساخته‌شده با تطبیق‬
 * ‫خودکار اسم enum ها روی animations.json (ایندکس کامل PAM های بازی). حدود ۶۱ از ۶۹ گیاه و ۲۴ از‬
 * ‫۳۲ زامبی پیدا شدن؛ بقیه (اسم‌های خیلی خاص/DLC یا زامبی‌های عمومی که تو بازی واقعی جهان‌محورن،‬
 * ‫نه یه اسم مستقل) فعلا fallback (کارت متنی ساده، بدون انیمیشن) می‌گیرن.‬
 */
public class CreatureAssets {

    public static class PamRef {
        public final String path;
        public final String clip;

        public PamRef(String path, String clip) {
            this.path = path;
            this.clip = clip;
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
        PLANTS.put(PlantType.APPEASE_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM", "intro"));
        PLANTS.put(PlantType.ARMA_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM", "intro"));
        PLANTS.put(PlantType.BOMBARD_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM", "intro"));
        PLANTS.put(PlantType.BONK_CHOY, new PamRef("768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM", "idle"));
        PLANTS.put(PlantType.BOWLING_BULB, new PamRef("768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM", "idle"));
        PLANTS.put(PlantType.CABBAGE_PULT, new PamRef("768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM", "idle"));
        PLANTS.put(PlantType.CACTUS, new PamRef("768/INITIAL/PLANT/CACTUS/CACTUS.PAM", "idle"));
        PLANTS.put(PlantType.CAULIPOWER, new PamRef("768/INITIAL/PLANT/CAULIPOWER/CAULIPOWER.PAM", "idle1_1"));
        PLANTS.put(PlantType.CHERRY_BOMB, new PamRef("768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM", "idle"));
        PLANTS.put(PlantType.CHOMPER, new PamRef("768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM", "idle"));
        PLANTS.put(PlantType.CITRON, new PamRef("768/FULL/PLANT/CITRON/CITRON.PAM", "idle"));
        PLANTS.put(PlantType.DOOM_SHROOM, new PamRef("768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM", "stage1_spawn"));
        PLANTS.put(PlantType.ELECTRIC_BLUEBERRY, new PamRef("768/INITIAL/PLANT/ELECTRICBLUEBERRY/ELECTRICBLUEBERRY.PAM", "idle1_1"));
        PLANTS.put(PlantType.ENCHANT_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM", "intro"));
        PLANTS.put(PlantType.ENDURIAN, new PamRef("768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM", "idle"));
        PLANTS.put(PlantType.ENFORCE_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM", "intro"));
        PLANTS.put(PlantType.ENLIGHTEN_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM", "intro"));
        PLANTS.put(PlantType.EXPLODE_O_NUT, new PamRef("768/INITIAL/PLANT/EXPLODEONUT/EXPLODEONUT.PAM", "idle"));
        PLANTS.put(PlantType.FIRE_PEASHOOTER, new PamRef("768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.FUME_SHROOM, new PamRef("768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM", "idle"));
        PLANTS.put(PlantType.GARLIC, new PamRef("768/FULL/PLANT/GARLIC/GARLIC.PAM", "idle"));
        PLANTS.put(PlantType.GOLD_BLOOM, new PamRef("768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM", "idle"));
        PLANTS.put(PlantType.GOO_PEASHOOTER, new PamRef("768/INITIAL/PLANT/GOOPEASHOOTER/GOOPEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.GRAPESHOT, new PamRef("768/INITIAL/PLANT/GRAPESHOT/GRAPESHOT.PAM", "idle"));
        PLANTS.put(PlantType.GRAVE_BUSTER, new PamRef("768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM", "attack"));
        PLANTS.put(PlantType.HOT_POTATO, new PamRef("768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM", "idle"));
        PLANTS.put(PlantType.HYPNO_SHROOM, new PamRef("768/INITIAL/PLANT/HYPNOSHROOM/HYPNOSHROOM.PAM", "idle"));
        PLANTS.put(PlantType.ICE_SHROOM, new PamRef("768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM", "idle"));
        PLANTS.put(PlantType.IMITATER, new PamRef("768/INITIAL/PLANT/IMITATER/IMITATER.PAM", "idle"));
        PLANTS.put(PlantType.JALAPENO, new PamRef("768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM", "idle"));
        PLANTS.put(PlantType.KIWIBEAST, new PamRef("768/INITIAL/PLANT/KIWIBEAST/KIWIBEAST.PAM", "idle_stage1_"));
        PLANTS.put(PlantType.LILY_PAD, new PamRef("768/FULL/PLANT/LILYPAD/LILYPAD.PAM", "idle"));
        PLANTS.put(PlantType.MAGNET_SHROOM, new PamRef("768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM", "idle"));
        PLANTS.put(PlantType.MELON_PULT, new PamRef("768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM", "idle"));
        PLANTS.put(PlantType.PEASHOOTER, new PamRef("768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"));
        PLANTS.put(PlantType.PEA_POD, new PamRef("768/FULL/PLANT/PEAPOD/PEAPOD.PAM", "idle"));
        PLANTS.put(PlantType.PEPPER_PULT, new PamRef("768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM", "idle"));
        PLANTS.put(PlantType.PHAT_BEET, new PamRef("768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM", "idle"));
        PLANTS.put(PlantType.POTATO_MINE, new PamRef("768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM", "idle"));
        PLANTS.put(PlantType.PRIMAL_POTATO_MINE, new PamRef("768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM", "idle"));
        PLANTS.put(PlantType.PRIMAL_SUNFLOWER, new PamRef("768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM", "idle"));
        PLANTS.put(PlantType.PUFF_SHROOM, new PamRef("768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM", "idle_stage1"));
        PLANTS.put(PlantType.PUMPKIN, new PamRef("768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM", "idle"));
        PLANTS.put(PlantType.REINFORCE_MINT, new PamRef("768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM", "intro"));
        PLANTS.put(PlantType.REPEATER, new PamRef("768/INITIAL/PLANT/REPEATER/REPEATER.PAM", "idle"));
        PLANTS.put(PlantType.SEA_SHROOM, new PamRef("768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM", "idle"));
        PLANTS.put(PlantType.SNOW_PEA, new PamRef("768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM", "idle"));
        PLANTS.put(PlantType.SPLIT_PEA, new PamRef("768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM", "idle"));
        PLANTS.put(PlantType.SQUASH, new PamRef("768/INITIAL/PLANT/SQUASH/SQUASH.PAM", "idle"));
        PLANTS.put(PlantType.STARFRUIT, new PamRef("768/INITIAL/PLANT/STARFRUIT/STARFRUIT.PAM", "idle"));
        PLANTS.put(PlantType.SUNFLOWER, new PamRef("768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM", "idle"));
        PLANTS.put(PlantType.SUN_BEAN, new PamRef("768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM", "idle"));
        PLANTS.put(PlantType.SUN_SHROOM, new PamRef("768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM", "idle_stage1"));
        PLANTS.put(PlantType.SWEET_POTATO, new PamRef("768/INITIAL/PLANT/SWEETPOTATO/SWEETPOTATO.PAM", "idle"));
        PLANTS.put(PlantType.TALL_NUT, new PamRef("768/FULL/PLANT/TALLNUT/TALLNUT.PAM", "idle"));
        PLANTS.put(PlantType.TANGLE_KELP, new PamRef("768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM", "idle"));
        PLANTS.put(PlantType.THREEPEATER, new PamRef("768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM", "idle"));
        PLANTS.put(PlantType.TORCHWOOD, new PamRef("768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM", "idle"));
        PLANTS.put(PlantType.WALL_NUT, new PamRef("768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM", "idle"));
        PLANTS.put(PlantType.WASABI_WHIP, new PamRef("768/INITIAL/PLANT/WASABIWHIP/WASABIWHIP.PAM", "idle"));
        PLANTS.put(PlantType.WINTER_MELON, new PamRef("768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM", "idle"));
    }

    private static void initZombies() {
        ZOMBIES.put(ZombieType.ALLSTAR, new PamRef("768/FULL/ZOMBIE/ZOMBIE_MODERN_ALLSTAR/ZOMBIE_MODERN_ALLSTAR.PAM", "idle"));
        ZOMBIES.put(ZombieType.ARCADE, new PamRef("768/FULL/ZOMBIE/ZOMBIE_80S_ARCADE/ZOMBIE_80S_ARCADE.PAM", "idle"));
        ZOMBIES.put(ZombieType.BARREL_ROLLER, new PamRef("768/FULL/ZOMBIE/ZOMBIE_PIRATE_BARREL_PUSHER/ZOMBIE_PIRATE_BARREL_PUSHER.PAM", "idle"));
        ZOMBIES.put(ZombieType.BRICK_HEAD, new PamRef("768/FULL/ZOMBIE/ZOMBIE_DARK_BASIC_BRICK/ZOMBIE_DARK_BASIC_BRICK.PAM", "idle"));
        ZOMBIES.put(ZombieType.BUCKET_HEAD, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle"));
        ZOMBIES.put(ZombieType.CONE_HEAD, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle"));
        ZOMBIES.put(ZombieType.DEFAULT, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", "idle"));
        ZOMBIES.put(ZombieType.DODO, new PamRef("768/FULL/ZOMBIE/ZOMBIE_ICEAGE_DODORIDER/ZOMBIE_ICEAGE_DODORIDER.PAM", "idle"));
        ZOMBIES.put(ZombieType.EXPLORER, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM", "idle"));
        ZOMBIES.put(ZombieType.FISHERMAN, new PamRef("768/FULL/ZOMBIE/ZOMBIE_BEACH_FISHERMAN/ZOMBIE_BEACH_FISHERMAN.PAM", "idle"));
        // غول (گارگانتوار): طبق درخواست، از نسخه‌ی VASE_GARGANTUAR داخل پوشه‌ی ZOMBIE استفاده
        // می‌شود (همان زامبیِ غولی که از کوزه بیرون می‌آید)؛ دقت شود که مسیرِ داخلِ VASEBREAKER
        // خودِ کوزه است (در VaseAssets) و این یکی خودِ زامبی
        ZOMBIES.put(ZombieType.GARGANTUAR, new PamRef("768/FULL/ZOMBIE/VASE_GARGANTUAR/VASE_GARGANTUAR.PAM", "idle"));
        ZOMBIES.put(ZombieType.HUNTER, new PamRef("768/FULL/ZOMBIE/ZOMBIE_ICEAGE_HUNTER/ZOMBIE_ICEAGE_HUNTER.PAM", "idle"));
        ZOMBIES.put(ZombieType.IMP, new PamRef("768/FULL/ZOMBIE/GARGANTUAR_IMP/GARGANTUAR_IMP.PAM", "idle"));
        ZOMBIES.put(ZombieType.IMP_DRAGON, new PamRef("768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_DRAGON/ZOMBIE_DARK_IMP_DRAGON.PAM", "idle"));
        ZOMBIES.put(ZombieType.KING, new PamRef("768/FULL/ZOMBIE/ZOMBIE_DARK_KING/ZOMBIE_DARK_KING.PAM", "idle"));
        ZOMBIES.put(ZombieType.NEWS_PAPER, new PamRef("768/FULL/ZOMBIE/ZOMBIE_MODERN_NEWSPAPER/ZOMBIE_MODERN_NEWSPAPER.PAM", "idle_newspaper"));
        ZOMBIES.put(ZombieType.OCTOPUS, new PamRef("768/FULL/ZOMBIE/ZOMBIE_BEACH_OCTOPUS/ZOMBIE_BEACH_OCTOPUS.PAM", "idle"));
        ZOMBIES.put(ZombieType.PIANO, new PamRef("768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM", "idle"));
        ZOMBIES.put(ZombieType.PROSPECTOR, new PamRef("768/FULL/ZOMBIE/ZOMBIE_PROSPECTOR/ZOMBIE_PROSPECTOR.PAM", "idle"));
        ZOMBIES.put(ZombieType.RA, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM", "idle"));
        ZOMBIES.put(ZombieType.SNORKEL, new PamRef("768/FULL/ZOMBIE/ZOMBIE_BEACH_SNORKELER/ZOMBIE_BEACH_SNORKELER.PAM", "idle"));
        ZOMBIES.put(ZombieType.TOMB_RAISER, new PamRef("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM", "idle"));
        ZOMBIES.put(ZombieType.TROGLOBITE, new PamRef("768/FULL/ZOMBIE/ZOMBIE_DINO_TROGLOBITE/ZOMBIE_DINO_TROGLOBITE.PAM", "idle"));
        ZOMBIES.put(ZombieType.WIZARD, new PamRef("768/FULL/ZOMBIE/ZOMBIE_DARK_WIZARD/ZOMBIE_DARK_WIZARD.PAM", "idle"));
    }
}
