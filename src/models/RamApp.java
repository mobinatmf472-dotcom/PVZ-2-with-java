package models;

import models.enums.MenuMode;
import models.gameModels.Wave;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import models.quests.Quest;

import java.util.ArrayList;
import java.util.List;

public class RamApp {

    /** درجه سختی بازی (۱ تا ۵) — پیش‌فرض طبق داک ۳؛ فقط از منوی تنظیمات تغییر می‌کند */
    private int hardness = 3;
    private int sunAmount;
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Sun> gameSuns;
    private int elapsedTick;
    private List<Wave> waves;
    private GameStrategy gameStrategy;


    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
    }

    private Game currentGame;
    private ArrayList<Quest> quests;
    private MenuMode currMenu= MenuMode.MAIN_MENU;

    public MenuMode getCurrMenu() {
        return currMenu;
    }

    public void setCurrMenu(MenuMode currMenu) {
        this.currMenu = currMenu;
    }

    /** سختی فعلی (۱ تا ۵) — کوئست «برد پشت برد» و ضریب‌های بازی از همین مقدار می‌خوانند */
    public int getHardness() {
        return hardness;
    }

    public void setHardness(int hardness) {
        if (hardness >= 1 && hardness <= 5) this.hardness = hardness;
    }

    //hold ramMemory
}
