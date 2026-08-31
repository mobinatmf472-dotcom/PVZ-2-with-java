package com.workshop.views.pam;

import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.ui.UiAssets;

/**
 * ‫نگاشت هر فصل بازی به اسپرایت‌های واقعی نقشه‌ی جهان (WORLDMAP) خودِ بازی: گره‌ی مرحله‬
 * ‫(LEVEL_NODE)، پرتوی مسیر (MAP_PATH)، گره‌ی ویژه‌ی آخر فصل (ZOMBOSS_NODE_<world>)، و‬
 * ‫جزیره/پرتال/قفل/مترِ سختیِ منوی انتخابِ دنیا.‬
 */
public class WorldMapAssets {

    public static final String LEVEL_NODE = "768/INITIAL/WORLDMAP/LEVEL_NODE/LEVEL_NODE.PAM";
    public static final String MAP_PATH = "768/INITIAL/WORLDMAP/MAP_PATH/MAP_PATH.PAM";

    // ------------------------------------------------------------------------
    // ‫مسیرهایی که خودت دادی — منوی ادونچر فقط از همین‌ها استفاده می‌کند.‬
    // ------------------------------------------------------------------------

    /** ‫جزیره‌ی ساحل (موج بزرگ).‬ */
    public static final String ISLAND_BEACH = "768/FULL/WORLDMAP/BEACH/ANIM27/ANIM27.PAM";
    /** ‫جزیره‌ی قرون تاریک.‬ */
    public static final String ISLAND_DARK = "768/FULL/WORLDMAP/DARK/ANIM22/ANIM22.PAM";
    /** ‫پرتالِ چرخانی که پشتِ جزیره‌ی انتخاب‌شده می‌نشیند.‬ */
    public static final String UNIVERSE_PORTAL =
            "768/INITIAL/UI/UNIVERSE/INVASION_UNIVERSE_PORTAL/INVASION_UNIVERSE_PORTAL.PAM";
    /** ‫قفلِ دنیاهای بازنشده.‬ */
    public static final String WORLD_LOCK = "768/INITIAL/UI/UNIVERSE/WORLD_LOCK/WORLD_LOCK.PAM";
    /** ‫مترِ سختی (همان نوارِ Difficulty زیرِ نامِ دنیا).‬ */
    public static final String DIFFICULTY_METER = "768/DEV/UI/QUESTS/DIFFICULTY_METER/DIFFICULTY_METER.PAM";

    // ------------------------------------------------------------------------
    // ‫نقشه‌ی مراحلِ هر فصل (تصویر ۳) — همان مسیرهایی که فرستادی.‬
    // ------------------------------------------------------------------------

    /** ‫انیمیشنِ قفلِ عمومی (روی گره‌های قفل).‬ */
    public static final String LOCK_ANIMS = "768/FULL/UI/LOCK_ANIMS/LOCK_ANIMS.PAM";
    /** ‫قفلِ کوچک (روی گره‌های «به‌زودی»).‬ */
    public static final String SLOT_LOCK_SMALL = "768/INITIAL/UI/CHOOSER/SLOT_LOCK_SMALL/SLOT_LOCK_SMALL.PAM";
    /** ‫جایگاهِ درخشانِ زیر گره‌ی مرحله‌ی فعلی (از زن‌گاردن).‬ */
    public static final String GROWING_PLANT_SLOT =
            "768/INITIAL/ZEN_GARDEN/GROWING_PLANT_SLOT/GROWING_PLANT_SLOT.PAM";
    /** ‫پافِ دود روی گره‌های تمام‌شده.‬ */
    public static final String PLANT_POOF = "768/INITIAL/ZEN_GARDEN/PLANT_POOF/PLANT_POOF.PAM";
    /** ‫جوانه‌ی راهنما (همان شخصیتِ کوچکِ کنارِ بنرِ پایین).‬ */
    public static final String SPROUTDOOBER = "768/INITIAL/ZEN_GARDEN/SPROUTDOOBER/SPROUTDOOBER.PAM";

