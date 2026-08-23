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
        //to do: متن دیالوگ‌های Ancient Egypt - مرحله‌ی ۱
        put("Ancient Egypt", 1, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Ancient Egypt L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Ancient Egypt L1"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Ancient Egypt L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Ancient Egypt L1")
        ));
        //to do: متن دیالوگ‌های Ancient Egypt - مرحله‌ی ۲
        put("Ancient Egypt", 2, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Ancient Egypt L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Ancient Egypt L2"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Ancient Egypt L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Ancient Egypt L2")
        ));
        //to do: متن دیالوگ‌های Ancient Egypt - مرحله‌ی ۳
        put("Ancient Egypt", 3, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Ancient Egypt L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Ancient Egypt L3"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Ancient Egypt L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Ancient Egypt L3")
        ));

        // ------------------------- Frozen Caves --------------------------
        //to do: متن دیالوگ‌های Frozen Caves - مرحله‌ی ۱
        put("Frozen Caves", 1, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Frozen Caves L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Frozen Caves L1"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Frozen Caves L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Frozen Caves L1")
        ));
        //to do: متن دیالوگ‌های Frozen Caves - مرحله‌ی ۲
        put("Frozen Caves", 2, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Frozen Caves L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Frozen Caves L2"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Frozen Caves L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Frozen Caves L2")
        ));
        //to do: متن دیالوگ‌های Frozen Caves - مرحله‌ی ۳
        put("Frozen Caves", 3, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Frozen Caves L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Frozen Caves L3"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Frozen Caves L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Frozen Caves L3")
        ));

        // ------------------------ Big Wave Beach -------------------------
        //to do: متن دیالوگ‌های Big Wave Beach - مرحله‌ی ۱
        put("Big Wave Beach", 1, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Big Wave Beach L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Big Wave Beach L1"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Big Wave Beach L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Big Wave Beach L1")
        ));
        //to do: متن دیالوگ‌های Big Wave Beach - مرحله‌ی ۲
        put("Big Wave Beach", 2, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Big Wave Beach L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Big Wave Beach L2"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Big Wave Beach L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Big Wave Beach L2")
        ));
        //to do: متن دیالوگ‌های Big Wave Beach - مرحله‌ی ۳
        put("Big Wave Beach", 3, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Big Wave Beach L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Big Wave Beach L3"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Big Wave Beach L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Big Wave Beach L3")
        ));

        // --------------------------- Dark Ages ---------------------------
        //to do: متن دیالوگ‌های Dark Ages - مرحله‌ی ۱
        put("Dark Ages", 1, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Dark Ages L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Dark Ages L1"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Dark Ages L1"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Dark Ages L1")
        ));
        //to do: متن دیالوگ‌های Dark Ages - مرحله‌ی ۲
        put("Dark Ages", 2, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Dark Ages L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Dark Ages L2"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Dark Ages L2"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Dark Ages L2")
        ));
        //to do: متن دیالوگ‌های Dark Ages - مرحله‌ی ۳
        put("Dark Ages", 3, lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Dark Ages L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Dark Ages L3"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Dark Ages L3"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Dark Ages L3")
        ));

        //to do: متن دیالوگ‌های بازی امتیازی (Score Game)
        SCORE_GAME_DIALOGUES = lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - Score Game"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - Score Game"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - Score Game"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - Score Game")
        );

        // فالبکِ نهایی: اگر چپتری کلاً در مپ بالا تعریف نشده باشد
        DEFAULT_DIALOGUES = lines(
                new Line(Speaker.PENNY,       "TODO: Penny line 1 - default"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 1 - default"),
                new Line(Speaker.PENNY,       "TODO: Penny line 2 - default"),
                new Line(Speaker.CRAZY_DAVE,  "TODO: Crazy Dave line 2 - default")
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
