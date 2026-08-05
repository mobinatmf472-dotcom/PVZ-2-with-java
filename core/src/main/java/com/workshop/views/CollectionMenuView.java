package com.workshop.views;

import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.enums.commands.CollectionMenuCommands;
import com.workshop.models.enums.messages.CollectionMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class CollectionMenuView implements views.MenuView {

    private final CollectionMenuController controller = new CollectionMenuController();

    @Override
    public void show() {
        System.out.println(CollectionMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (CollectionMenuCommands.SHOW_PLANTS.matches(input)) {
            System.out.println(controller.getOwnedPlants());
        }
        else if (CollectionMenuCommands.SHOW_ALL_PLANTS.matches(input)) {
            System.out.println(controller.getAllGamePlants());
        }
        else if (CollectionMenuCommands.SHOW_ZOMBIES.matches(input)) {
            System.out.println(controller.getSeenZombies());
        }
        else if (CollectionMenuCommands.SHOW_ALL_ZOMBIES.matches(input)) {
            System.out.println(controller.getAllGameZombies());
        }
        else if (CollectionMenuCommands.SHOW_PLANT.matches(input)) {
            System.out.println(controller.getPlantDetails(CollectionMenuCommands.SHOW_PLANT.getGroup(input, "plant")));
        }
        else if (CollectionMenuCommands.SHOW_ZOMBIE.matches(input)) {
            System.out
                    .println(controller.getZombieDetails(CollectionMenuCommands.SHOW_ZOMBIE.getGroup(input, "zombie")));
        }
        else if (CollectionMenuCommands.UPGRADE_PLANT.matches(input)) {
            System.out.println(controller.upgradePlant(CollectionMenuCommands.UPGRADE_PLANT.getGroup(input, "plant")));
        }
        else if (CollectionMenuCommands.PURCHASE_PLANT.matches(input)) {
            System.out
                    .println(controller.purchasePlant(CollectionMenuCommands.PURCHASE_PLANT.getGroup(input, "plant")));
        }
        else if (CollectionMenuCommands.CHEAT_UNLOCK_ALL_PLANTS.matches(input)) {
            System.out.println(controller.unlockAllPlantsCheat());
        }
        else if (CollectionMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (CollectionMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (CollectionMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
