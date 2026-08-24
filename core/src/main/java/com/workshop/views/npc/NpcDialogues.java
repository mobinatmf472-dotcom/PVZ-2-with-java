package com.workshop.views.npc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * محتوای دیالوگ‌های NPC (پنی و کریزی دیو) — «داده‌ی» گفتگوها اینجا نگه‌داری می‌شود تا
 * نه GameView شلوغ شود و نه برای تغییر متن دیالوگ‌ها لازم باشد به کد رندر/کنترلر دست بزنید.
 *
 * دیالوگ‌ها به‌ازای هر «مرحله» جدا هستند (نه هر چپتر): مثلاً مرحله‌ی ۱، ۲ و ۳ِ Ancient Egypt
 * هر کدام ۴ دیالوگِ مستقلِ خودشان را دارند. هر مرحله دقیقاً ۴ دیالوگ دارد: ۲ تا از پنی و
 * ۲ تا از کریزی دیو (ترتیب پیش‌فرض: پنی، دیو، پنی، دیو — قابل تغییر است).
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │  فقط همین فایل را پر کنید:                                               │
 * │   ۱) مسیر PAM و نام کلیپِ انیمیشن هر NPC (ثابت‌های پایین)                 │
 * │   ۲) متن دیالوگ‌های هر مرحله از هر چپتر + بازی امتیازی (بلوک static)     │
 * └──────────────────────────────────────────────────────────────────────────┘
 *
 * نکته: متن دیالوگ‌ها را انگلیسی بنویسید؛ فونتِ اسکینِ بازی حروف فارسی ندارد و
 * متن فارسی به‌صورت مربع‌های خالی نمایش داده می‌شود.
 */
public final class NpcDialogues {

    // ==================================================================
    //  ۱) اسیت‌های انیمیشن NPCها
    // ==================================================================
    //to do: مسیر فایل PAM پنی را اینجا بگذارید (مثل ".../PENNY.PAM")
    public static final String PENNY_PAM_PATH = "768/INITIAL/WINNIE/WINNIE/WINNIE.PAM";
    //to do: نام کلیپِ انیمیشن پنی داخل همان PAM (مثل "talk" یا "idle")
    public static final String PENNY_CLIP_NAME = "anim_idle";

    //to do: مسیر فایل PAM کریزی دیو را اینجا بگذارید (مثل ".../CRAZYDAVE.PAM")
    public static final String CRAZY_DAVE_PAM_PATH = "768/INITIAL/CRAZYDAVE/CRAZYDAVE/CRAZYDAVE.PAM";
    //to do: نام کلیپِ انیمیشن کریزی دیو داخل همان PAM (مثل "talk" یا "idle")
    public static final String CRAZY_DAVE_CLIP_NAME = "anim_idle";

    // ==================================================================
    //  ۲) مدلِ یک خط دیالوگ
    // ==================================================================
    public enum Speaker {
        PENNY("Penny"),
        CRAZY_DAVE("Crazy Dave");

        private final String displayName;

        Speaker(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }
    }

    /** یک خط دیالوگ: چه کسی + چه متنی. */
    public static final class Line {
        public final Speaker speaker;
        public final String text;

        public Line(Speaker speaker, String text) {
            this.speaker = speaker;
            this.text = text;
        }
    }

    // ==================================================================
    //  ۳) متن دیالوگ‌ها — برای «هر مرحله از هر چپتر» ۴ خط (۲ پنی + ۲ دیو)
    // ==================================================================
    // ساختار: نام چپتر -> (شماره‌ی مرحله -> ۴ خط دیالوگ)
    // نام چپترها دقیقاً همان چیزی است که Chapter.getChapterName() برمی‌گرداند:
    // "Ancient Egypt"، "Frozen Caves"، "Big Wave Beach" و "Dark Ages"
    //
    // فالبک‌ها (تا بازی هیچ‌وقت کرش نکند):
    //  - اگر «آن مرحله» تعریف نشده باشد اما چپترش تعریف شده -> دیالوگِ مرحله‌ی ۱ همان چپتر
    //  - اگر چپتر کلاً تعریف نشده باشد -> DEFAULT_DIALOGUES
    private static final Map<String, Map<Integer, List<Line>>> LEVEL_DIALOGUES = new HashMap<>();
    private static List<Line> SCORE_GAME_DIALOGUES;
    private static List<Line> DEFAULT_DIALOGUES;

