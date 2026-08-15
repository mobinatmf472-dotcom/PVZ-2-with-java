package com.workshop.views.pam;

import com.workshop.models.gameChapters.Chapter;

/**
 * ‫نگاشت هر فصل بازی به اسپرایت‌های واقعی نقشه‌ی جهان (WORLDMAP) خودِ بازی: گره‌ی مرحله‬
 * ‫(LEVEL_NODE)، پرتوی مسیر (MAP_PATH) و گره‌ی ویژه‌ی آخر فصل (ZOMBOSS_NODE_<world>).‬
 */
public class WorldMapAssets {

    public static final String LEVEL_NODE = "768/INITIAL/WORLDMAP/LEVEL_NODE/LEVEL_NODE.PAM";
    public static final String MAP_PATH = "768/INITIAL/WORLDMAP/MAP_PATH/MAP_PATH.PAM";

    /**
     * ‫تکه‌های تزیینی پس‌زمینه (صخره/سکوی شناور) هر دنیا اسم توصیفی ندارن، فقط ANIM1..ANIM35 هستن.‬
     * ‫ANIM1 رو به‌عنوان بهترین حدس برای «صخره» انتخاب کردم (چون کلیپ idle داره که با شناور بودن‬
     * ‫جور در میاد) ولی چون امکان رندر واقعی و دیدنش رو ندارم، ممکنه دقیق نباشه - اگه دیدی چیز‬
     * ‫دیگه‌ای بود (مثلا یه ابر یا درخت)، همین یه عدد رو عوض کن تا صخره‌ی درست پیدا بشه.‬
     */
    public static String backgroundRockPath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        String category = world.equals("EGYPT") ? "INITIAL" : "FULL";
        // اسم دقیق ANIM هر دنیا فرق داره چون ICEAGE از ANIM1 شروع نمی‌شه
        String animIndex = world.equals("ICEAGE") ? "ANIM3" : "ANIM1";
        return "768/" + category + "/WORLDMAP/" + world + "/" + animIndex + "/" + animIndex + ".PAM";
    }

    /** کلید دنیای واقعی بازی (برای اسم فایل‌های ZOMBOSS_NODE_*) بر اساس اسم فصل خودمون. */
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
