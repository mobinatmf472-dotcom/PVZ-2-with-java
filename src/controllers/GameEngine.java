package controllers;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import models.gameModels.enums.SpecialLevelType;
import services.CollisionService;

import java.util.List;

public class GameEngine {
    private Game game;
    private CollisionService collisionService;
    private int tick;

    public GameEngine(Game game) {
        this.game = game;
    }

    public void setUpSurround() {
        // ۱۰۰٪ یک‌باره در طول هر بازی — آماده‌سازی اولیه محیط فصل اگر مسیری آن را جا انداخته باشد
        if (game != null && !game.isSurroundingSetUp()) {
            if (game.getGameStrategy() != null) {
                game.getGameStrategy().setUpSurrounding();
            }
            game.setSurroundingSetUp(true);
        }
    }

    public String run() {
        StringBuilder result = new StringBuilder();
        int flushedLength = 0; // how much of result has already been printed

        while (tick > 0) {
            //System.out.println(tick);
            // 🌟 آماده‌سازی محیط فصل در لوپ اصلی (گارد داخلی فقط یک بار اجازه اجرا می‌دهد)
            setUpSurround();
            GameStrategy gameStrategy = game.getGameStrategy();

            // 1. بررسی شرط برد
            if (gameStrategy != null && gameStrategy.checkWining()) {
                result.append("you won\n");
                // ارزیابی کوئست‌های شرطی برد (تقارن، ستون خالی، استاد دفاع و...) + اعمال پاداش‌ها
                result.append(services.QuestService.onLevelWon(game));
                System.out.print(result.substring(flushedLength));
                return "";
            }

            // ۱.۵) بررسی شرط باخت مرحله‌های ویژه (تایمر نبرد زمان‌دار، از دست دادن گیاهان)
            if (gameStrategy != null) {
                String loseReason = gameStrategy.checkLosing();
                if (loseReason != null) {
                    result.append(loseReason).append("\n");
                    result.append("you lose\n");
                    services.QuestService.onLevelLost(); // ریست پیشرفت «برد پشت برد»
                    System.out.print(result.substring(flushedLength));
                    return "";
                }
            }

            // ⏳ نمایش تایمر نبرد زمان‌دار بالای خروجی (هر ۱ ثانیه = ۱۰ تیک یک بار) // to complete
            if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
                CurrentGameData timedData = GeneralApp.getInstance().getCurrentGameData();
                if (timedData != null && timedData.getElapsedTick() % 10 == 0) {
                    int remainingTicks = Math.max(0, game.getTimedWarDurationTicks() - timedData.getElapsedTick());
                    result.append("[Timed War] killed: ").append(timedData.getKilledZombies())
                            .append("/").append(game.getTimedWarTargetKills())
                            .append(" | time left: ").append(remainingTicks / 10).append("s\n");
                }
            }

            // 2. شرط باخت حالا داخل منطق ماشین چمن‌زنی بررسی می‌شود (بعد از game.update و حرکت موجودات)

            // 3. آپدیت تمام موجودات داخل زمین

            // 4. آپدیت استراتژی و تولید خورشید / اسپاون زامبی
            if (gameStrategy != null) {
                String sunResult = gameStrategy.sunMaking();
                if (sunResult != null) result.append(sunResult);

                gameStrategy.onTick();
                gameStrategy.handleSurroundingEffect();

                String spawnResult = gameStrategy.spawnZombies();
                if (spawnResult != null) result.append(spawnResult);
            }
            result.append(game.update());

            // \ud83c\udf1f منطق ماشین چمن‌زنی در انتهای هر ردیف (بار اول فعال می‌شود، بار دوم باخت)
            if (collisionService == null) collisionService = new CollisionService(game);
            collisionService.updateCollisions(); // projectile<->zombie, zombie<->plant, grave/barrel blocking
            result.append(collisionService.updateLawnMowers());
            if (game.isGameOver()) {
                result.append("you lose\n");
                services.QuestService.onLevelLost(); // ریست پیشرفت «برد پشت برد»
                System.out.print(result.substring(flushedLength));
                return "";
            }

            // 🌟 سرویس پاکسازی: حذف موجودات مرده یا خارج از زمین در پایان هر تیک
            CurrentGameData.getCurrentGameData().cleanupDeadEntities();

            // 5. افزایش زمان (تیک) کل بازی
            int currentElapsed = CurrentGameData.getCurrentGameData().getElapsedTick();
            CurrentGameData.getCurrentGameData().setElapsedTick(currentElapsed + 1);

            // Flush this tick's buffered messages now, so ordering matches direct prints
            System.out.print(result.substring(flushedLength));
            flushedLength = result.length();

            tick--;
        }

        return "";
    }

    public int getTick() { return tick; }
    public void setTick(int tick) { this.tick = tick; }
    public void setGame(Game game) { this.game = game; this.collisionService = new CollisionService(game); }
}
