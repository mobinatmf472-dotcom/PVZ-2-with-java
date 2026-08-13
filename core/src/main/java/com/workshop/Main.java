package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.screens.GameScreen;

import java.util.ArrayList;

public class Main extends Game {

    @Override
    public void create() {
        // ============================================================
        //  کد تست موقت: ورود مستقیم به مرحله‌ی ۱ مصر باستان بدون گذر از منوها
        //  بعد از اتمام تست، این بلوک را حذف کن و مسیر عادی منوها را برگردان
        // ============================================================
        startAncientEgyptLevel1ForTest();
        setScreen(new GameScreen(this));
    }

    // ساخت مرحله‌ی ۱ مصر باستان + انتخاب خودکار هر ۴ گیاه مجاز آن مرحله
    private void startAncientEgyptLevel1ForTest() {

        // همین متد مرحله را می‌سازد (نقشه، موج‌های زامبی، قبرها) و
        // CurrentGameData را در GeneralApp ثبت می‌کند
        AdventureManager.getInstance().enterChapter("Ancient Egypt", 1);

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();

        // هر ۴ گیاه مجاز مرحله‌ی ۱ (SUNFLOWER, PEASHOOTER, WALL_NUT, POTATO_MINE)
        // به‌عنوان گیاهان انتخاب‌شده ثبت می‌شوند — همان کاری که منوی انتخاب گیاه می‌کرد
        gameData.setChosenPlants(new ArrayList<>(gameData.getCurrGame().getAllowedPlants()));

        // خورشید اولیه — مشابه منطق startGame در ChoosePlantController
        gameData.setSunAmount(200);

    }

    @Override
    public void render() {
        super.render();
    }
}
