package models;

import models.enums.MenuMode;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.gameModels.CurrentGameData;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.quests.Quest;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GeneralApp {
    private Chapter firstChapter;
    private final List<PlantType> allPlants = List.of(PlantType.values());
    private final List<ZombieType> allZombies = Arrays.stream(ZombieType.values())
            .filter(z -> z != ZombieType.PEASHOOTER_ZOMBIE &&
                    z != ZombieType.WALLNUT_ZOMBIE &&
                    z != ZombieType.JALAPENO_ZOMBIE &&
                    z != ZombieType.SQUASH_ZOMBIE)
            .collect(Collectors.toList());
    private  List<Quest> allQuest;
    private  Player currentPlayer;
    private  CurrentGameData currentGameData;
    private static GeneralApp instance=  new GeneralApp();

    private GeneralApp() {
    }

    public static Player getCurrentPlayer() {
        return instance.currentPlayer;
    }

    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
    }

    public static CurrentGameData getCurrentGameData() {
        return instance.currentGameData;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    private void createChapters() {
        this.firstChapter = AdventureManager.getInstance().getChapters().get(0);
    }

    public Chapter getFirstChapter() {
        if (firstChapter == null) createChapters();
        return firstChapter;
    }

    public static GeneralApp getInstance() {
        return instance;
    }

    public List<ZombieType> getAllZombies() {
        return allZombies;
    }

    public List<PlantType> getAllPlants() {
        return allPlants;
    }
    private MenuMode currentMenu = MenuMode.AUTH_MENU;

    public static MenuMode getCurrentMenu() {
        return instance.currentMenu;
    }

    public void setCurrentMenu(MenuMode currentMenu) {
        this.currentMenu = currentMenu;
    }
}
