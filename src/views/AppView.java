package views;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import services.LoginService;
import services.PlayerSessionService;

import java.util.Scanner;

public class AppView {
    public static void run() {
        PlayerSessionService sessionService = new PlayerSessionService();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                sessionService.persistCurrentPlayer();
            } catch (Exception ignored) {
            }
        }));

        LoginService loginService = new LoginService();
        String stayLoggedInUsername = loginService.getStayLoggedInPlayername();
        if (stayLoggedInUsername != null && !stayLoggedInUsername.isBlank()) {
            Player player = loginService.loadPlayer(stayLoggedInUsername);
            if (player != null) {
                GeneralApp.getInstance().setCurrentPlayer(player);
                controllers.menues.LoginMenuController.handleAutoLogin(player);
                GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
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

            if (!scanner.hasNextLine()) {
                sessionService.persistCurrentPlayer();
                return;
            }

            String input = scanner.nextLine().trim();
            view.handleCommand(input);
        }
    }
}
