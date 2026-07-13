package views;

import controllers.menues.GreenHouseController;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GreenHouseMenuView implements MenuView {

    @Override
    public void show() {
        System.out.println(GreenHouseController.showGreenhouse());
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        // Pattern: plant pot at (x, y)
        Pattern plantPattern = Pattern.compile("^plant pot at \\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)$", Pattern.CASE_INSENSITIVE);
        Matcher plantMatcher = plantPattern.matcher(command);

        // Pattern: collect (x, y)
        Pattern collectPattern = Pattern.compile("^collect \\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)$", Pattern.CASE_INSENSITIVE);
        Matcher collectMatcher = collectPattern.matcher(command);

        // Pattern: grow (x, y)
        Pattern growPattern = Pattern.compile("^grow \\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)$", Pattern.CASE_INSENSITIVE);
        Matcher growMatcher = growPattern.matcher(command);

        if (command.equalsIgnoreCase("show greenhouse")) {
            show();
        }
        else if (plantMatcher.matches()) {
            int x = Integer.parseInt(plantMatcher.group(1));
            int y = Integer.parseInt(plantMatcher.group(2));
            System.out.println(GreenHouseController.doThePlant(x, y));
        }
        else if (collectMatcher.matches()) {
            int x = Integer.parseInt(collectMatcher.group(1));
            int y = Integer.parseInt(collectMatcher.group(2));
            System.out.println(GreenHouseController.collect(x, y));
        }
        else if (growMatcher.matches()) {
            int x = Integer.parseInt(growMatcher.group(1));
            int y = Integer.parseInt(growMatcher.group(2));
            System.out.println(GreenHouseController.grow(x, y));
        }
        else if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("menu exit")) {
            // هندل کردن بازگشت به منوی قبلی در صورت نیاز
        }
        else {
            System.out.println("Invalid command in GreenHouse.");
        }
    }
}