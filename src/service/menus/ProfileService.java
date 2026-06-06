package service.menus;

public class ProfileService {
    // این متدها در لایه‌ی دیتا یا فایل، اطلاعات کاربر رو آپدیت می‌کنن
    public boolean updateUsername(String username) { return true; }
    public boolean updateNickname(String nickname) { return true; }
    public boolean updateEmail(String email) { return true; }
    public String updatePassword(String oldPass, String newPass) { return "Success or Specific Error"; }

    public String fetchUserStats() {
        // برگرداندن نام کاربری، نام مستعار، تعداد بازی‌ها، سکه، الماس، تعداد مراحل طی شده و بیشترین میوپوینت
        return "User Stats Data...";
    }
}
