package views;

import controllers.menues.MiniGamePageController;
import services.CollectionMenuService;

public class MiniGamesPageView implements MenuView{
    @Override
    public void show() {

    }

    @Override
    public void handleCommand(String command) {
        MiniGamePageController controller = new MiniGamePageController();
        if (command.equalsIgnoreCase("start wallnut minigame")) {
            System.out.println(controller.startWallNutBowlingGame());
        } else if (command.equalsIgnoreCase("start IZombie minigame")) {
            System.out.println(controller.startIZombieGame());
        } else if (command.equalsIgnoreCase("start vasebreaker minigame")) {
            System.out.println(controller.startVaseBreakerMiniGame());
        }
    }
}
