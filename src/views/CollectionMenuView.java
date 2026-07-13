package views;

import controllers.menues.CollectionMenuController;
import models.GeneralApp;

public class CollectionMenuView implements MenuView {
    private CollectionMenuController controller;

    public CollectionMenuView() {
        this.controller = new CollectionMenuController();
    }

    @Override
    public void show() {
        System.out.println("--- Collection Menu ---");
        System.out.println("Owned Plants: " + controller.getOwnedPlants());
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        // نمایش لیست گیاهان کسب شده
        if (command.equalsIgnoreCase("menu collection show-plants")) {
            System.out.println(controller.getOwnedPlants());
        }

        // نمایش لیست تمام گیاهان تعریف شده در بازی
        else if (command.equalsIgnoreCase("menu collection show-all-plants")) {
            System.out.println(controller.getAllGamePlants());
        }

        // نمایش لیست زامبی‌های مشاهده‌شده
        else if (command.equalsIgnoreCase("menu collection show-zombies")) {
            System.out.println(controller.getSeenZombies());
        }

        // نمایش لیست تمام زامبی‌های تعریف شده در بازی
        else if (command.equalsIgnoreCase("menu collection show-all-zombies")) {
            System.out.println(controller.getAllGameZombies());
        }

        // نمایش مشخصات یک گیاه
        else if (command.startsWith("menu collection show-plant -p ")) {
            String plantName = command.substring("menu collection show-plant -p ".length()).trim();
            System.out.println(controller.getPlantDetails(plantName));
        }

        // نمایش مشخصات یک زامبی
        else if (command.startsWith("menu collection show-zombie -z ")) {
            String zombieName = command.substring("menu collection show-zombie -z ".length()).trim();
            System.out.println(controller.getZombieDetails(zombieName));
        }

        // ارتقای گیاه
        else if (command.startsWith("menu collection upgrade-plant -p ")) {
            String plantName = command.substring("menu collection upgrade-plant -p ".length()).trim();
            System.out.println(controller.upgradePlant(plantName));
        }

        // خرید گیاه
        else if (command.startsWith("menu collection purchase-plant -p ")) {
            String plantName = command.substring("menu collection purchase-plant -p ".length()).trim();
            System.out.println(controller.purchasePlant(plantName));
        }

        // خروج از منو (این مورد برای هندلینگ داخلی خودت است)
        else if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("menu exit")) {
            controller.exit();
        }

        else {
            System.out.println("Invalid command in Collection.");
        }
    }
}