package models.gameStrategies;

import models.Game;
import models.GeneralApp;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.SpecialLevelType;

import java.util.ArrayList;
import java.util.List;

public class NormalGame implements GameStrategy {
    // 🌟 فیلدها protected هستند تا استراتژی فصل‌ها (مثل AncientEgyptStrategy) بتوانند ارث ببرند
    protected Game game;
    protected ArrayList<Entity> livingThings;
    protected Tile[][] gamePlay;
    protected List<Wave> waves;
    // spawn gap between two zombies of a wave: a random 60..109 ticks (6-11s), re-rolled once per spawn
    protected int zombieSpawnCooldown;
    protected int spawnSunCooldown;
    protected Wave currentWave;
    protected int rowsCount = Game.ROWS;

    // wave 1 officially starts at tick 300 (30s); after that zombies spawn with the random cooldown above
    private int lastZombieSpawnTick = 5;
    private int lastSunSpawnTick = 0;

    /** آیا هوک شروع موج برای موج اول اجرا شده؟ */
    private boolean firstWaveStarted = false;

    public NormalGame(Game game) {
        // 🌟 معماری جدید: استراتژی داخل کانستراکتور Game (با this) ساخته می‌شود؛ در آن لحظه
        // هنوز CurrentGameData ست نشده و Wave ها به لیست اضافه نشده‌اند. پس اینجا فقط
        // رفرنس‌ها نگه داشته می‌شوند و بقیه در اولین استفاده (ensureInitialized) پر می‌شوند.
        this.game = game;
        this.gamePlay = game.getGameplay();
        this.waves = game.getWaves();
    }

    /** داده‌هایی که هنگام ساخت Game هنوز آماده نبودند را در اولین استفاده می‌گیرد */
    protected void ensureInitialized() {
        if (livingThings == null && game.getCurrentGameData() != null) {
            livingThings = game.getCurrentGameData().getCurrentLivingThings();
        }
        if (currentWave == null && waves != null && !waves.isEmpty()) {
            currentWave = waves.get(0);
        }
    }

    @Override
    public void setUpSurrounding() {
        //nothing special to happen
    }

    @Override
    public String spawnZombies() {
        ensureInitialized();
        if (currentWave == null || livingThings == null) return "";

        StringBuilder resultSpawn = new StringBuilder();

        // هوک شروع موج برای موج اول (موج‌های بعدی هنگام تعویض موج صدا زده می‌شوند)
        // ۱. مدیریت شروع موج اول همراه با تاخیر
        if (!firstWaveStarted) {
            // once 300 ticks (30s) have passed, unlock wave 1 and print its messages
            if (CurrentGameData.getCurrentGameData().getElapsedTick()>= 300) {
                firstWaveStarted = true;
                // user request: the first zombie of wave 1 enters on the SAME tick as the wave message (tick 300)
                lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick() - 100000;

                // 🌟 پیام‌ها و متد شروع موج شما دقیقاً اینجا قرار می‌گیرند:
                // doc: "Wave <n> started." -- or "The final wave has come." if it is the last wave
                if (waves != null && waves.size() == 1) {
                    resultSpawn.append(GameMechanismMessages.FINAL_WAVE_CAME.getFormatted());
                } else {
                    resultSpawn.append(GameMechanismMessages.WAVE_STARTED.getFormatted(1));
                }
                String firstWaveMessage = onWaveStart();
                if (firstWaveMessage != null) {
                    resultSpawn.append(firstWaveMessage);
                }
            }
        }
        // Until wave 1 has officially started, no zombie may spawn and no wave may advance
        if (!firstWaveStarted) return resultSpawn.toString();

        ArrayList<Entity> game1 = livingThings;

        if (currentWave.isAllSpwaned()) {
            int allHp = 0;
            for (int i = 0; i < game1.size(); i++) {
                if (game1.get(i) instanceof Zombie) allHp += ((Zombie) game1.get(i)).getHp();
            }

            // 🌟 گارد اضافه شد: اگر موج آخر باشد موج بعدی وجود ندارد (قبلا اینجا کرش می‌کرد)
            if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()) {
              currentWave = waves.get(currentWave.getIndex() + 1);
              // user request: the first zombie of the new wave enters on the SAME tick as its message
              lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick() - 100000;
              // (removed) setWaveCost after the wave was built had no effect on its zombie composition

              // doc: the last wave announces "The final wave has come." instead of the normal message
              if (currentWave.getIndex() + 1 == waves.size()) {
                  resultSpawn.append(GameMechanismMessages.FINAL_WAVE_CAME.getFormatted());
              } else {
                  resultSpawn.append(GameMechanismMessages.WAVE_STARTED.getFormatted(currentWave.getIndex() + 1));
              }

              // هوک شروع موج جدید (باد یخی، تغییر سطح آب، قبرهای تصادفی و...)
              String waveStartMessage = onWaveStart();
              if (waveStartMessage != null) resultSpawn.append(waveStartMessage);
            }
        }

