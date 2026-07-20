package models.enums.commands;

/**
 * دستورهای منوی مینی‌گیم Beghouled — با regex و الگوبرداری از GameMenuCommands.
 * نکته: ADVANCE_TIME دقیقا هم‌الگوی GameMenuCommands.ADVANCE_TIME است تا بتوانیم
 * ورودی را مستقیم به GameController.advanceTime بدهیم (استفاده مجدد از کد قبلی).
 * نکته: HELP باید بعد از بقیه دستورهای show چک شود چون "show" خالی هم راهنماست.
 */
public enum BeghouledCommands implements Commands {

    // نمایش نقشه (الگو از SHOW_MAP بقیه منوها، خروجی مخصوص همین گیم)
    SHOW_MAP("\\s*show\\s+map\\s*"),

    // گذر زمان (واجب — هم‌الگوی GameMenuCommands.ADVANCE_TIME)
    ADVANCE_TIME("\\s*advance\\s+time\\s+-t\\s+(?<count>\\d+)\\s+ticks\\s*"),

    // جابه‌جایی دو گیاه همسایه (x = ستون، y = سطر؛ مطابق قرارداد بقیه دستورهای پروژه)
    SWAP_PLANT("\\s*swap\\s+plant\\s+-l\\s+\\(\\s*(?<x1>\\d+)\\s*,\\s*(?<y1>\\d+)\\s*\\)\\s+with\\s+\\(\\s*(?<x2>\\d+)\\s*,\\s*(?<y2>\\d+)\\s*\\)\\s*"),

    // ارتقای همه گیاهان یک نوع (طبق بخش ارتقای داک Beghouled)
    UPGRADE_PLANT("\\s*upgrade\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),

    // نمایش خورشیدهای مخصوص Beghouled (جدا از خورشیدهای عادی بازی)
    SHOW_SUN_AMOUNT("\\s*show\\s+sun\\s+amount\\s*"),

    // دستورهای منطقی کمکی/دیباگ
    SHOW_PROGRESS("\\s*show\\s+progress\\s*"),
    SHOW_UPGRADES("\\s*show\\s+upgrades\\s*"),
    CHEAT_ADD_SUNS("\\s*cheat\\s+add\\s+-n\\s+(?<count>\\d+)\\s+suns\\s*"),
    CHEAT_ADD_MATCHES("\\s*cheat\\s+add\\s+-n\\s+(?<count>\\d+)\\s+matches\\s*"),

    // راهنما و خروج
    HELP("\\s*(?:help|show)\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    BeghouledCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}
