package models.gameStrategies.miniGames;

import models.Game;
import models.GeneralApp;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.bowlingWallNut.BigWallNut;
import models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.List;

public class WallNutBowling implements GameStrategy {
    private Game game;
    private ArrayList<Entity> livingThings;
    private List<Wave> waves;
    private Wave currentWave;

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
        // منطق اسپاون زامبی‌ها (دقیقاً مشابه NormalGame اما برای بولینگ)
        if (currentWave.isAllSpwaned()) {
            int allHp = 0;
            for (Entity e : livingThings) {
                if (e instanceof Zombie) allHp += ((Zombie) e).getHp();
            }

            if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()){
                currentWave = waves.get(currentWave.getIndex() + 1);
            }
        }

        int currentTick = GeneralApp.getInstance().getCurrentGameData().getElapsedTick();
        if (currentTick - lastZombieSpawnTick >= zombieSpawnCooldown && !currentWave.getZombies().isEmpty()) {
            int index = (int) (Math.random() * currentWave.getZombies().size());
            Zombie zombie = currentWave.getZombies().get(index);
            currentWave.getZombies().remove(zombie);

            if (currentWave.getZombies().isEmpty()) currentWave.setAllSpwaned(true);

            this.game.getCurrentGameData().spawnZombie(zombie);
            lastZombieSpawnTick = currentTick;
            return "A zombie spawned in Wall-nut Bowling!\n";
        }
        return "";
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
}