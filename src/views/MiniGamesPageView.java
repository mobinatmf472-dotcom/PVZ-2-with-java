package views;

import controllers.menues.MiniGamePageController;
import models.enums.commands.MiniGamesPageCommands;

import java.util.regex.Matcher;

public class MiniGamesPageView implements MenuView {
    @Override
    public void show() {
        System.out.println("--- Mini Games Menu ---");
        System.out.println("Commands:");
        System.out.println("1. start wallnut minigame [level]");
        System.out.println("2. start IZombie minigame [level]");
        System.out.println("3. start vasebreaker minigame [level]");
        System.out.println("4. start zombotany minigame [level]");
        System.out.println("5. start beghouled minigame [level]");
    }

    @Override
    public void handleCommand(String command) {
        MiniGamePageController controller = new MiniGamePageController();
        Matcher matcher;

        if ((matcher = MiniGamesPageCommands.START_WALLNUT_MINIGAME.getMatcher(command)) != null) {
            // استخراج عدد وارد شده توسط کاربر (گروه اول regex)
            int level = Integer.parseInt(matcher.group(1));
            System.out.println(controller.startWallNutBowlingGame(level));

        } else if ((matcher = MiniGamesPageCommands.START_IZOMBIE_MINIGAME.getMatcher(command)) != null) {
            int level = Integer.parseInt(matcher.group(1));
            System.out.println(controller.startIZombieGame(level));

        } else if ((matcher = MiniGamesPageCommands.START_VASEBREAKER_MINIGAME.getMatcher(command)) != null) {
            int level = Integer.parseInt(matcher.group(1));
            System.out.println(controller.startVaseBreakerMiniGame(level));
        } else if ((matcher = MiniGamesPageCommands.START_ZOMBOTANY_MINIGAME.getMatcher(command)) != null) {
            int level = Integer.parseInt(matcher.group(1));
            System.out.println(controller.startZombotany(level));
        } else if ((matcher = MiniGamesPageCommands.START_BEGHOULED_MINIGAME.getMatcher(command)) != null) {
            int level = Integer.parseInt(matcher.group(1));
            System.out.println(controller.startBeghouled(level));
        } else {
            System.out.println("Invalid command!");
        }
    }
}