        if (zombieSpawnCooldown <= 0) zombieSpawnCooldown = (int) (60 + Math.random() * 50); // rolled once, not every tick

        if (GeneralApp.getCurrentGameData().getElapsedTick() - lastZombieSpawnTick >= zombieSpawnCooldown) {

            lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick();
            zombieSpawnCooldown = (int) (60 + Math.random() * 50); // new roll for the next spawn

            if (currentWave.getZombies().size() == 0) currentWave.setAllSpwaned(true);

            else {

                int index = (int) (Math.random() * 100) % currentWave.getZombies().size();

                Zombie zombie = currentWave.getZombies().get(index);
                currentWave.getZombies().remove(zombie);
                resultSpawn.append(GameMechanismMessages.ZOMBIE_SPAWNED.getFormatted(
                        zombie.getType().getZombieName(),
                        currentWave.getIndex() + 1,
                        zombie.getRow(),
                        zombie.getType().getWaveCost()));

                // 🌟 هوک فصل‌ها: قبل از ثبت زامبی در زمین (مثلا گردباد مصر باستان جایش را عوض می‌کند)
                String enterMessage = onZombieEntering(zombie);
                if (enterMessage != null && !enterMessage.isEmpty()) resultSpawn.append(enterMessage);

                this.game.getCurrentGameData().spawnZombie(zombie);

            }

            // 🌟 ورود زامبی به بازی فقط با یک متد؛ ثبت در همه لیست‌ها + تایل خودکار است

        }
        return resultSpawn.toString();
    }

    /** آیا موج فعلی موج آخر است؟ (برای ویژگی‌هایی مثل گردباد مصر باستان) */
    protected boolean isLastWave() {
        ensureInitialized();
        return currentWave != null && currentWave.getIndex() + 1 == waves.size();
    }

    /**
     * 🌟 هوک برای فصل‌ها: درست قبل از ورود هر زامبی به زمین صدا زده می‌شود.
     * کلاس فرزند می‌تواند مختصات زامبی را تغییر دهد؛ پیام برگشتی به خروجی همان تیک اضافه می‌شود.
     */
    /**
     * هوک برای فصل‌ها: در شروع هر موج (از جمله موج اول) صدا زده می‌شود.
     * مثال: باد یخی غ��رهای یخی، تغییر سطح آب ساحل، قبرهای تصادفی و نکرومنسی عصر تاریکی.
     */
    protected String onWaveStart() {
        return "";
    }

    protected String onZombieEntering(Zombie zombie) {
        return "";
    }

    @Override
    public boolean checkWining() {
        ensureInitialized();

        // ⏱️ نبرد زمان‌دار (نوع اول): برد = کشتن تعداد هدف زامبی قبل از پایان تایمر
        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
            CurrentGameData gameData = game.getCurrentGameData();
            return gameData != null && gameData.getKilledZombies() >= game.getTimedWarTargetKills();
        }

        if (currentWave == null) return false;
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            // win = last wave fully spawned and no live (non-hypnotized) zombie left on the board
            CurrentGameData gameData = game.getCurrentGameData();
            if (gameData == null || gameData.getZombies() == null) return false;
            for (Zombie zombie : gameData.getZombies()) {
                if (zombie != null && !zombie.isHypnotized() && zombie.getHp() > 0) return false;
            }
            return true;
        }
        return false;
    }

    /**
     * شرط باخت مرحله‌های ویژه — از GameEngine در هر تیک صدا زده می‌شود.
     */
    @Override
    public String checkLosing() {
        ensureInitialized();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return null;

        // ⏳ نبرد زمان‌دار: تایمر تمام شد و تعداد هدف کشته نشده ← باخت
        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR
                && gameData.getElapsedTick() >= game.getTimedWarDurationTicks()
                && gameData.getKilledZombies() < game.getTimedWarTargetKills()) {
            return "Timed War failed! you killed " + gameData.getKilledZombies()
                    + "/" + game.getTimedWarTargetKills() + " zombies in time";
        }

        // 💔 از دست نده: تعداد گیاهان از دست رفته به سقف رسید ← باخت
        if (game.getSpecialLevelType() == SpecialLevelType.LOVE_YOUR_PLANTS
                && gameData.getPlantsLostCount() >= game.getMaxPlantLosses()) {
            return "you lost " + gameData.getPlantsLostCount() + " plants";
        }

        return null;
    }

    @Override
    public String sunMaking() {
        // 🌙 شب عملیات: هیچ خورشیدی از آسمان نمی‌بارد؛ فقط خورشید تولیدی گیاهان (مثل گل آفتاب‌گردان)
        if (game.getSpecialLevelType() == SpecialLevelType.NIGHT_OPS) {
            return "";
        }

        // 📄 طبق داک: هر x «ثانیه» یک خورشید می‌افتد که x = max(6 + 0.05t, 12) و t ثانیه‌های سپری‌شده است.
        // هر ثانیه = ۱۰ تیک، پس بر حسب تیک: interval = max(60 + elapsedTick/20, 120)
        int elapsedTick = GeneralApp.getCurrentGameData().getElapsedTick();
        this.spawnSunCooldown = (int) Math.max(60 + elapsedTick / 20.0, 120);

        if (elapsedTick - lastSunSpawnTick >= spawnSunCooldown) {
            // 🌟 باگ قبلی: lastSunSpawnTick هیچ‌وقت آپدیت نمی‌شد و بعد از اولین اسپاون، هر تیک یک خورشید می‌افتاد
            lastSunSpawnTick = elapsedTick;
            // 🌟 ستون آخر (ایندکس 9) فرضی است؛ خورشید فقط روی ستون‌های واقعی (0 تا 8) می‌افتد
            int y = (int) (Math.random() * 100) % Game.PLAYABLE_COLS;
            int x = (int) (Math.random() * 100) % rowsCount;
            // show map گرید CurrentGameData را نشان می‌دهد؛ خورشید هم باید روی همان تایل‌ها بیفتد
            Tile[][] tiles = GeneralApp.getCurrentGameData().getGamePlay();

            int type = (int) (Math.random() * 1000) % 20;
            Sun sun = new Sun();
            sun.setTile(tiles[x][y]);
            switch (type) {
                case 0:
                    sun.setRadioactive(true);
                    sun.setValue(25);
                    break;
                case 1: case 2: case 3:
                    sun.setValue(100);
                    break;
                default:
                    sun.setValue(25);
            }
            return GameMechanismMessages.NEW_SUN_DROPPING.getFormatted
                    (sun.getSunType().toString(),sun.getTile().getColumn(),sun.getTile().getRow());
        }
        return "";
    }

    @Override
    public void onTick() {
        //nothing special to happen
    }

    @Override
    public void handleSurroundingEffect() {
        //nothing special to happen
    }
}
