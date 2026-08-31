package com.workshop.models.gameStrategies.miniGames;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.bowlingWallNut.BigWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameStrategies.GameStrategy;
import com.workshop.services.PlayerSessionService;

import java.util.ArrayList;
import java.util.List;

public class WallNutBowling implements GameStrategy {
    private Game game;
    private ArrayList<Entity> livingThings;
    private List<Wave> waves;
    private Wave currentWave;

    private boolean firstWaveStarted = false;

    private List<BowlingWallNut> conveyorBelt;
    private final int maxConveyorCapacity = 8;

    private int zombieSpawnCooldown = 100;
    private int plantSpawnCooldown = 50;
    private float lastZombieSpawnSeconds = 5.0f;
    private float lastPlantSpawnSeconds = 0;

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
    public void spawnZombies() {
        ensureInitialized();
        if (currentWave == null || livingThings == null || game.getCurrentGameData() == null) return;

        maybeStartFirstWave();
        if (!firstWaveStarted) return;

        maybeAdvanceToNextWave();
        maybeSpawnNextZombie();
    }

    private void maybeStartFirstWave() {
        if (firstWaveStarted) return;
        if (game.getCurrentGameData().getElapsedTime() < 30.0f) return;

        firstWaveStarted = true;
        game.getCurrentGameData().markFirstWaveStarted();
        lastZombieSpawnSeconds = game.getCurrentGameData().getElapsedTime();
    }

    private void maybeAdvanceToNextWave() {
        if (!currentWave.isAllSpwaned()) return;

        int allHp = 0;
        for (int index = 0; index < livingThings.size(); index++) {
            if (livingThings.get(index) instanceof Zombie) allHp += ((Zombie) livingThings.get(index)).getHp();
        }

        if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()) {
            currentWave = waves.get(currentWave.getIndex() + 1);
        }
    }

    // اگر زمانش رسیده باشد زامبی بعدی بولینگ را اسپاون می‌کند
    private void maybeSpawnNextZombie() {
        if (zombieSpawnCooldown <= 0) zombieSpawnCooldown = (int) (60 + Math.random() * 50);

        if (game.getCurrentGameData().getElapsedTime() - lastZombieSpawnSeconds < zombieSpawnCooldown / 10.0f) return;

        lastZombieSpawnSeconds = game.getCurrentGameData().getElapsedTime();
        zombieSpawnCooldown = (int) (60 + Math.random() * 50);

        if (currentWave.getZombies().size() == 0) {
            currentWave.setAllSpwaned(true);
            return;
        }

        int index = (int) (Math.random() * currentWave.getZombies().size());
        if (index >= currentWave.getZombies().size()) index = currentWave.getZombies().size() - 1;

        Zombie zombie = currentWave.getZombies().get(index);
        currentWave.getZombies().remove(zombie);

        normalizeSpawnPosition(zombie);
        this.game.getCurrentGameData().spawnZombie(zombie);
    }

    // تور ایمنی: هر زامبی از هر جایی که ساخته شده باشد، دقیقاً لبه‌ی راستِ زمین و در مرکزِ
    // ردیفِ خودش قرار می‌گیرد؛ این دقیقاً همان چیزی است که رندر و تایل برای دیدنِ زامبی لازم دارند.
    private void normalizeSpawnPosition(Zombie zombie) {
        if (zombie == null || zombie.getPosition() == null) return;

        int row = zombie.getRow();
        if (zombie.getPosition().y >= 0 && zombie.getPosition().y < Game.ROWS * 100f) {
            row = (int) (zombie.getPosition().y / 100f);
        }
        if (row < 0) row = 0;
        if (row > Game.ROWS - 1) row = Game.ROWS - 1;

        float spawnX = 9 * 100f + 50f;
        if (zombie.getPosition().x < 100f || zombie.getPosition().x > spawnX) {
            zombie.getPosition().x = spawnX;
        }
        zombie.getPosition().y = row * 100f + 50f;
        zombie.setRow(row);
    }

    @Override
    public boolean checkWining() {
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            boolean noZombiesAlive = true;
            for (Entity entity : livingThings) {
                if (entity instanceof Zombie && ((Zombie) entity).getHp() > 0) {
                    noZombiesAlive = false;
                    break;
                }
            }
            if(noZombiesAlive && GeneralApp.getCurrentPlayer() != null){
                GeneralApp.getCurrentPlayer().increasePassedMinigames();
                new PlayerSessionService().persistCurrentPlayer();
            }
            return noZombiesAlive;
        }
        return false;
    }

    @Override
    public void sunMaking() {
    }

    @Override
    public void onTick(float delta) {
        if (game.getCurrentGameData() == null) return;
        float currentSeconds = game.getCurrentGameData().getElapsedTime();

        if (currentSeconds - lastPlantSpawnSeconds >= plantSpawnCooldown / 10.0f) {
            if (conveyorBelt.size() < maxConveyorCapacity) {
                conveyorBelt.add(generateRandomBowlingNut());
                lastPlantSpawnSeconds = currentSeconds;
            }
        }
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }

    private BowlingWallNut generateRandomBowlingNut() {
        int chance = (int) (Math.random() * 100);
        if (chance < 60) {
            return new BowlingWallNut();
        } else if (chance < 85) {
            return new ExplotionalWallNut();
        } else {
            return new BigWallNut();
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
