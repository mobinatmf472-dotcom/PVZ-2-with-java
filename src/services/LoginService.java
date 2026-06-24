package services;
import com.google.gson.Gson;
import models.User;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LoginService {

    private final Gson gson;
    private static final String USERS_DIRECTORY = "users/";

    // مپ برای ذخیره تعداد خطاهای متوالی هر کاربر در حافظه (برای سیستم تاخیر)
    private final Map<String, Integer> wrongPasswordCountMap;
    // مپ برای ذخیره زمان دقیقِ آخرین تلاش ناموفق کاربر (Timestamp به میلی‌ثانیه)
    private final Map<String, Long> lastWrongPasswordTimeMap;

    public LoginService() {
        this.gson = new Gson();
        this.wrongPasswordCountMap = new HashMap<>();
        this.lastWrongPasswordTimeMap = new HashMap<>();

        // اطمینان از وجود پوشه کاربران
        File directory = new File(USERS_DIRECTORY);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    /**
     * ۱. لود کردن آبجکت یوزر از روی فایل JSON
     * اگر کاربر وجود نداشته باشد، نال برمی‌گرداند.
     */
    public User loadUser(String username) {
        File file = new File(USERS_DIRECTORY + username + ".json");
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, User.class);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * ۲. بررسی مطابقت پسورد ورودی با هش ذخیره شده
     */
    public boolean isPasswordCorrect(User user, String rawPassword) {
        if (user == null || rawPassword == null) return false;
        String hashedInput = SecurityUtils.hashPassword(rawPassword);
        return user.getPasswordHash().equals(hashedInput);
    }

    /**
     * ۳. محاسبه زمان باقی‌مانده از تاخیر امنیتی (به ثانیه)
     * اگر کاربر مجاز به تلاش باشد، مقدار 0 برمی‌گرداند.
     */
    public int getRemainingDelaySeconds(String username) {
        if (!wrongPasswordCountMap.containsKey(username) || !lastWrongPasswordTimeMap.containsKey(username)) {
            return 0;
        }

        int wrongAttempts = wrongPasswordCountMap.get(username);
        long lastAttemptTime = lastWrongPasswordTimeMap.get(username);

        // فرمول داکیومنت  برای تاخیر: ۵ ثانیه به ازای هر بار اشتباه (مثلاً ۵ * تعداد خطا)
        long delayInMillis = wrongAttempts * 5000L;
        long currentTime = System.currentTimeMillis();
        long timePassed = currentTime - lastAttemptTime;

        if (timePassed < delayInMillis) {
            // محاسبه ثانیه‌های باقی‌مانده
            return (int) ((delayInMillis - timePassed) / 1000);
        }

        return 0; // زمان تاخیر تمام شده است
    }

    /**
     * ۴. ثبت یک تلاش ناموفق برای رمز عبور (بالا بردن شمارنده و سِت کردن زمان)
     */
    public void registerWrongPasswordAttempt(String username) {
        int currentAttempts = wrongPasswordCountMap.getOrDefault(username, 0) + 1;
        wrongPasswordCountMap.put(username, currentAttempts);
        lastWrongPasswordTimeMap.put(username, System.currentTimeMillis());
    }

    /**
     * ۵. ریست کردن شمارنده‌ی خطاهای کاربر (پس از لاگین موفقیت‌آمیز)
     */
    public void resetWrongPasswordAttempts(String username) {
        wrongPasswordCountMap.remove(username);
        lastWrongPasswordTimeMap.remove(username);
    }

    /**
     * ۶. به‌روزرسانی فایل JSON (مثلاً پس از تغییر رمز در بخش فراموشی رمز عبور)
     */
    public void updateUserFile(User user) {
        if (user == null) return;
        File file = new File(USERS_DIRECTORY + user.getUsername() + ".json");
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(user, writer);
        } catch (IOException e) {
            throw new RuntimeException("Error updating user JSON file", e);
        }
    }
}
