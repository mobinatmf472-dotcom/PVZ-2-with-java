package service.menus;

public class AuthService {
    public boolean isEmailValid(String email) { /* منطق رگکس داک برای ایمیل */ return true; }
    public boolean isPasswordStrong(String password) { /* منطق بررسی ۸ کاراکتر و نمادها */ return true; }
    public String hashSHA256(String password) { /* الگوریتم 256-SHA بخش امتیازی */ return ""; }
    public void saveUserToFile(String username, String hashedPassword) { /* ذخیره در فایل خارجی */ }
}
