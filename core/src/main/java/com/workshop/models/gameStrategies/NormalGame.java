package com.workshop.models.gameStrategies;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class NormalGame implements GameStrategy {
    protected Game game;
    protected ArrayList<Entity> livingThings;
    protected Tile[][] gamePlay;
    protected List<Wave> waves;
    protected int zombieSpawnCooldown;
    protected int spawnSunCooldown;
    protected Wave currentWave;
    protected int rowsCount = Game.ROWS;

    private float lastZombieSpawnSeconds = 0.5f;
    private float lastSunSpawnSeconds = 0;

    private boolean firstWaveStarted = false;
    // هر کدام از این دو پیامِ هشدار فقط یک‌بار در طولِ بازی نشان داده می‌شوند
    private boolean firstWaveAnnounced = false;
    private boolean finalWaveAnnounced = false;

    public NormalGame(Game game) {
        this.game = game;
        this.gamePlay = game.getGameplay();
        this.waves = game.getWaves();
    }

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
    }

    @Override
    public String spawnZombies() {
        
      //  CurrentGameData.getCurrentGameData().spawnZombie(new Zombie(ZombieType.DEFAULT,500,100));
        ensureInitialized();
        if (currentWave == null || livingThings == null) return "";

        StringBuilder resultSpawn = new StringBuilder();

        maybeStartFirstWave(resultSpawn);
        if (!firstWaveStarted) return resultSpawn.toString();

        maybeAdvanceToNextWave(resultSpawn);
        maybeSpawnNextZombie(resultSpawn);

        return resultSpawn.toString();
    }

    // چند ثانیه‌ی جلوتر از رسیدنِ واقعیِ موجِ اول، طبق درخواست کاربر یک‌بار پیامِ «موج اول/آخر
    // داره میاد» نشان داده می‌شود؛ خودِ شروعِ واقعیِ موج هنوز طبق همان آستانه‌ی ۳۰ ثانیه‌ای اتفاق می‌افتد
    private static final float FIRST_WAVE_ANNOUNCE_LEAD_SECONDS = 5.0f;

    private void maybeStartFirstWave(StringBuilder resultSpawn) {
        if (firstWaveStarted) return;

        float elapsedSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

        if (!firstWaveAnnounced && elapsedSeconds >= 30.0f - FIRST_WAVE_ANNOUNCE_LEAD_SECONDS) {
            firstWaveAnnounced = true;
            if (waves != null && waves.size() == 1) {
                resultSpawn.append(GameMechanismMessages.FINAL_WAVE_COMING.getFormatted());
            } else {
                resultSpawn.append(GameMechanismMessages.FIRST_WAVE_COMING.getFormatted());
            }
        }

        if (elapsedSeconds < 30.0f) return;

        firstWaveStarted = true;
        CurrentGameData.getCurrentGameData().markFirstWaveStarted();
        lastZombieSpawnSeconds = CurrentGameData.getCurrentGameData().getElapsedTime() - 10000f;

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

    // اگر موج فعلی تمام شده باشد به موج بعدی می‌رود
    // آستانه‌ی هشدارِ موجِ آخر: بالاتر از آستانه‌ی واقعیِ عبور به موجِ بعد (۱/۴ جون) تا پیامِ
    // «موج آخر داره میاد» کمی زودتر از خودِ عبورِ واقعی نشان داده شود
    private static final float FINAL_WAVE_ANNOUNCE_HP_FACTOR = 0.35f;

    private void maybeAdvanceToNextWave(StringBuilder resultSpawn) {
        if (!currentWave.isAllSpwaned()) return;

        int allHp = 0;
        for (int index = 0; index < livingThings.size(); index++) {
            if (livingThings.get(index) instanceof Zombie) allHp += ((Zombie) livingThings.get(index)).getHp();
        }

        // هشدارِ کوتاه، کمی قبل از واقعاً عبور به موجِ آخر (طبق درخواست کاربر)
        boolean nextWaveIsFinal = currentWave.getIndex() + 2 == waves.size();
        if (!finalWaveAnnounced && nextWaveIsFinal
                && allHp <= currentWave.getAllHp() * FINAL_WAVE_ANNOUNCE_HP_FACTOR) {
            finalWaveAnnounced = true;
            resultSpawn.append(GameMechanismMessages.FINAL_WAVE_COMING.getFormatted());
        }

        if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()) {
            currentWave = waves.get(currentWave.getIndex() + 1);

             lastZombieSpawnSeconds = CurrentGameData.getCurrentGameData().getElapsedTime() - 10000f;


            if (currentWave.getIndex() + 1 == waves.size()) {
                resultSpawn.append(GameMechanismMessages.FINAL_WAVE_CAME.getFormatted());
            } else {
                resultSpawn.append(GameMechanismMessages.WAVE_STARTED.getFormatted(currentWave.getIndex() + 1));
            }

            String waveStartMessage = onWaveStart();
            if (waveStartMessage != null) resultSpawn.append(waveStartMessage);
        }
    }

    // اگر زمانش رسیده باشد زامبی بعدی موج را اسپاون می‌کند
    private void maybeSpawnNextZombie(StringBuilder resultSpawn) {
        if (zombieSpawnCooldown <= 0) zombieSpawnCooldown = rollZombieSpawnCooldown();

        if (GeneralApp.getCurrentGameData().getElapsedTime() - lastZombieSpawnSeconds < zombieSpawnCooldown / 10.0f) return;

        lastZombieSpawnSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();
        zombieSpawnCooldown = rollZombieSpawnCooldown();

        if (currentWave.getZombies().size() == 0) {
            currentWave.setAllSpwaned(true);
            return;
        }

        int index = (int) (Math.random() * 100) % currentWave.getZombies().size();

        Zombie zombie = currentWave.getZombies().get(index);
        currentWave.getZombies().remove(zombie);
        resultSpawn.append(GameMechanismMessages.ZOMBIE_SPAWNED.getFormatted(
                zombie.getType().getZombieName(),
                currentWave.getIndex() + 1,
                zombie.getRow(),
                zombie.getCost()));

        String enterMessage = onZombieEntering(zombie);
        if (enterMessage != null && !enterMessage.isEmpty()) resultSpawn.append(enterMessage);

        this.game.getCurrentGameData().spawnZombie(zombie);
    }

    private int rollZombieSpawnCooldown() {
        return (int) Math.max(1, Math.round((60 + Math.random() * 50) * GeneralApp.difficultyDecreaseFactor()));
    }

    protected boolean isLastWave() {
        ensureInitialized();
        return currentWave != null && currentWave.getIndex() + 1 == waves.size();
    }

    protected String onWaveStart() {
        return "";
    }

    protected String onZombieEntering(Zombie zombie) {
        return "";
    }

    @Override
    public boolean checkWining() {
        ensureInitialized();

        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
            CurrentGameData gameData = game.getCurrentGameData();
            return gameData != null && gameData.getKilledZombies() >= game.getTimedWarTargetKills();
        }

        if (currentWave == null) return false;
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            CurrentGameData gameData = game.getCurrentGameData();
            if (gameData == null || gameData.getZombies() == null) return false;
            for (Zombie zombie : gameData.getZombies()) {
                if (zombie != null && !zombie.isHypnotized() && zombie.getHp() > 0) return false;
            }
            return true;
        }
        return false;
    }

    @Override
    public String checkLosing() {
        ensureInitialized();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return null;

        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR
                && gameData.getElapsedTime() >= game.getTimedWarDurationSeconds()
                && gameData.getKilledZombies() < game.getTimedWarTargetKills()) {
            return "Timed War failed! you killed " + gameData.getKilledZombies()
                    + "/" + game.getTimedWarTargetKills() + " zombies in time";
        }

        if (game.getSpecialLevelType() == SpecialLevelType.LOVE_YOUR_PLANTS
                && gameData.getPlantsLostCount() >= game.getMaxPlantLosses()) {
            return "you lost " + gameData.getPlantsLostCount() + " plants";
        }

        return null;
    }

    @Override
    // به‌صورت دوره‌ای خورشید از آسمان تولید می‌کند
    public String sunMaking() {
        if (game.getSpecialLevelType() == SpecialLevelType.NIGHT_OPS) {
            return "";
        }

        float elapsedSeconds = GeneralApp.getCurrentGameData().getElapsedTime();
        int elapsedTick = (int) (elapsedSeconds * 10.0f);
        int baseSunCooldown = (int) Math.max(60 + elapsedTick / 20.0, 120);
        double sunDropSlowdown = GeneralApp.difficultyIncreaseFactor();
        double gameSpeedUp = GeneralApp.difficultyIncreaseFactor();
        this.spawnSunCooldown = (int) Math.max(1, Math.round(baseSunCooldown * sunDropSlowdown / gameSpeedUp));

        if (elapsedSeconds - lastSunSpawnSeconds >= spawnSunCooldown / 10.0f) {
            lastSunSpawnSeconds = elapsedSeconds;
            int yPosition = (int) (Math.random() * 100) % Game.PLAYABLE_COLS;
            int xPosition = (int) (Math.random() * 100) % rowsCount;
            Tile[][] tiles = GeneralApp.getCurrentGameData().getGamePlay();

            int type = (int) (Math.random() * 1000) % 20;
            Sun sun = new Sun();
            sun.setTile(tiles[xPosition][yPosition]);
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
    public void onTick(float delta) {
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }
}