    /**
     * ‫تکه‌های تزیینیِ شناورِ پس‌زمینه‌ی نقشه‌ی هر دنیا (دقیقا همان ANIM هایی که دادی).‬
     * ‫ترتیب مهم است: [چپ‌دور، چپ‌نزدیک، راست‌نزدیک، راست‌دور، ...]‬
     */
    public static String[] decorPaths(Chapter chapter) {
        String world = worldKeyFor(chapter);
        switch (world) {
            case "BEACH":
                return new String[]{
                        anim("FULL", "BEACH", 10), anim("FULL", "BEACH", 11), anim("FULL", "BEACH", 14)
                };
            case "DARK":
                // ‫از پیش‌نمایشِ Asset Browser خودت: ANIM10 صندوق، ANIM15 سنگ، ANIM16 جواهر، ANIM22 قلعه.‬
                return new String[]{
                        anim("FULL", "DARK", 15), anim("FULL", "DARK", 10),
                        anim("FULL", "DARK", 16), anim("FULL", "DARK", 22)
                };
            case "ICEAGE":
                return new String[]{
                        anim("FULL", "ICEAGE", 26), anim("FULL", "ICEAGE", 27), anim("FULL", "ICEAGE", 28)
                };
            case "COWBOY":
                return new String[]{
                        anim("FULL", "COWBOY", 1), anim("FULL", "COWBOY", 3), anim("FULL", "COWBOY", 7),
                        anim("FULL", "COWBOY", 8), anim("FULL", "COWBOY", 9), anim("FULL", "COWBOY", 11)
                };
            case "DINO":
                return new String[]{
                        anim("FULL", "DINO", 2), anim("FULL", "DINO", 25),
                        anim("FULL", "DINO", 31), anim("FULL", "DINO", 33)
                };
            default:
                // ‫از پیش‌نمایشِ Asset Browser خودت: ANIM18/19/20 تخته‌سنگِ شنی و ANIM27 جزیره‌ی چادر.‬
                return new String[]{
                        anim("INITIAL", "EGYPT", 18), anim("INITIAL", "EGYPT", 19),
                        anim("INITIAL", "EGYPT", 20), anim("INITIAL", "EGYPT", 27)
                };
        }
    }

    /** ‫معادلِ PNG همان تکه‌های تزیینی در اطلسِ همان دنیا (island<شماره>) برای وقتی PAM نیست.‬ */
    public static String[] decorImageNames(Chapter chapter) {
        String world = worldKeyFor(chapter);
        switch (world) {
            case "BEACH":
                return new String[]{"island13", "island14", "island16", "island22"};
            case "DARK":
                return new String[]{"island19", "island20", "island13", "island21"};
            case "ICEAGE":
                return new String[]{"island22", "island23", "island24", "island41"};
            default:
                return new String[]{"island18", "island19", "island20", "island27"};
        }
    }

    private static String anim(String category, String world, int index) {
        return "768/" + category + "/WORLDMAP/" + world + "/ANIM" + index + "/ANIM" + index + ".PAM";
    }

    /** ‫تصویرِ ثابتِ گره‌ی مرحله در اطلسِ WORLDMAPSPINE (سه حالتِ عادی/مینی‌گیم/غول‌آخر).‬ */
    public static String levelNodeImageName(boolean boss) {
        return boss ? "level_node_gargantuar_130x128" : "level_node_130x128";
    }

    /** ‫تصویرِ ثابتِ پرتوِ مسیر بین گره‌ها.‬ */
    public static String mapPathImageName() {
        return "map_path_135x16";
    }

    /** ‫تصویرِ ثابتِ جایگزینِ قفلِ گره‌ها.‬ */
    public static String smallLockImageName() {
        return "lock_small";
    }

