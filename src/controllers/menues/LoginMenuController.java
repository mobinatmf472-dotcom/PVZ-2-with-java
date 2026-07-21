package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.enums.SecurityQuestion;
import models.enums.messages.LoginMenuMessages;
import services.AuthService;
import services.LoginService;
import services.PlayerSessionService;
import services.SecurityUtils;

public class LoginMenuController extends Menu {

    private final LoginService loginService;
    private static Player loggedInPlayer;
      AuthService authService= new AuthService();

    private boolean isWaitingForPasswordReset = false; // a waiting state for resetting the password
    private String resetPlayername = "";

    public LoginMenuController() {
        this.loginService = new LoginService();
    }

    public boolean isWaitingForPasswordReset() {
        return this.isWaitingForPasswordReset;
    }

    public String handleLogin(String playername, String password, boolean stayLoggedIn) {
        Player player = loginService.loadPlayer(playername);
        if (player == null) {
            return LoginMenuMessages.PLAYER_NOT_FOUND.getFormatted();
        }

        int remainingDelay = loginService.getRemainingDelaySeconds(playername);
        if (remainingDelay > 0) {
            return LoginMenuMessages.TOO_MANY_ATTEMPTS.getFormatted(remainingDelay);
        }

        if (!loginService.isPasswordCorrect(player, password)) {
            loginService.registerWrongPasswordAttempt(playername);
            int newDelay = loginService.getRemainingDelaySeconds(playername);
            return LoginMenuMessages.WRONG_PASSWORD_WAIT.getFormatted(newDelay);
        }

        loginService.resetWrongPasswordAttempts(playername);
        player = new PlayerSessionService().login(playername);
        loggedInPlayer = player;
        GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
        if (stayLoggedIn) {
            loginService.saveStayLoggedIn(playername);
        } else {
            loginService.clearStayLoggedIn();
        }

        return LoginMenuMessages.SUCCESS.getFormatted();
    }

    public static void handleAutoLogin(Player player) {
        loggedInPlayer = player;
    }

    public String handleForgotPasswordStep1(String playername) {
        Player player = loginService.loadPlayer(playername);
        if (player == null) return LoginMenuMessages.PLAYER_NOT_FOUND.getFormatted();

        int questionNum = player.getSecurityQuestionNumber();
        SecurityQuestion question = SecurityQuestion.getByNumber(questionNum);

        if (question == null) return LoginMenuMessages.NO_SECURITY_QUESTION.getFormatted();

        this.isWaitingForPasswordReset = true;
        this.resetPlayername = playername;

        return LoginMenuMessages.SECURITY_QUESTION_PREFIX.getFormatted(question.getQuestionText());
    }

    public String handleForgotPasswordStep2(String answer, String newPassword, String newPasswordConfirm) {
        Player player = loginService.loadPlayer(this.resetPlayername);
        if (player == null) return LoginMenuMessages.PLAYER_NOT_FOUND.getFormatted();

        if (!player.getSecurityAnswer().equalsIgnoreCase(answer.trim())) {
            return LoginMenuMessages.WRONG_SECURITY_ANSWER.getFormatted();
        }
        if (!newPassword.equals(newPasswordConfirm)) {
            return LoginMenuMessages.PASSWORD_CONFIRM_MISMATCH.getFormatted();
        }

        if(!authService.isPasswordLengthValid(newPassword)){
            return LoginMenuMessages.PASSWORD_TOO_SHORT.getFormatted();
        }
        if(!authService.hasPasswordDigit(newPassword)){
            return LoginMenuMessages.PASSWORD_NEEDS_DIGIT.getFormatted();
        }
        if(!authService.hasPasswordSpecialChar(newPassword)){
            return LoginMenuMessages.PASSWORD_NEEDS_SPECIAL.getFormatted();
        }
        if(!authService.hasPasswordLowercase(newPassword)){
            return LoginMenuMessages.PASSWORD_NEEDS_LOWERCASE.getFormatted();
        }
        if(!authService.hasPasswordUppercase(newPassword)){
            return LoginMenuMessages.PASSWORD_NEEDS_UPPERCASE.getFormatted();
        }


        String newHash = SecurityUtils.hashPassword(newPassword);
        player.setPasswordHash(newHash);
        loginService.updatePlayerFile(player);

        this.isWaitingForPasswordReset = false;
        this.resetPlayername = "";

        return LoginMenuMessages.PASSWORD_CHANGED.getFormatted();
    }

    public static Player getLoggedInPlayer() {
        return loggedInPlayer;
    }

    public static void logout() {
        new PlayerSessionService().saveAndLogout();
        loggedInPlayer = null;
        new LoginService().clearStayLoggedIn();
    }

    public String enterRegisterMenu() {
        GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
        return LoginMenuMessages.NAVIGATE_TO_REGISTER.getFormatted();
    }

    public String cancelResetPassword(){
        this.isWaitingForPasswordReset = false;
        return LoginMenuMessages.RESET_CANCELED.getFormatted();
    }

    @Override
    public String exit() {
        this.isWaitingForPasswordReset = false;
        return exitTo(MenuMode.AUTH_MENU);
    }
}
