package com.workshop.views;

import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;

import java.util.Scanner;

public class AppView {
    public static void run() {
        LoginService loginService = new LoginService();
        String stayLoggedInUsername = loginService.getStayLoggedInPlayername();

        if (stayLoggedInUsername != null && !stayLoggedInUsername.isBlank()) {
            Player player = new PlayerSessionService()
                    .login(stayLoggedInUsername);// حتما باید از این لودش کنیم ک جیسون و همه چی اوکی لود بشه
            if (player != null) {
                LoginMenuController.handleAutoLogin(player);
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.MAIN_MENU);
                System.out.println("Auto logged in as " + player.getUsername());
            } else {
                loginService.clearStayLoggedIn();
            }
        }
        Scanner scanner = new Scanner(System.in);
        com.workshop.models.enums.MenuMode previousMenu = null;

        while (true) {
//            com.workshop.models.enums.MenuMode currentMenu = GeneralApp.getCurrentMenu();
//            MenuView view = currentMenu.getMenuInstance();
//            if (currentMenu != previousMenu) { // show the menu.show when just entered
//                view.show();
//                previousMenu = currentMenu;
//            }

            String input = scanner.nextLine().trim();
//            view.handleCommand(input);
        }
    }
}
