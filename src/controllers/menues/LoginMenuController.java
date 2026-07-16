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

    // حالت قفل برای فرایند بازیابی رمز عبور
    private boolean isWaitingForPasswordReset = false;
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
            return "Error: Playername does not exist!";
        }

        int remainingDelay = loginService.getRemainingDelaySeconds(playername);
        if (remainingDelay > 0) {
            return "Error: Too many wrong password attempts. Please try again in " + remainingDelay + " seconds.";
        }

        if (!loginService.isPasswordCorrect(player, password)) {
            loginService.registerWrongPasswordAttempt(playername);
            int newDelay = loginService.getRemainingDelaySeconds(playername);
            return "Error: Password incorrect! You must wait " + newDelay + " seconds for the next try.";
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

        return "SUCCESS";
    }

    public static void handleAutoLogin(Player player) {
        loggedInPlayer = player;
    }

    public String handleForgotPasswordStep1(String playername) {
        Player player = loginService.loadPlayer(playername);
        if (player == null) return "Error: Playername does not exist!";

        int questionNum = player.getSecurityQuestionNumber();
        SecurityQuestion question = SecurityQuestion.getByNumber(questionNum);

        if (question == null) return "Error: This Player has not set a security question.";

        this.isWaitingForPasswordReset = true;
        this.resetPlayername = playername;

        return "SECURITY_QUESTION: " + question.getQuestionText();
    }

    public String handleForgotPasswordStep2(String answer, String newPassword, String newPasswordConfirm) {
        Player player = loginService.loadPlayer(this.resetPlayername);
        if (player == null) return "Error: Playername does not exist!";

        if (!player.getSecurityAnswer().equalsIgnoreCase(answer.trim())) {
            return "Error: Wrong answer to the security question.";
        }
        if (!newPassword.equals(newPasswordConfirm)) {
            return "Error: Password confirmation does not match.";
        }

        if(!authService.isPasswordLengthValid(newPassword)){
            return " new Password is to short!";
        }
        if(!authService.hasPasswordDigit(newPassword)){
            return "new password should have at least 1 digit.";
        }
        if(!authService.hasPasswordSpecialChar(newPassword)){
            return "new password should have at least 1 Special character.";
        }
        if(!authService.hasPasswordLowercase(newPassword)){
            return " new Password should have at least 1 small letter.";
        }
        if(!authService.hasPasswordUppercase(newPassword)){
            return "new Password should have at least 1 capital character";
        }


        String newHash = SecurityUtils.hashPassword(newPassword);
        player.setPasswordHash(newHash);
        loginService.updatePlayerFile(player);

        this.isWaitingForPasswordReset = false;
        this.resetPlayername = "";

        return "SUCCESS: Password changed successfully!";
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
        return "password resetting canceled.";
    }

    @Override
    public String exit() {
        this.isWaitingForPasswordReset = false;
        return exitTo(MenuMode.AUTH_MENU);
    }
}
