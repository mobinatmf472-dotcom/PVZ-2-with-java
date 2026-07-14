package controllers.menues;

import models.*;
import models.enums.MenuMode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GameChaptersMenuController extends Menu{
    private Chapter headChapter;

    private void initializeChaptersChain(Player player) {
        // ۱. نیو کردن فرزندان چپتر
        AncientEgyptChapter egypt = new AncientEgyptChapter();
        FrozenCavesChapter frozen = new FrozenCavesChapter();
        BigWaveBeachChapter beach = new BigWaveBeachChapter();
        DarkAgesChapter dark = new DarkAgesChapter();

        // ۲. اتصال گره‌ها به یکدیگر با متد setNextChapter خودتان
        egypt.setNextChapter(frozen);
        frozen.setNextChapter(beach);
        beach.setNextChapter(dark);

        // ۳. تعیین سرپوش (Head) لیست
        this.headChapter = egypt;

        // ۴. همگام‌سازی با پلیر: اگر پلیر از قبل چپتری دارد، آن را به زنجیره متصل می‌کنیم
        if (player.getCurrChapter() != null) {
            Chapter playerCurr = player.getCurrChapter();
            Chapter temp = headChapter;
            while (temp != null) {
                if (temp.getChapterNumber() == playerCurr.getChapterNumber()) {
                    temp.setCompletedLevels(playerCurr.getCompletedLevels());
                    temp.setCurrentLevel(playerCurr.getCurrentLevel());
                    temp.setUnlocked(playerCurr.isUnlocked());
                    player.setCurrChapter(temp); // ارجاع پلیر به گره متصل در زنجیره
                    break;
                }
                temp = temp.getNextChapter();
            }
        } else {
            player.setCurrChapter(headChapter);
        }
    }
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }

    @Override
    public String changeMenu(String menuName) {
        if (menuName.equals("coin-wallet")) {
            return "coin amount " + GeneralApp.getCurrentPlayer().getCoin();
        }
        else if (menuName.equals("gem-wallet")) {
            return "gem amount " + GeneralApp.getCurrentPlayer().getGem();
        }
        return super.changeMenu(menuName);
    }

    public void GameMenuCheat (String type, int amount) {
        Player player = GeneralApp.getCurrentPlayer();
        if (type.equals("gem")) player.setGem(player.getGem() + amount);
        else if (type.equals("coin")) player.setCoin(player.getCoin() + amount);
    }

    public String showChapters() {
        return new GameController().showChapters();
    }

    public String enterChapter(String command) {
        return new GameController().enterChapter(command);
    }
}
