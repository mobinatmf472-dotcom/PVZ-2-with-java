package controller.menus;

import service.menus.ProfileService;

public class ProfileMenuController {

    private ProfileService profileService;

    public ProfileMenuController(ProfileService profileService) {
        this.profileService = profileService;
    }

    public String changeUsername(String newUsername) {
        // چک کردن اینکه با نام کاربری فعلی یکی نباشه (طبق داک)
        boolean success = profileService.updateUsername(newUsername);
        return success ? "Username updated successfully." : "Error: Username already exists!";
    }

    public String changeNickname(String newNickname) {
        boolean success = profileService.updateNickname(newNickname);
        return success ? "Nickname updated successfully." : "Error: Same as current nickname!";
    }

    public String changeEmail(String newEmail) {
        boolean success = profileService.updateEmail(newEmail);
        return success ? "Email updated successfully." : "Error: Invalid email format or same as current!";
    }

    public String changePassword(String oldPassword, String newPassword) {
        // بررسی ضعیف نبودن رمز و یکسان نبودن با رمز قبلی طبق داک
        return profileService.updatePassword(oldPassword, newPassword);
    }

    public String getUserInfoString() {
        // گرفتن آمار کاربر از سرویس و فرمت کردن آن برای چاپ در ویو
        return profileService.fetchUserStats();
    }
}
