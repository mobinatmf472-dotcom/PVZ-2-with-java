package models.gameStrategies.miniGames;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.bowlingWallNut.BigWallNut;
import models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import services.PlayerSessionService;

import java.util.ArrayList;
import java.util.List;

public class WallNutBowling implements GameStrategy {
    private Game game;
    private ArrayList<Entity> livingThings;
    private List<Wave> waves;
    private Wave currentWave;

    private boolean firstWaveStarted = false;

    // 🌟 نوار نقاله برای نگهداری گردوهایی که به بازیکن داده می‌شود
    private List<BowlingWallNut> conveyorBelt;
    private final int MAX_CONVEYOR_CAPACITY = 8; // حداکثر ظرفیت نوار نقاله

    private int zombieSpawnCooldown = 100;
    private int plantSpawnCooldown = 50; // سرعت دادن گردوی جدید به بازیکن
    private int lastZombieSpawnTick = 50;
    private int lastPlantSpawnTick = 0;

    public WallNutBowling(Game game) {
        this.game = game;
    }

    public List<BowlingWallNut> getConveyorBelt() {
        return conveyorBelt;
    }

    @Override
    public void setUpSurrounding() {
        this.livingThings = game.getCurrentGameData().getCurrentLivingThings();
        this.waves = game.getWaves();
        this.currentWave = waves.get(0);
        this.conveyorBelt = new ArrayList<>();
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
                lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick(); // ریست تایمر تا اولین زامبی بلافاصله نیفتد

                // 🌟 پیام‌ها و متد شروع موج شما دقیقاً اینجا قرار می‌گیرند:
                resultSpawn.append("Wave 1 is coming\n");
                String firstWaveMessage = "";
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
                // (removed) setWaveCost after the wave was built had no effect on its zombie composition

                resultSpawn.append("Wave " + (currentWave.getIndex() + 1) + " is coming\n");

                // هوک شروع موج جدید (باد یخی، تغییر سطح آب، قبرهای تصادفی و...)
                String waveStartMessage = "";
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
                //to debug
                resultSpawn.append(zombie.getType().getZombieName()).append("\n");

                // 🌟 هوک فصل‌ها: قبل از ثبت زامبی در زمین (مثلا گردباد مصر باستان جایش را عوض می‌کند)
                String enterMessage = "";
                if (enterMessage != null && !enterMessage.isEmpty()) resultSpawn.append(enterMessage);

                this.game.getCurrentGameData().spawnZombie(zombie);

            }

            // 🌟 ورود زامبی به بازی فقط با یک متد؛ ثبت در همه لیست‌ها + تایل خودکار است

        }
        return resultSpawn.toString();
    }
    @Override
    public boolean checkWining() {
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            // اگر همه زامبی‌های موج آخر مرده باشند
            boolean noZombiesAlive = true;
            for (Entity e : livingThings) {
                if (e instanceof Zombie && ((Zombie) e).getHp() > 0) {
                    noZombiesAlive = false;
                    break;
                }
            }
            if(noZombiesAlive){
                GeneralApp .getCurrentPlayer().increasePassedMinigames();
                new PlayerSessionService().persistCurrentPlayer();
            }
            return noZombiesAlive;
        }
        return false;
    }

    @Override
    public String sunMaking() {
        // 🌟 طبق تصویر: در این مینی‌گیم خورشید از آسمان نمی‌افتد!
        // بنابراین این متد باید خالی برگردد.
        return "";
    }

    @Override
    public void onTick() {
        // 🌟 اضافه کردن گردوی جدید به نوار نقاله (Conveyor Belt) با گذشت زمان
        int currentTick = GeneralApp.getInstance().getCurrentGameData().getElapsedTick();

        if (currentTick - lastPlantSpawnTick >= plantSpawnCooldown) {
            if (conveyorBelt.size() < MAX_CONVEYOR_CAPACITY) {
                conveyorBelt.add(generateRandomBowlingNut());
                lastPlantSpawnTick = currentTick;
            }
        }
    }

    @Override
    public void handleSurroundingEffect() {
        // افکت محیطی خاصی ندارد
    }

    // متد کمکی برای تولید تصادفی گردوها بر اساس شانس
    private BowlingWallNut generateRandomBowlingNut() {
        int chance = (int) (Math.random() * 100);
        if (chance < 60) {
            return new BowlingWallNut();        // 60% شانس گردوی معمولی
        } else if (chance < 85) {
            return new ExplotionalWallNut();    // 25% شانس گردوی انفجاری (گیلاسی)
        } else {
            return new BigWallNut();            // 15% شانس گردوی بزرگ
        }
    }

    protected void ensureInitialized() {
        if (livingThings == null && game.getCurrentGameData() != null) {
            livingThings = game.getCurrentGameData().getCurrentLivingThings();
        }
        if (currentWave == null && waves != null && !waves.isEmpty()) {
            currentWave = waves.get(0);
        }
    }
}
