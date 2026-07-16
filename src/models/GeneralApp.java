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
    // \u06cc\u06a9 \u0633\u062a\u0627\u0631\u0647: \u0627\u06cc\u0646\u0627\u0645 \u0628\u0647 \u062c\u0627\u06cc \u0622\u0628\u062c\u06a9\u062a \u2014 \u0628\u0631\u0627\u06cc \u0644\u06cc\u0633\u062a \u0647\u0645\u0647 \u06af\u06cc\u0627\u0647\u0627\u0646/\u0632\u0627\u0645\u0628\u06cc\u200c\u0647\u0627\u06cc \u0628\u0627\u0632\u06cc \u0646\u06cc\u0627\u0632\u06cc \u0628\u0647 \u0633\u0627\u062e\u062a Plant/Zombie \u0646\u06cc\u0633\u062a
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
