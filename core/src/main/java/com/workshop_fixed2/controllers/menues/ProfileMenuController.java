package com.workshop.controllers.menues;

import com.workshop.models.enums.MenuMode;
import com.workshop.services.ProfileService;

public class ProfileMenuController extends Menu {

    private final ProfileService profileService;

    public ProfileMenuController() {
        this(new ProfileService());
    }

    public ProfileMenuController(ProfileService profileService) {
        this.profileService = profileService;
    }

    public String changeUsername(String newUsername) {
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
        return profileService.updatePassword(oldPassword, newPassword);
    }

    public String getUserInfoString() {
        return profileService.fetchUserStats();
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