    static {
        // ------------------------- Ancient Egypt -------------------------
        put("Ancient Egypt", 1, lines(
            new Line(Speaker.PENNY,       "Greetings, User Dave. We have traveled back in time to Ancient Egypt. The undead are approaching."),
            new Line(Speaker.CRAZY_DAVE,  "Wait, what?! I just wanted to eat my taco again! Where are we?"),
            new Line(Speaker.PENNY,       "Focus. We must defend the lawn. Plant Peashooters and gather sun to survive."),
            new Line(Speaker.CRAZY_DAVE,  "No time for history lessons! Let's plant some veggies and WABBY WABBO!")
        ));

        put("Ancient Egypt", 2, lines(
            new Line(Speaker.PENNY,       "The temperature is rising. More reanimated subjects are on the radar."),
            new Line(Speaker.CRAZY_DAVE,  "So much sand! It's getting into all my empty flower pots!"),
            new Line(Speaker.PENNY,       "Please remain focused. They are approaching from the right."),
            new Line(Speaker.CRAZY_DAVE,  "Right, left, who cares? Get ready to plant!")
        ));

        put("Ancient Egypt", 3, lines(
            new Line(Speaker.PENNY,       "I detect a massive wave converging on the pyramids."),
            new Line(Speaker.CRAZY_DAVE,  "Do you think they built these pyramids to store giant tacos?"),
            new Line(Speaker.PENNY,       "Highly illogical. Ready your defenses immediately."),
            new Line(Speaker.CRAZY_DAVE,  "Alright, alright! Time to show them some green power!")
        ));

        // ------------------------- Frozen Caves --------------------------
        put("Frozen Caves", 1, lines(
            new Line(Speaker.PENNY,       "Warning: Sub-zero temperatures detected. Plants may freeze."),
            new Line(Speaker.CRAZY_DAVE,  "Brrrr! I should have brought my extra-spicy hot sauce!"),
            new Line(Speaker.PENNY,       "You must use heat-generating plants to keep our defense line active."),
            new Line(Speaker.CRAZY_DAVE,  "Hot plants, cold zombies! Let's melt 'em down!")
        ));

        put("Frozen Caves", 2, lines(
            new Line(Speaker.PENNY,       "The icy winds are carrying another horde of hostiles."),
            new Line(Speaker.CRAZY_DAVE,  "My beard is freezing! Do zombies even feel the cold?"),
            new Line(Speaker.PENNY,       "They lack an active nervous system, so no."),
            new Line(Speaker.CRAZY_DAVE,  "That's totally unfair! Let's hit them with everything we've got!")
        ));

        put("Frozen Caves", 3, lines(
            new Line(Speaker.PENNY,       "This ice age is proving to be extremely hazardous."),
            new Line(Speaker.CRAZY_DAVE,  "I bet there's a frozen prehistoric taco buried around here somewhere."),
            new Line(Speaker.PENNY,       "Please prioritize survival over your culinary fantasies."),
            new Line(Speaker.CRAZY_DAVE,  "Survival means tacos! Defend the lawn!")
        ));

        // ------------------------ Big Wave Beach -------------------------
        put("Big Wave Beach", 1, lines(
            new Line(Speaker.PENNY,       "We are at the beach. Observe the tide line; you cannot plant directly on water."),
            new Line(Speaker.CRAZY_DAVE,  "Water? But I forgot my swimming trunks!"),
            new Line(Speaker.PENNY,       "Deploying Lily Pads is mandatory for aquatic placement."),
            new Line(Speaker.CRAZY_DAVE,  "It's time to make a huge splash! Wabby Wabbo!")
        ));

        put("Big Wave Beach", 2, lines(
            new Line(Speaker.PENNY,       "The tide is shifting. Prepare for amphibious attackers."),
            new Line(Speaker.CRAZY_DAVE,  "Ah, the sound of the ocean... and the groans of the undead."),
            new Line(Speaker.PENNY,       "Keep your plants safe from the rising waters."),
            new Line(Speaker.CRAZY_DAVE,  "Surf's up, zombies! Let's wipe them out!")
        ));

        put("Big Wave Beach", 3, lines(
            new Line(Speaker.PENNY,       "Multiple hostiles detected emerging from the deep end."),
            new Line(Speaker.CRAZY_DAVE,  "Do you think they want a beach party?"),
            new Line(Speaker.PENNY,       "They want your brains, User Dave."),
            new Line(Speaker.CRAZY_DAVE,  "Not on my watch! Plant faster!")
        ));

        // --------------------------- Dark Ages ---------------------------
        put("Dark Ages", 1, lines(
            new Line(Speaker.PENNY,       "It is nighttime. Sun will not fall from the sky in this era."),
            new Line(Speaker.CRAZY_DAVE,  "No sun? Then how am I supposed to get a tan?!"),
            new Line(Speaker.PENNY,       "Rely on Sun-shrooms or cost-efficient fungi for an economic defense."),
            new Line(Speaker.CRAZY_DAVE,  "Mushrooms are great on pizza! Let's plant a bunch!")
        ));

        put("Dark Ages", 2, lines(
            new Line(Speaker.PENNY,       "The darkness conceals their approach. Stay vigilant."),
            new Line(Speaker.CRAZY_DAVE,  "I hear clanking! Are they wearing armor?"),
            new Line(Speaker.PENNY,       "Yes, standard medieval protection. Adjust your layout accordingly."),
            new Line(Speaker.CRAZY_DAVE,  "Armor won't save them from my crazy plants!")
        ));

        put("Dark Ages", 3, lines(
            new Line(Speaker.PENNY,       "This time period is exceptionally bleak and perilous."),
            new Line(Speaker.CRAZY_DAVE,  "I miss the sun. And my taco. Mostly the taco."),
            new Line(Speaker.PENNY,       "Defeat this wave so we can leave the Dark Ages behind."),
            new Line(Speaker.CRAZY_DAVE,  "Let's light them up! Charge!")
        ));

        // --------------------------- Score Game --------------------------
        SCORE_GAME_DIALOGUES = lines(
            new Line(Speaker.PENNY,       "Welcome to the Score Game arena. Your objective is to maximize points."),
            new Line(Speaker.CRAZY_DAVE,  "Points? Do I get a prize? Like a giant, shiny taco?!"),
            new Line(Speaker.PENNY,       "Defeating stronger zombies and surviving longer yields a higher score multiplier."),
            new Line(Speaker.CRAZY_DAVE,  "Infinite zombies, infinite points! Let's get crazy! Wabby Wabbo!")
        );

        // --------------------------- Default Fallback --------------------
        DEFAULT_DIALOGUES = lines(
            new Line(Speaker.PENNY,       "Error: Unidentified temporal location. Proceed with caution."),
            new Line(Speaker.CRAZY_DAVE,  "I have no idea where we are, but I know what to do!"),
            new Line(Speaker.PENNY,       "Lawn defense remains our primary objective."),
            new Line(Speaker.CRAZY_DAVE,  "Let's plant some stuff and see what happens!")
        );
    }

