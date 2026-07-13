//package services;
//
//import com.google.gson.Gson;
//import models.User;
//import java.io.*;
//import java.util.HashMap;
//import java.util.Map;
//
//public class LoginService {
//
//    private final Gson gson;
//    private static final String USERS_DIRECTORY = "users/";
//    // فایل متنی کوچکی که روی هارد دیسک نام کاربر آنلاینِ ماندگار را ذخیره می‌کند
//    private static final String STAY_LOGGED_IN_FILE = "users/stay_logged_in.txt";
//
//    // مپ‌ها برای سیستم تاخیر امنیتی (موقتی در حافظه رم)
//    private final Map<String, Integer> wrongPasswordCountMap;
//    private final Map<String, Long> lastWrongPasswordTimeMap;
//
//    public LoginService() {
//        this.gson = new Gson();
//        this.wrongPasswordCountMap = new HashMap<>();
//        this.lastWrongPasswordTimeMap = new HashMap<>();
//
//        // ساخت پوشه دیتابیس در صورت عدم وجود
//        File directory = new File(USERS_DIRECTORY);
//        if (!directory.exists()) {
//            directory.mkdirs();
//        }
//    }
//
//    // =================================================================
//    // بخش اول: مدیریت فایل وضعیت لاگین ماندگار (Stay Logged In) روی هارد
//    // =================================================================
//
//    /**
//     * نوشتن نام کاربری روی هارد دیسک در صورت فعال بودن تیک ماندگاری
//     */
//    public void saveStayLoggedIn(String username) {
//        try (FileWriter writer = new FileWriter(STAY_LOGGED_IN_FILE)) {
//            writer.write(username);
//        } catch (IOException e) {
//            System.out.println("Error saving stay-logged-in status: " + e.getMessage());
//        }
//    }
//
//    /**
//     * پاک کردن فایل وضعیت ماندگاری از روی هارد (هنگام لوگ‌اوت یا تغییر وضعیت)
//     */
//    public void clearStayLoggedIn() {
//        File file = new File(STAY_LOGGED_IN_FILE);
//        if (file.exists()) {
//            file.delete();
//        }
//    }
//
//    /**
//     * خواندن نام کاربری ماندگار از روی هارد در بدو ورود به برنامه (متد Main)
//     */
//    public String getStayLoggedInUsername() {
//        File file = new File(STAY_LOGGED_IN_FILE);
//        if (!file.exists()) {
//            return null; // هیچ کس تیک ماندگاری را نزده است
//        }
//
//        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
//            String username = reader.readLine();
//            return (username != null) ? username.trim() : null;
//        } catch (IOException e) {
//            return null;
//        }
//    }
//
//    // =================================================================
//    // بخش دوم: عملیات‌های عمومی لود و بررسی کاربر
//    // =================================================================
//
//    /**
//     * لود کردن کامل آبجکت یوزر از فایل JSON اختصاصی‌اش
//     */
//    public User loadUser(String username) {
//        File file = new File(USERS_DIRECTORY + username + ".json");
//        if (!file.exists()) {
//            return null;
//        }
//
//        try (FileReader reader = new FileReader(file)) {
//            return gson.fromJson(reader, User.class);
//        } catch (IOException e) {
//            return null;
//        }
//    }
//
//    /**
//     * سنجش صحت پسورد ورودی با هش دیتابیس
//     */
//    public boolean isPasswordCorrect(User user, String rawPassword) {
//        if (user == null || rawPassword == null) return false;
//        String hashedInput = SecurityUtils.hashPassword(rawPassword);
//        return user.getPasswordHash().equals(hashedInput);
//    }
//
//    /**
//     * بازنویسی و آپدیت فایل JSON کاربر (برای بخش فراموشی رمز عبور)
//     */
//    public void updateUserFile(User user) {
//        if (user == null) return;
//        File file = new File(USERS_DIRECTORY + user.getUsername() + ".json");
//        try (FileWriter writer = new FileWriter(file)) {
//            gson.toJson(user, writer);
//        } catch (IOException e) {
//            throw new RuntimeException("Error updating user JSON file", e);
//        }
//    }
//
//    // =================================================================
//    // بخش سوم: سیستم تاخیر امنیتی (Security Delay)
//    // =================================================================
//
//    public int getRemainingDelaySeconds(String username) {
//        if (!wrongPasswordCountMap.containsKey(username) || !lastWrongPasswordTimeMap.containsKey(username)) {
//            return 0;
//        }
//
//        int wrongAttempts = wrongPasswordCountMap.get(username);
//        long lastAttemptTime = lastWrongPasswordTimeMap.get(username);
//
//        long delayInMillis = wrongAttempts * 5000L; // ۵ ثانیه به ازای هر بار اشتباه
//        long currentTime = System.currentTimeMillis();
//        long timePassed = currentTime - lastAttemptTime;
//
//        if (timePassed < delayInMillis) {
//            return (int) ((delayInMillis - timePassed) / 1000);
//        }
//
//        return 0;
//    }
//
//    public void registerWrongPasswordAttempt(String username) {
//        int currentAttempts = wrongPasswordCountMap.getOrDefault(username, 0) + 1;
//        wrongPasswordCountMap.put(username, currentAttempts);
//        lastWrongPasswordTimeMap.put(username, System.currentTimeMillis());
//    }
//
//    public void resetWrongPasswordAttempts(String username) {
//        wrongPasswordCountMap.remove(username);
//        lastWrongPasswordTimeMap.remove(username);
//    }
//}
