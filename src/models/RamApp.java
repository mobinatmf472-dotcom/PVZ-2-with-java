package models;

import models.gameModels.Wave;
import models.gameModels.entities.Sun;
import models.gameStrategies.GameStrategy;
import models.quests.Quest;

import java.util.ArrayList;
import java.util.List;
import ObjectDTO.GameSaveDTO;

public class RamApp {

    /** درجه سختی بازی (۱ تا ۵) — پیش‌فرض طبق داک ۳؛ فقط از منوی تنظیمات تغییر می‌کند */
    private int hardness = 3;
    private int sunAmount;
    private List<Sun> gameSuns;
    private int elapsedTick;
    private List<Wave> waves;
    private GameStrategy gameStrategy;
    private int coinAmount;
    private Game currentGame;
    private ArrayList<Quest> quests;
    private List<GameSaveDTO> activeGameSaves = new ArrayList<>();

    // نکته: منوی فعلی دیگر اینجا نگهداری نمی‌شود؛ فقط در GeneralApp است.

    public int getCoinAmount() {
        return coinAmount;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setCurrentGame(Game currentGame) {
        this.currentGame = currentGame;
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
