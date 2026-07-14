package views;

import controllers.menues.ChoosePlantController;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChoosePlantView implements MenuView {
    private ChoosePlantController controller = new ChoosePlantController();

    @Override
    public void show() {
        System.out.println("--- Choose Your Plants ---");
        System.out.println("Commands: show all plants | show available plants | add plant -t <type> | remove plant -t <type> | boost plant -t <type> | start game | exit");
        // راهنمای منو می‌تواند در اینجا چاپ شود
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        // الگوهای تشخیص دستورات منطبق با داکیومنت بازی
        Pattern addPattern = Pattern.compile("^add plant -t\\s+(.+)$", Pattern.CASE_INSENSITIVE);
        Matcher addMatcher = addPattern.matcher(command);

        Pattern removePattern = Pattern.compile("^remove plant -t\\s+(.+)$", Pattern.CASE_INSENSITIVE);
        Matcher removeMatcher = removePattern.matcher(command);

        Pattern boostPattern = Pattern.compile("^boost plant -t\\s+(.+)$", Pattern.CASE_INSENSITIVE);
        Matcher boostMatcher = boostPattern.matcher(command);

        if (command.equalsIgnoreCase("show all plants")) {
            System.out.println(controller.showAllPlants());
        }
        else if (command.equalsIgnoreCase("show available plants")) {
            System.out.println(controller.showAvailablePlants());
        }
        else if (addMatcher.matches()) {
            String plantType = addMatcher.group(1);
            System.out.println(controller.addPlant(plantType));
        }
        else if (removeMatcher.matches()) {
            String plantType = removeMatcher.group(1);
            System.out.println(controller.removePlant(plantType));
        }
        else if (boostMatcher.matches()) {
            String plantType = boostMatcher.group(1);
            System.out.println(controller.boostPlant(plantType));
        }
        else if (command.equalsIgnoreCase("start game")) {
            String response = controller.startGame();
            System.out.println(response);
        }
        else if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("menu exit")) {
            // در صورتی که دکمه بازگشت در نظر گرفته باشید
            models.GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(models.enums.MenuMode.GAME_CHAPTER_MENU);
            System.out.println("Exiting Choose Plant Menu...");
        }
        else {
            System.out.println("Invalid command. Please try again.");
        }
    }
}