    private static List<Line> lines(Line... dialogueLines) {
        return new ArrayList<>(Arrays.asList(dialogueLines));
    }

    private static void put(String chapterName, int level, List<Line> dialogueLines) {
        LEVEL_DIALOGUES.computeIfAbsent(chapterName, k -> new HashMap<>()).put(level, dialogueLines);
    }

    // ==================================================================
    //  API
    // ==================================================================
    /**
     * دیالوگ‌های شروعِ یک مرحله‌ی مشخص از یک چپتر (مثلاً forLevel("Ancient Egypt", 2)).
     * اگر آن مرحله تعریف نشده باشد -> دیالوگ مرحله‌ی ۱ همان چپتر؛ اگر چپتر ناشناخته باشد -> پیش‌فرض.
     */
    public static List<Line> forLevel(String chapterName, int level) {
        Map<Integer, List<Line>> chapterLevels =
                (chapterName != null) ? LEVEL_DIALOGUES.get(chapterName) : null;
        if (chapterLevels == null) {
            return DEFAULT_DIALOGUES;
        }
        List<Line> result = chapterLevels.get(level);
        if (result == null) {
            result = chapterLevels.get(1); // فالبک: مرحله‌ی ۱ همان چپتر
        }
        return (result != null) ? result : DEFAULT_DIALOGUES;
    }

    /** دیالوگ‌های شروعِ بازی امتیازی (Score Game). */
    public static List<Line> forScoreGame() {
        return SCORE_GAME_DIALOGUES;
    }

    private NpcDialogues() {
        // کلاسِ فقط‌داده؛ نمونه‌سازی ندارد
    }
}
