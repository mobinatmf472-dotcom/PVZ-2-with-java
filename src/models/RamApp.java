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
import ObjectDTO.GameSaveDTO;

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
    private int coinAmount;

    public int getCoinAmount() {
        return coinAmount;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
    }

    private Game currentGame;
    private ArrayList<Quest> quests;
    private MenuMode currMenu= MenuMode.MAIN_MENU;
    private List<GameSaveDTO> activeGameSaves = new ArrayList<>();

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

    public List<GameSaveDTO> getActiveGameSaves() { return activeGameSaves; }

    public GameSaveDTO findActiveGameSave(String chapterName, int level) {
        if (chapterName == null) return null;
        for (GameSaveDTO save : activeGameSaves) {
            if (save != null && save.chapterLevel == level && chapterName.equalsIgnoreCase(save.chapterName)) return save;
        }
        return null;
    }

    public void putActiveGameSave(GameSaveDTO save) {
        if (save == null) return;
        removeActiveGameSave(save.chapterName, save.chapterLevel);
        activeGameSaves.add(save);
    }

    public boolean removeActiveGameSave(String chapterName, int level) {
        return activeGameSaves.removeIf(s -> s != null && s.chapterLevel == level && chapterName != null && chapterName.equalsIgnoreCase(s.chapterName));
    }

    public void setCoinAmount(int coinAmount) { this.coinAmount = Math.max(0, coinAmount); }
    //hold ramMemory
}
