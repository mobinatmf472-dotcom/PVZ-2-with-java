package views;

import controllers.menues.LoginMenuController;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import services.LoginService;
import services.PlayerSessionService;

import java.util.Scanner;

public class AppView {
    public static void run() {
        LoginService loginService = new LoginService();
        String stayLoggedInUsername = loginService.getStayLoggedInPlayername();

        if (stayLoggedInUsername != null && !stayLoggedInUsername.isBlank()) {
            Player player = new PlayerSessionService().login(stayLoggedInUsername);// حتما باید از این لودش کنیم ک جیسون و همه چی اوکی لود بشه
            if (player != null) {
                LoginMenuController.handleAutoLogin(player);
                GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
                System.out.println("Auto logged in as " + player.getUsername());
            } else {
                loginService.clearStayLoggedIn();
            }
        }
        Scanner scanner = new Scanner(System.in);
        models.enums.MenuMode previousMenu = null;

        while (true) {
            models.enums.MenuMode currentMenu = GeneralApp.getCurrentMenu();
            MenuView view = currentMenu.getMenuInstance();

            // اگه منو تغییر کرده بود، پیام خوش‌آمد/راهنما رو چاپ کن
            if (currentMenu != previousMenu) {
                view.show();
                previousMenu = currentMenu;
            }

            String input = scanner.nextLine().trim();
            view.handleCommand(input);
        }
    }
}
