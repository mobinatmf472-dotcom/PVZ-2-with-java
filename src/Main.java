import models.AdventureManager;
import views.AppView;

public class Main {
    public static void main(String[] args) {

        // شروع Adventure: فصل مصر باستان از اول باز است و مرحله ۱ آن ساخته می‌شود.
        // فصل‌های بعدی (Frozen Caves, Big Wave Beach, Dark Ages) با تمام کردن فصل قبلی باز می‌شوند.
        System.out.println(AdventureManager.getInstance().enterLevel(1));

        // دستورهای مربوط به فصل‌ها در منوی بازی:
        //   show chapters                    -> دیدن وضعیت فصل‌ها
        //   menu enter chapter -c <name>     -> تغییر adventure (مثلا: menu enter chapter -c Frozen Caves)
        //   enter level -l <n>               -> تغییر مرحله در فصل فعلی
        //   cheat complete level             -> ثبت برد مرحله فعلی و باز شدن مرحله/فصل بعد
        AppView.run();
    }
}
