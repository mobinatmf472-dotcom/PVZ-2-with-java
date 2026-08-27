package com.workshop.net.payload;

import java.util.ArrayList;
import java.util.List;

/**
 * اسنپ‌شات کامل زمین مسابقه‌ی دونفره‌ی I, Zombie.
 * میزبانِ شبیه‌سازی (بازیکنِ گیاه‌ها) با نرخ ثابت (~۱۰ بار در ثانیه) می‌سازد و
 * برای حریف می‌فرستد تا هر دو طرف دقیقاً یک زمین بازی را ببینند.
 *
 * علاوه بر موجودیت‌ها، استیتِ انیمیشن (state)، افکت‌ها (کُندی/یخ/کره/هیپنوتیزم/زهر)،
 * زره‌ها و جانِ آنها، فلشِ ضربه، وضعیتِ درخشش و پرتابه‌ها (نخود/کره/...) هم سینک
 * می‌شوند تا ظاهرِ زمین برای هر دو بازیکن کاملاً یکسان باشد.
 *
 * جفت‌کردنِ موجودیت‌ها بین دو اسنپ‌شات با netId انجام می‌شود تا حتی وقتی دو زامبیِ
 * هم‌نوع در یک ردیف از هم رد می‌شوند، هویت (و انیمیشن) آنها قاطی نشود.
 */
public class GameSnapshot {
    public float remainingSeconds;      // تایمر مسابقه (هر دو طرف همین را نشان می‌دهند)
    public int zombieSun;               // خورشیدِ سمت زامبی
    public int plantSun;                // خورشیدِ سمت گیاه
    public boolean[] brains = new boolean[5]; // مغزهای خورده‌شده به ازای هر ردیف
    public List<PlantSnap> plants = new ArrayList<>();
    public List<ZombieSnap> zombies = new ArrayList<>();
    public List<ProjectileSnap> projectiles = new ArrayList<>();

    public GameSnapshot() {
    }

    public static class PlantSnap {
        public String type;   // PlantType.name()
        public int row;
        public int col;
        public int hp;
        public String state;  // PlantState.name() — برای پخشِ انیمیشنِ شلیک/ضربه‌خوردن سمتِ حریف

        public PlantSnap() {
        }
    }

    public static class ZombieSnap {
        public int netId;     // شناسه‌ی یکتای شبکه برای جفت‌کردنِ پایدار بین دو اسنپ‌شات
        public String type;   // ZombieType.name()
        public int row;
        public float x;       // موقعیتِ افقیِ پیوسته (حرکت نرم)
        public int hp;
        public int maxHp;     // firstHp سمتِ میزبان (تنظیمِ سختیِ دو کلاینت ممکن است فرق کند)
        public String state;  // ZombieState.name() — راه‌رفتن/خوردن/مردن/پرواز/قابلیتِ خاص
        public float speedX;  // سرعتِ افقیِ مؤثر (بعد از کُندی/یخ) — برای حرکتِ نرمِ بین اسنپ‌شات‌ها
        public boolean hit;   // فلشِ سفیدِ ضربه فعال است؟
        public boolean glowing;
        public List<String> armors = new ArrayList<>();   // ArmorType.name() به ترتیبِ مدل
        public List<Integer> armorsHp = new ArrayList<>();// جانِ هر زره (برای مراحلِ آسیب‌دیدگیِ زره)
        public List<String> effects = new ArrayList<>();  // نامِ ساده‌ی کلاسِ افکت: Chilled / ZombieFrozen / Butter / Hypnotized / Poisoned

        public ZombieSnap() {
        }
    }

    public static class ProjectileSnap {
        public int netId;     // شناسه‌ی یکتای شبکه برای جفت‌کردنِ پایدار
        public String kind;   // "PLANT" یا "ZOMBIE"
        public String type;   // نامِ enum نوعِ پرتابه (برای پرتابه‌ی عمومیِ زامبی ممکن است null باشد)
        public int row;
        public float x;
        public float y;
        public float speedX;  // برای حرکتِ نرمِ بین دو اسنپ‌شات (dead reckoning)
        public float speedY;
        public String state;  // ProjectileState.name() — FLYING یا IMPACT

        public ProjectileSnap() {
        }
    }
}
