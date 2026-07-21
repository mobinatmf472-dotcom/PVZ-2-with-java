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
    private final List<PlantType> allPlants = List.of(PlantType.values());
    private final List<ZombieType> allZombies = Arrays.stream(ZombieType.values())
            .filter(element -> element != ZombieType.PEASHOOTER_ZOMBIE &&
                    element != ZombieType.WALLNUT_ZOMBIE &&
                    element != ZombieType.JALAPENO_ZOMBIE &&
                    element != ZombieType.SQUASH_ZOMBIE)
            .collect(Collectors.toList());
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

    public static int getDifficulty() {
        Player player = getCurrentPlayer();
        return (player != null && player.getRamApp() != null) ? player.getRamApp().getHardness() : 3;
    }

    public static double difficultyIncreaseFactor() {
        return getDifficulty() / 3.0;
    }

    public static double difficultyDecreaseFactor() {
        return 3.0 / getDifficulty();
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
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
