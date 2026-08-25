package com.workshop.net.payload;

import java.util.ArrayList;
import java.util.List;

/**
 * اسنپ‌شات کامل زمین مسابقه‌ی دونفره‌ی I, Zombie.
 * میزبانِ شبیه‌سازی (بازیکنِ گیاه‌ها) با نرخ ثابت (~۱۰ بار در ثانیه) می‌سازد و
 * برای حریف می‌فرستد تا هر دو طرف دقیقاً یک زمین بازی را ببینند.
 *
 * نکته‌ی فاز بعدی (گرافیک): تیرها و وضعیتِ دقیق انیمیشن زامبی‌ها را هم می‌توان
 * به همین ساختار اضافه کرد.
 */
public class GameSnapshot {
    public float remainingSeconds;      // تایمر مسابقه (هر دو طرف همین را نشان می‌دهند)
    public int zombieSun;               // خورشیدِ سمت زامبی
    public int plantSun;                // خورشیدِ سمت گیاه
    public boolean[] brains = new boolean[5]; // مغزهای خورده‌شده به ازای هر ردیف
    public List<PlantSnap> plants = new ArrayList<>();
    public List<ZombieSnap> zombies = new ArrayList<>();

    public GameSnapshot() {
    }

    public static class PlantSnap {
        public String type; // PlantType.name()
        public int row;
        public int col;
        public int hp;

        public PlantSnap() {
        }
    }

    public static class ZombieSnap {
        public String type; // ZombieType.name()
        public int row;
        public float x;     // موقعیت افقی پیوسته (حرکت نرم)
        public int hp;

        public ZombieSnap() {
        }
    }
}
