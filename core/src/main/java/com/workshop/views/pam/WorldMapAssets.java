package com.workshop.views.pam;

import com.workshop.models.gameChapters.Chapter;


public class WorldMapAssets {

    public static final String LEVEL_NODE = "768/INITIAL/WORLDMAP/LEVEL_NODE/LEVEL_NODE.PAM";
    public static final String MAP_PATH = "768/INITIAL/WORLDMAP/MAP_PATH/MAP_PATH.PAM";


    public static final String ISLAND_BEACH = "768/FULL/WORLDMAP/BEACH/ANIM27/ANIM27.PAM";

    public static final String ISLAND_DARK = "768/FULL/WORLDMAP/DARK/ANIM22/ANIM22.PAM";

    public static final String UNIVERSE_PORTAL =
        "768/INITIAL/UI/UNIVERSE/INVASION_UNIVERSE_PORTAL/INVASION_UNIVERSE_PORTAL.PAM";

    public static final String WORLD_LOCK = "768/INITIAL/UI/UNIVERSE/WORLD_LOCK/WORLD_LOCK.PAM";

    public static final String DIFFICULTY_METER = "768/DEV/UI/QUESTS/DIFFICULTY_METER/DIFFICULTY_METER.PAM";


    public static final String LOCK_ANIMS = "768/FULL/UI/LOCK_ANIMS/LOCK_ANIMS.PAM";

    public static final String SLOT_LOCK_SMALL = "768/INITIAL/UI/CHOOSER/SLOT_LOCK_SMALL/SLOT_LOCK_SMALL.PAM";

    public static final String GROWING_PLANT_SLOT =
        "768/INITIAL/ZEN_GARDEN/GROWING_PLANT_SLOT/GROWING_PLANT_SLOT.PAM";

    public static final String PLANT_POOF = "768/INITIAL/ZEN_GARDEN/PLANT_POOF/PLANT_POOF.PAM";

    public static final String SPROUTDOOBER = "768/INITIAL/ZEN_GARDEN/SPROUTDOOBER/SPROUTDOOBER.PAM";


    public static String[] decorPaths(Chapter chapter) {
        String world = worldKeyFor(chapter);
        switch (world) {
            case "BEACH":
                return new String[]{
                    anim("FULL", "BEACH", 10), anim("FULL", "BEACH", 11), anim("FULL", "BEACH", 14)
                };
            case "DARK":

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

                return new String[]{
                    anim("INITIAL", "EGYPT", 18), anim("INITIAL", "EGYPT", 19),
                    anim("INITIAL", "EGYPT", 20), anim("INITIAL", "EGYPT", 27)
                };
        }
    }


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


    public static String levelNodeImageName(boolean boss) {
        return boss ? "level_node_gargantuar_130x128" : "level_node_130x128";
    }


    public static String mapPathImageName() {
        return "map_path_135x16";
    }


    public static String smallLockImageName() {
        return "lock_small";
    }


    public static String backgroundRockPath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        String category = world.equals("EGYPT") ? "INITIAL" : "FULL";
        String animIndex = world.equals("ICEAGE") ? "ANIM3" : "ANIM1";
        return "768/" + category + "/WORLDMAP/" + world + "/" + animIndex + "/" + animIndex + ".PAM";
    }


    public static String islandPath(Chapter chapter) {
        String world = worldKeyFor(chapter);
        if (world.equals("BEACH")) return ISLAND_BEACH;
        if (world.equals("DARK")) return ISLAND_DARK;
        return null;
    }


    public static String islandClip() {


        return "animation";
    }


    public static String islandAtlasHint(Chapter chapter) {
        return "worldmap_" + worldKeyFor(chapter).toLowerCase() + "_768";
    }


    public static String islandImageName(Chapter chapter) {
        String world = worldKeyFor(chapter);

        if (world.equals("BEACH")) return "island27";
        if (world.equals("DARK")) return "island21";
        if (world.equals("ICEAGE")) return "island22";
        return "island5";
    }


    public static String universeIconName(Chapter chapter) {
        return worldKeyFor(chapter).toLowerCase();
    }


    public static String trophyName(Chapter chapter) {
        return worldKeyFor(chapter).toLowerCase() + "_trophy";
    }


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
    
    public static String zombossActiveClip(Chapter chapter) {
        return worldKeyFor(chapter).equals("ICEAGE") ? "Active" : "active";
    }
}
