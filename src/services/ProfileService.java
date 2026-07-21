package services;

import dataBase.UserLoader;
import models.GeneralApp;
import models.Player;

import java.io.File;
import models.enums.messages.ProfileMenuMessages;

public class ProfileService {

    private final AuthService authService = new AuthService();
    private final PlayerSessionService playerSessionService = new PlayerSessionService();
    private final UserLoader userLoader = new UserLoader();

    private Player getCurrentPlayer() {
        return GeneralApp.getCurrentPlayer();
    }

    /**
     * تغییر username باید هم در آبجکت RAM اعمال شود و هم در فایل JSON بازیکن.
     * چون اسم فایل بازیکن بر اساس username است، بعد از ذخیره با username جدید،
     * فایل JSON قدیمی حذف می‌شود تا دو کاربر تکراری باقی نماند.
     */
    public boolean updateUsername(String username) {
        Player player = getCurrentPlayer();
        if (player == null) return false;
        if (username == null) return false;

        String newUsername = username.trim();
        String oldUsername = player.getUsername();

        if (!authService.isUsernameValid(newUsername)) return false;
        if (oldUsername != null && oldUsername.equals(newUsername)) return false;
        if (authService.isUsernameTaken(newUsername)) return false;

        player.setUsername(newUsername);
        playerSessionService.persistCurrentPlayer();

        deleteOldPlayerJsonIfRenamed(oldUsername, newUsername);
        return true;
    }

    public boolean updateNickname(String nickname) {
        Player player = getCurrentPlayer();
        if (player == null) return false;
        if (nickname == null) return false;

        String newNickname = nickname.trim();
        String oldNickname = player.getNickname();

        if (!authService.isNicknameValid(newNickname)) return false;
        if (oldNickname != null && oldNickname.equals(newNickname)) return false;

        player.setNickname(newNickname);
        playerSessionService.persistCurrentPlayer();
        return true;
    }

    public boolean updateEmail(String email) {
        Player player = getCurrentPlayer();
        if (player == null) return false;
        if (email == null) return false;

        String newEmail = email.trim();
        String oldEmail = player.getEmail();

        if (!authService.isEmailValid(newEmail)) return false;
        if (oldEmail != null && oldEmail.equalsIgnoreCase(newEmail)) return false;

        player.setEmail(newEmail);
        playerSessionService.persistCurrentPlayer();
        return true;
    }

    public String updatePassword(String oldPass, String newPass) {
        Player player = getCurrentPlayer();
        if (player == null) return ProfileMenuMessages.NO_LOGGED_IN_PLAYER.getFormatted();

        if (oldPass == null || newPass == null) {
            return ProfileMenuMessages.EMPTY_PASSWORD.getFormatted();
        }

        String oldHash = SecurityUtils.hashPassword(oldPass);
        if (!oldHash.equals(player.getPasswordHash())) {
            return ProfileMenuMessages.OLD_PASSWORD_INCORRECT.getFormatted();
        }

        if (oldPass.equals(newPass)) {
            return ProfileMenuMessages.SAME_AS_OLD_PASSWORD.getFormatted();
        }

        String passwordValidationError = getPasswordValidationError(newPass);
        if (passwordValidationError != null) {
            return passwordValidationError;
        }

        player.setPasswordHash(SecurityUtils.hashPassword(newPass));
        playerSessionService.persistCurrentPlayer();
        return ProfileMenuMessages.PASSWORD_UPDATED.getFormatted();
    }

    public String fetchUserStats() {
        Player player = getCurrentPlayer();
        if (player == null) return ProfileMenuMessages.NO_PLAYER.getFormatted();

        StringBuilder sb = new StringBuilder();
        sb.append("Username: ").append(nullToDash(player.getUsername())).append("\n");
        sb.append("Nickname: ").append(nullToDash(player.getNickname())).append("\n");
        sb.append("Email: ").append(nullToDash(player.getEmail())).append("\n");
        sb.append("Gender: ").append(nullToDash(player.getGender())).append("\n");
        sb.append("Coins: ").append(player.getCoins()).append("\n");
        sb.append("Diamonds: ").append(player.getDiamonds()).append("\n");
        sb.append("Pots: ").append(player.getPots()).append("\n");
        sb.append("Plant Foods: ").append(player.getFoodEffectsHave()).append("\n");
        sb.append("Games Played: ").append(player.getGamesPlayed()).append("\n");
        sb.append("Levels Passed: ").append(player.getLevelsPassed()).append("\n");
        sb.append("Highest Mewpoint: ").append(player.getHighestMewpoint()).append("\n");
        sb.append("Opened Plants: ").append(player.getOpenedPlants().size()).append("\n");
        sb.append("Opened Zombies: ").append(player.getOpenedZombies().size()).append("\n");
        sb.append("Seed Packets: ").append(player.getSeedPackets().size());
        return sb.toString();
    }

    private String getPasswordValidationError(String password) {
        if (!authService.isPasswordLengthValid(password)) {
            return ProfileMenuMessages.PASSWORD_RULE_LENGTH.getFormatted();
        }
        if (!authService.hasPasswordLowercase(password)) {
            return ProfileMenuMessages.PASSWORD_RULE_LOWERCASE.getFormatted();
        }
        if (!authService.hasPasswordUppercase(password)) {
            return ProfileMenuMessages.PASSWORD_RULE_UPPERCASE.getFormatted();
        }
        if (!authService.hasPasswordDigit(password)) {
            return ProfileMenuMessages.PASSWORD_RULE_DIGIT.getFormatted();
        }
        if (!authService.hasPasswordSpecialChar(password)) {
            return ProfileMenuMessages.PASSWORD_RULE_SPECIAL.getFormatted();
        }
        return null;
    }

    private void deleteOldPlayerJsonIfRenamed(String oldUsername, String newUsername) {
        if (oldUsername == null || oldUsername.equals(newUsername)) return;

        File oldFile = userLoader.getPlayerFile(oldUsername);
        File newFile = userLoader.getPlayerFile(newUsername);

        if (oldFile.exists() && !oldFile.equals(newFile)) {
            oldFile.delete();
        }
    }

    private String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
