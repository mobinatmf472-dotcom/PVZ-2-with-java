package com.workshop.views.minigameViews;

import com.workshop.controllers.menues.GameController;
import com.workshop.models.enums.commands.GameMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.views.MenuView;

public class ZombotanyView implements MenuView {
    private GameController controller = new GameController();
    @Override
    public void show() {

    }

    @Override
    public void handleCommand(String input) {
        if (GameMenuCommands.ADVANCE_TIME.matches(input)) {
            System.out.println(controller.advanceTime(input));
        }
        else if (GameMenuCommands.COLLECT_SUN.matches(input)) {
            System.out.println(controller.collectSun(input));
        }
        else if (GameMenuCommands.SHOW_SUN_AMOUNT.matches(input)) {
            System.out.println("Current Sun Amount: " + controller.showSunAmount());
        }
        else if (GameMenuCommands.CHEAT_ADD_SUN.matches(input)) {
            System.out.println(controller.cheatAddSun(input));
        }
        else if (GameMenuCommands.RELEASE_NUKE.matches(input)) {
            String nukeResult = controller.releaseNuke();
            if (!nukeResult.isEmpty()) System.out.print(nukeResult);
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
        else if (!handleExtraCommand(input)) {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
    private boolean handleExtraCommand(String input) {
        if (GameMenuCommands.PLUCK_PLANT.matches(input)) {
            System.out.println(controller.pluckPlant(input));
        } else if (GameMenuCommands.CHEAT_REMOVE_COOLDOWN.matches(input)) {
            System.out.println(controller.cheatRemoveCooldown());
        } else if (GameMenuCommands.FEED_PLANT.matches(input)) {
            System.out.println(controller.feedPlant(input));
        } else if (GameMenuCommands.CHEAT_ADD_PLANT_FOOD.matches(input)) {
            System.out.println(controller.cheatAddPlantFood());
        } else if (GameMenuCommands.CHEAT_COMPLETE_LEVEL.matches(input)) {
            System.out.println(controller.completeLevelCheat());
        } else if (GameMenuCommands.EXIT_GAME.matches(input)) {
            System.out.println(controller.exitGameMenu());
        } else if (GameMenuCommands.SHOW_MAP.matches(input)) {
            System.out.println(controller.showMap());
        } else if (GameMenuCommands.SHOW_PLANTS_STATUS.matches(input)) {
            System.out.println(controller.showPlantsStatus());
        } else if (GameMenuCommands.SHOW_TILE_STATUS.matches(input)) {
            System.out.println(controller.showTileStatus(input));
        } else if (GameMenuCommands.SHOW.matches(input)) {
            show();
        } else { return false; }
        return true;
    }
}
