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
    // تنها پیامی که مجاز است روی صفحه‌ی گرافیکی نشان داده شود: «موج اول/آخر داره میاد»
    private String pendingWaveAnnouncement = "";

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
    public void spawnZombies() {

        ensureInitialized();
        if (currentWave == null || livingThings == null) return;

        maybeStartFirstWave();
        if (!firstWaveStarted) return;

        maybeAdvanceToNextWave();
        maybeSpawnNextZombie();
    }

    // چند ثانیه‌ی جلوتر از رسیدنِ واقعیِ موجِ اول، طبق درخواست کاربر یک‌بار پیامِ «موج اول/آخر
    // داره میاد» نشان داده می‌شود؛ خودِ شروعِ واقعیِ موج هنوز طبق همان آستانه‌ی ۳۰ ثانیه‌ای اتفاق می‌افتد
    private static final float FIRST_WAVE_ANNOUNCE_LEAD_SECONDS = 2.0f;

    private void maybeStartFirstWave() {
        if (firstWaveStarted) return;

        float elapsedSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

        if (!firstWaveAnnounced && elapsedSeconds >= 15.0f - FIRST_WAVE_ANNOUNCE_LEAD_SECONDS) {
            firstWaveAnnounced = true;
            String announcement = (waves != null && waves.size() == 1)
                    ? GameMechanismMessages.FINAL_WAVE_COMING.getFormatted()
                    : GameMechanismMessages.FIRST_WAVE_COMING.getFormatted();
            pendingWaveAnnouncement = announcement;
        }

        if (elapsedSeconds < 15.0f) return;

        firstWaveStarted = true;
        CurrentGameData.getCurrentGameData().markFirstWaveStarted();
        lastZombieSpawnSeconds = CurrentGameData.getCurrentGameData().getElapsedTime() - 10000f;

        // خودِ شروعِ موج (برخلافِ پیش‌هشداری اولیه) دیگر روی صفحه نشان داده نمی‌شود
        // (میراثِ نسخه‌ی ترمینالی)
        onWaveStart();
    }

    // اگر موج فعلی تمام شده باشد به موج بعدی می‌رود
    // آستانه‌ی هشدارِ موجِ آخر: بالاتر از آستانه‌ی واقعیِ عبور به موجِ بعد (۱/۴ جون) تا پیامِ
    // «موج آخر داره میاد» کمی زودتر از خودِ عبورِ واقعی نشان داده شود
    private static final float FINAL_WAVE_ANNOUNCE_HP_FACTOR = 0.35f;

    private void maybeAdvanceToNextWave() {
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
            pendingWaveAnnouncement = GameMechanismMessages.FINAL_WAVE_COMING.getFormatted();
        }

        if (allHp <= currentWave.getAllHp() / 4 && currentWave.getIndex() + 1 < waves.size()) {
            currentWave = waves.get(currentWave.getIndex() + 1);

             lastZombieSpawnSeconds = CurrentGameData.getCurrentGameData().getElapsedTime() - 10000f;

            // خودِ شروعِ موج (برخلافِ پیش‌هشداری) دیگر روی صفحه نشان داده نمی‌شود
            onWaveStart();
        }
    }

    // اگر زمانش رسیده باشد زامبی بعدی موج را اسپاون می‌کند
    private void maybeSpawnNextZombie() {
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
        // پیامِ اسپاونِ زامبی دیگر روی صفحه نشان داده نمی‌شود (میراثِ نسخه‌ی ترمینالی)

        onZombieEntering(zombie);

        this.game.getCurrentGameData().spawnZombie(zombie);
    }

    private int rollZombieSpawnCooldown() {
        return (int) Math.max(1, Math.round((150 + Math.random() * 50) * GeneralApp.difficultyDecreaseFactor()));
    }

    protected boolean isLastWave() {
        ensureInitialized();
        return currentWave != null && currentWave.getIndex() + 1 == waves.size();
    }

    protected void onWaveStart() {
    }

    protected void onZombieEntering(Zombie zombie) {
    }

    @Override
    public boolean checkWining() {
        ensureInitialized();

        // هر دو حالت (عادی و Timed War) اول باید به همان شرطِ همیشگی برسند: موجِ آخر کامل
        // اسپاون شده و هیچ زامبیِ زنده‌ی غیرهیپنوتیزم‌شده‌ای روی زمین نمانده باشد
        if (!isAllWavesClearedAndBoardEmpty()) return false;

        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
            CurrentGameData gameData = game.getCurrentGameData();
            // اگر تا انتهای بازی، ماموریتِ Timed War (رسیدن به هدف در پنجره‌ی رولینگ) حتی
            // یک‌بار کامل نشده باشد، این دیگر برد نیست (checkLosing باخت را اعلام می‌کند)
            return gameData != null && gameData.isTimedWarMissionCompleted();
        }

        return true;
    }

    // موجِ آخر کامل اسپاون شده و هیچ زامبیِ زنده‌ی غیرهیپنوتیزم‌شده‌ای روی زمین نمانده؛ یعنی
    // بازی از نظرِ زامبی‌ها به انتها رسیده (چه در حالتِ عادی، چه در Timed War)
    private boolean isAllWavesClearedAndBoardEmpty() {
        if (currentWave == null) return false;
        if (currentWave.getIndex() + 1 != waves.size() || !currentWave.isAllSpwaned()) return false;

        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null || gameData.getZombies() == null) return false;
        for (Zombie zombie : gameData.getZombies()) {
            if (zombie != null && !zombie.isHypnotized() && zombie.getHp() > 0) return false;
        }
        return true;
    }

    @Override
    public String checkLosing() {
        ensureInitialized();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return null;

        // Timed War: اگر بازی از نظرِ زامبی‌ها به انتها رسیده (همه کشته شدند) ولی ماموریت
        // (رسیدن به هدف در پنجره‌ی رولینگ) هیچ‌وقت کامل نشده، باخت است — حتی اگر همه‌ی
        // زامبی‌ها کشته شده باشند
        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR
                && isAllWavesClearedAndBoardEmpty()
                && !gameData.isTimedWarMissionCompleted()) {
            return "Timed War failed! you cleared the level without killing "
                    + game.getTimedWarTargetKills() + " zombies within any "
                    + (int) game.getTimedWarDurationSeconds() + "-second window";
        }

        if (game.getSpecialLevelType() == SpecialLevelType.LOVE_YOUR_PLANTS
                && gameData.getPlantsLostCount() >= game.getMaxPlantLosses()) {
            return "you lost " + gameData.getPlantsLostCount() + " plants";
        }

        return null;
    }

    @Override
    public String consumeWaveAnnouncement() {
        String announcement = pendingWaveAnnouncement;
        pendingWaveAnnouncement = "";
        return announcement;
    }

    @Override
    // به‌صورت دوره‌ای خورشید از آسمان تولید می‌کند
    public void sunMaking() {
        if (game.getSpecialLevelType() == SpecialLevelType.NIGHT_OPS) {
            return;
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
            // پیامِ «خورشید داره می‌افتد» حذف شد؛ میراثِ نسخه‌ی ترمینالی بود و در گرافیک لازم نیست
        }
    }

    @Override
    public void onTick(float delta) {
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }
}