    /**
     * ‫تکه‌های تزیینی پس‌زمینه (صخره/سکوی شناور) هر دنیا اسم توصیفی ندارن، فقط ANIM1..ANIM35 هستن.‬
     */
    public static String backgroundRockPath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        String category = world.equals("EGYPT") ? "INITIAL" : "FULL";
        String animIndex = world.equals("ICEAGE") ? "ANIM3" : "ANIM1";
        return "768/" + category + "/WORLDMAP/" + world + "/" + animIndex + "/" + animIndex + ".PAM";
    }

    /**
     * ‫جزیره‌ی شناورِ هر دنیا در منوی انتخابِ دنیا.‬
     * <p>
     * ‫فقط برای BEACH و DARK فایلِ PAM داریم (همان دو مسیری که دادی)؛ برای بقیه‬
     * ‫null برمی‌گردد تا ویو از پرتال + آیکونِ دنیای همان فصل استفاده کند.‬
     */
    public static String islandPath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        if (world.equals("BEACH")) return ISLAND_BEACH;
        if (world.equals("DARK")) return ISLAND_DARK;
        return null;
    }

    /** ‫کلیپِ جزیره‌ها؛ اگر در Asset Browser اسم دیگری دیدی، فقط همین یک رشته را عوض کن.‬ */
    public static String islandClip() {
        // ‫کلیپِ فایل‌های WORLDMAP/UNIVERSE/QUESTS در بازی اسمِ "animation" دارد (نه idle).‬
        // ‫اگر فایلی اسمِ دیگری داشت، PamAssets.resolveClipName خودش پیداش می‌کند.‬
        return "animation";
    }

    /** ‫اطلسِ جزیره‌ی هر دنیا (از دو زیپِ ورلدمپی که فرستادی).‬ */
    public static String islandAtlasHint(Chapter chapter) {
        return "worldmap_" + worldKeyFor(chapter).toLowerCase() + "_768";
    }

    /**
     * ‫تصویرِ جزیره در اطلسِ همان دنیا (island<شماره‌ی همان ANIM>)، برای وقتی که PAM لود نشده.‬
     */
    public static String islandImageName(Chapter chapter) {
        String world = worldKeyFor(chapter);
        // ‫اسمِ داخلِ اطلسِ همان دنیا؛ فقط از فایل‌هایی که واقعا در همان پوشه هستند.‬
        if (world.equals("BEACH")) return "island27";
        if (world.equals("DARK")) return "island21";
        if (world.equals("ICEAGE")) return "island22";
        return "island5";
    }

    /** ‫آیکونِ دنیا در اطلس UI_UNIVERSE (egypt / iceage / beach / dark).‬ */
    public static String universeIconName(Chapter chapter) {
        return worldKeyFor(chapter).toLowerCase();
    }

    /** ‫تصویرِ جایگزین (جامِ دنیا) اگر هیچ کدام در دسترس نبود.‬ */
    public static String trophyName(Chapter chapter) {
        return worldKeyFor(chapter).toLowerCase() + "_trophy";
    }

    /** ‫اطلسِ پرتال و قفل و مترِ سختی (معادلِ تصویریِ همان PAM ها).‬ */
    public static String portalImageName() {
        return "universe_portal_755x755";
    }

    public static String lockImageName() {
        return "world_lock_205x188";
    }

    public static String difficultyMeterImageName(int tier) {
        int clamped = Math.max(1, Math.min(3, tier));
        return "difficulty_tier" + clamped + "_fill";
    }

    public static String worldKeyFor(Chapter chapter) {
        if (chapter == null) return "EGYPT";
        String name = chapter.getChapterName().toUpperCase();
        if (name.contains("EGYPT")) return "EGYPT";
        if (name.contains("FROZEN") || name.contains("ICE")) return "ICEAGE";
        if (name.contains("BEACH") || name.contains("WAVE")) return "BEACH";
        if (name.contains("DARK")) return "DARK";
        return "EGYPT";
    }

    public static String zombossNodePath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        String category = world.equals("EGYPT") ? "INITIAL" : "FULL";
        return "768/" + category + "/WORLDMAP/ZOMBOSS_NODE_" + world + "/ZOMBOSS_NODE_" + world + ".PAM";
    }

    /** ICEAGE تنها دنیایی‌ست که کلیپ فعالش با حرف بزرگ شروع می‌شه ("Active")، بقیه lowercase ("active"). */
    public static String zombossActiveClip(Chapter chapter) {
        return worldKeyFor(chapter).equals("ICEAGE") ? "Active" : "active";
    }
}
