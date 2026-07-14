package models.enums;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum LoginMenuCommands {
    // دستور لاگین با فلگ‌های نام کاربری و پسورد
// ادیت دستور لاگین در کلاس LoginMenuCommands
    LOGIN("^login\\s+-u\\s+(\\S+)\\s+-p\\s+(\\S+)(?:\\s+(--stay-logged-in|-stay-logged-in))?$"),
    // دستور فراموشی رمز عبور (طبق داکیومنت شریف برای بازیابی رمز با سوال امنیتی)
    FORGOT_PASSWORD("^(?:forgot\\s+my\\s+password|forget\\s+password)\\s+-u\\s+(\\S+)(?:\\s+-e\\s+\\S+)?$"),

    // دستور بازگشت به منوی ثبت نام اولیه
    ENTER_REGISTER_MENU("^(?:enter\\s+register\\s+menu|menu\\s+enter\\s+register)$"),
    SHOW_CURRENT("^menu\\s+show\\s+current$"),

    // دستور خروج کلی از برنامه
    EXIT("^(?:exit|menu\\s+exit)$");

    private final String regex;

    LoginMenuCommands(String regex) {
        this.regex = regex;
    }

    // متد غیراستاتیک مچر برای تفکیک گروپ‌ها
    public Matcher getMatcher(String input) {
        return Pattern.compile(this.regex).matcher(input);
    }
}
