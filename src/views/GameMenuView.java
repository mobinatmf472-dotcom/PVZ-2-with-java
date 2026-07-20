package views;

import controllers.menues.GameController;
import models.enums.commands.GameMenuCommands;
import models.enums.messages.GameMenuMessages;
import models.enums.messages.MenuMessages;
import java.util.Scanner;

public class GameMenuView implements MenuView {

    private GameController controller = new GameController();

    @Override
    public void handleCommand(String input) {

        if (GameMenuCommands.ADVANCE_TIME.matches(input)) {
            System.out.println(controller.advanceTime(input));
        }
        else if (GameMenuCommands.COLLECT_SUN.matches(input)) {
            System.out.println(controller.collectSun(input));
        }
        else if (GameMenuCommands.SHOW_SUN_AMOUNT.matches(input)) {
            System.out.println("Current Sun Amount: " + controller.ShowSunAmount());
        }
        else if (GameMenuCommands.CHEAT_ADD_SUN.matches(input)) {
            System.out.println(controller.cheatAddSun(input));
        }
        else if (GameMenuCommands.RELEASE_NUKE.matches(input)) {
            controller.releaseNuke();
            System.out.println("Nuke released! All zombies on the board have been destroyed.");
        }
        else if (GameMenuCommands.ZOMBIES_INFO.matches(input)) {
            System.out.println(controller.zombiesInfo());
        }
        else if (GameMenuCommands.CHEAT_SPAWN_ZOMBIE.matches(input)) {
            System.out.println(controller.cheatSpawnZombie(input));
        }
        else if (GameMenuCommands.PLANT_PLANT.matches(input)) {
            System.out.println(controller.plantPlant(input));
        }
        else if (GameMenuCommands.PLUCK_PLANT.matches(input)) {
            System.out.println(controller.pluckPlant(input));
        }
        else if (GameMenuCommands.CHEAT_REMOVE_COOLDOWN.matches(input)) {
            System.out.println(controller.cheatRemoveCooldown());
        }
        else if (GameMenuCommands.FEED_PLANT.matches(input)) {
            System.out.println(controller.feedPlant(input));
        }
        else if (GameMenuCommands.CHEAT_ADD_PLANT_FOOD.matches(input)) {
            System.out.println(controller.cheatAddPlantFood());
        }
        else if (GameMenuCommands.CHEAT_SHOW_PLANT_FOOD.matches(input)) {
            System.out.println(controller.cheatShowPlantFood());
        }
        else if (GameMenuCommands.SHOW_CHAPTERS.matches(input)) {
            System.out.println(controller.showChapters());
        }
        else if (GameMenuCommands.ENTER_CHAPTER.matches(input)) {
            System.out.println(controller.enterChapter(input));
        }
        else if (GameMenuCommands.ENTER_LEVEL.matches(input)) {
            System.out.println(controller.enterLevel(input));
        }
        else if (GameMenuCommands.CHEAT_COMPLETE_LEVEL.matches(input)) {
            System.out.println(controller.completeLevelCheat());
        }
        else if (GameMenuCommands.SAVE_GAME.matches(input)) {
            System.out.println(controller.saveGame());
        }
        else if (GameMenuCommands.EXIT_GAME.matches(input)) {
            System.out.println(controller.exitGameMenu());
        }
        else if (GameMenuCommands.SHOW_MAP.matches(input)) {
            System.out.println(controller.showMap());
        }
        else if (GameMenuCommands.SHOW_PLANTS_STATUS.matches(input)) {
            System.out.println(controller.showPlantsStatus());
        }
        else if (GameMenuCommands.SHOW_TILE_STATUS.matches(input)) {
            System.out.println(controller.showTileStatus(input));
        }
        else if (GameMenuCommands.SHOW.matches(input)) {
            show();
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }

    @Override
    public void show() {
        System.out.println(GameMenuMessages.HELP.getFormatted());
    }

}