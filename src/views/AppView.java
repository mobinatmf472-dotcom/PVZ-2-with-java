package views;

import models.GeneralApp;

import java.util.Scanner;

public class AppView {
    public static void run() {
        System.out.println("run is calling!");
        Scanner scanner = new Scanner(System.in);
        while(true){
            MenuView view= GeneralApp.getCurrentPlayer().getRamApp().getCurrMenu().getMenuInstance();
            String string = scanner.nextLine().trim();
            view.handleCommand(string);
        }
    }
}
