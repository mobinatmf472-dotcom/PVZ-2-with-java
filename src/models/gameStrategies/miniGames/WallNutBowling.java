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

        maybeStartFirstWave(resultSpawn);
        // Until wave 1 has officially started, no zombie may spawn and no wave may advance
        if (!firstWaveStarted) return resultSpawn.toString();

        maybeAdvanceToNextWave(resultSpawn);
        maybeSpawnNextZombie(resultSpawn);

        return resultSpawn.toString();
    }

    /** once 300 ticks (30s) have passed, unlock wave 1 and print its message */
    private void maybeStartFirstWave(StringBuilder resultSpawn) {
        if (firstWaveStarted) return;
        if (CurrentGameData.getCurrentGameData().getElapsedTick() < 300) return;

        firstWaveStarted = true;
        CurrentGameData.getCurrentGameData().markFirstWaveStarted(); // quest "Quick Action": record first-wave start tick
        lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick(); // reset timer so the first zombie does not drop instantly

        resultSpawn.append("Wave 1 is coming\n");
    }

    /** when the current wave is fully spawned and weak enough, advance to the next wave */
    private void maybeAdvanceToNextWave(StringBuilder resultSpawn) {
        if (!currentWave.isAllSpwaned()) return;

        int allHp = 0;
        for (int i = 0; i < livingThings.size(); i++) {
            if (livingThings.get(i) instanceof Zombie) allHp += ((Zombie) livingThings.get(i)).getHp();
        }

        // guard: if this is the last wave there is no next wave (used to crash here)
        if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()) {
            currentWave = waves.get(currentWave.getIndex() + 1);
            resultSpawn.append("Wave " + (currentWave.getIndex() + 1) + " is coming\n");
        }
    }

    /** spawn one zombie of the current wave once the spawn cooldown has passed */
    private void maybeSpawnNextZombie(StringBuilder resultSpawn) {
        if (zombieSpawnCooldown <= 0) zombieSpawnCooldown = (int) (60 + Math.random() * 50); // rolled once, not every tick

        if (GeneralApp.getCurrentGameData().getElapsedTick() - lastZombieSpawnTick < zombieSpawnCooldown) return;

        lastZombieSpawnTick = CurrentGameData.getCurrentGameData().getElapsedTick();
        zombieSpawnCooldown = (int) (60 + Math.random() * 50); // new roll for the next spawn

        if (currentWave.getZombies().size() == 0) {
            currentWave.setAllSpwaned(true);
            return;
        }

        int index = (int) (Math.random() * 100) % currentWave.getZombies().size();

        Zombie zombie = currentWave.getZombies().get(index);
        currentWave.getZombies().remove(zombie);
        //to debug
        resultSpawn.append(zombie.getType().getZombieName()).append("\n");

        this.game.getCurrentGameData().spawnZombie(zombie);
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
