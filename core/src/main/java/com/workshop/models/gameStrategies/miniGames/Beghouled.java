package com.workshop.models.gameStrategies.miniGames;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.messages.BeghouledMessages;
import com.workshop.models.gameModels.BeghouledUpgrade;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.NormalGame;
import com.workshop.services.BeghouledBoardService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Beghouled extends NormalGame {

    private static final int[] TARGET_MATCHES = {10, 15, 20};

    public static final int SUN_VALUE = 50;

    public static final int STARTING_SUNS = 500;

    private final int level;
    private final BeghouledBoardService boardService;

    private final Map<PlantType, BeghouledUpgrade> upgradeTable = new LinkedHashMap<>();

    private int beghouledSuns = STARTING_SUNS;

    private int matchesMade = 0;

    private boolean victoryHandled = false;

    public static final float SWAP_RESOLVE_SECONDS = 10.0f;

    private int[] pendingSwap = null;

    private float pendingSwapSecondsLeft = 0;

    public Beghouled(Game game) {
        super(game);
        this.level = Math.max(1, Math.min(3, game.getChapterLevel()));
        this.boardService = new BeghouledBoardService(this);
        buildUpgradeTable();
    }

    public List<PlantType> getBoardPlantTypes() {
        switch (level) {
            case 1:
                return List.of(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.CABBAGE_PULT,
                        PlantType.SNOW_PEA, PlantType.KERNEL_PULT);
            case 2:
                return List.of(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.CABBAGE_PULT,
                        PlantType.BONK_CHOY, PlantType.CACTUS);
            default:
                return List.of(PlantType.PEASHOOTER, PlantType.WALL_NUT, PlantType.CABBAGE_PULT,
                        PlantType.SNOW_PEA, PlantType.BONK_CHOY);
        }
    }

    // جدول ارتقاهای مینی‌گیم بگولد را می‌سازد
    private void buildUpgradeTable() {
        switch (level) {
            case 1:
                addUpgrade(PlantType.PEASHOOTER, PlantType.REPEATER, 500);
                addUpgrade(PlantType.WALL_NUT, PlantType.TALL_NUT, 500);
                addUpgrade(PlantType.CABBAGE_PULT, PlantType.MELON_PULT, 1000);
                addUpgrade(PlantType.MELON_PULT, PlantType.WINTER_MELON, 750);
                break;
            case 2:
                addUpgrade(PlantType.PEASHOOTER, PlantType.REPEATER, 500);
                addUpgrade(PlantType.REPEATER, PlantType.MEGA_GATLING_PEA, 1500);
                addUpgrade(PlantType.WALL_NUT, PlantType.TALL_NUT, 500);
                addUpgrade(PlantType.CACTUS, PlantType.SNOW_PEA, 750);
                break;
            default:
                addUpgrade(PlantType.PEASHOOTER, PlantType.REPEATER, 500);
                addUpgrade(PlantType.REPEATER, PlantType.MEGA_GATLING_PEA, 1500);
                addUpgrade(PlantType.CABBAGE_PULT, PlantType.MELON_PULT, 1000);
                addUpgrade(PlantType.MELON_PULT, PlantType.WINTER_MELON, 750);
                addUpgrade(PlantType.WALL_NUT, PlantType.TALL_NUT, 500);
                break;
        }
    }

    private void addUpgrade(PlantType from, PlantType to, int sunCost) {
        upgradeTable.put(from, new BeghouledUpgrade(from, to, sunCost));
    }

    @Override
    public void setUpSurrounding() {
        boardService.fillInitialBoard(getBoardPlantTypes());
    }

    @Override
    public String sunMaking() {
        return "";
    }

    @Override
    public void onTick(float delta) {
        makeWavesEndless();
        tickPendingSwap(delta);
    }

    private void makeWavesEndless() {
        ensureInitialized();
        if (waves == null || currentWave == null) return;
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            int nextIndex = waves.size();
            waves.add(new Wave(200 + 50 * level + 50 * Math.min(nextIndex, 10), nextIndex));
        }
    }

    @Override
    // شرط برد مینی‌گیم بگولد را بررسی می‌کند
    public boolean checkWining() {
        ensureInitialized();
        if (matchesMade < getTargetMatches()) return false;

        if (!victoryHandled) {
            victoryHandled = true;

            CurrentGameData gameData = game.getCurrentGameData();
            if (gameData != null) {
                for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
                    if (zombie != null && zombie.getHp() > 0) {
                        zombie.takeDamageDirectly(zombie.getHp());
                    }
                }
                gameData.cleanupDeadEntities();
            }

            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.increasePassedMinigames();
        }
        return true;
    }

    public void onPlantDying(Plant plant) {
        if (plant == null || plant.getTile() == null) return;
        Tile tile = plant.getTile();
        if (tile.hasCrater()) return;

        tile.setCrater(true);
        CurrentGameData.postMessage(
                BeghouledMessages.CRATER_CREATED.getFormatted(tile.getCol(), tile.getRow()));

        boardService.ensureBoardHasMoves(null);
    }

    public int getLevel() {
        return level;
    }

    public int getTargetMatches() {
        return TARGET_MATCHES[level - 1];
    }

    public BeghouledBoardService getBoardService() {
        return boardService;
    }

    public Map<PlantType, BeghouledUpgrade> getUpgradeTable() {
        return upgradeTable;
    }

    public int getBeghouledSuns() {
        return beghouledSuns;
    }

    public void addBeghouledSuns(int amount) {
        this.beghouledSuns += Math.max(0, amount);
    }

    public boolean spendBeghouledSuns(int cost) {
        if (cost > beghouledSuns) return false;
        beghouledSuns -= cost;
        return true;
    }

    public int getMatchesMade() {
        return matchesMade;
    }

    public void addMatches(int count) {
        this.matchesMade += Math.max(0, count);
    }

    public boolean hasPendingSwap() {
        return pendingSwap != null;
    }

    public float getPendingSwapSecondsLeft() {
        return pendingSwapSecondsLeft;
    }

    public int[] getPendingSwapCoords() {
        return pendingSwap;
    }

    public void queueSwap(int row1, int col1, int row2, int col2) {
        pendingSwap = new int[]{row1, col1, row2, col2};
        pendingSwapSecondsLeft = SWAP_RESOLVE_SECONDS;
    }

    // جابه‌جایی در انتظار گیاه‌ها را هر فریم جلو می‌برد
    private void tickPendingSwap(float delta) {
        if (pendingSwap == null) return;
        pendingSwapSecondsLeft -= delta;
        if (pendingSwapSecondsLeft > 0) return;

        int r1 = pendingSwap[0], c1 = pendingSwap[1], r2 = pendingSwap[2], c2 = pendingSwap[3];
        pendingSwap = null;
        pendingSwapSecondsLeft = 0;

        if (boardService.hasCrater(r1, c1) || boardService.hasCrater(r2, c2)
                || boardService.livingPlantAt(r1, c1) == null || boardService.livingPlantAt(r2, c2) == null) {
            CurrentGameData.postMessage(BeghouledMessages.SWAP_CANCELLED.getFormatted(
                    c1, r1, c2, r2, "a tile no longer has a living plant (eaten by a zombie or turned into a crater)"));
            return;
        }

        String result = boardService.performSwap(r1, c1, r2, c2);
        if (result == null) {
            CurrentGameData.postMessage(BeghouledMessages.SWAP_CANCELLED.getFormatted(
                    c1, r1, c2, r2, "it would not make any 3-in-a-row match, so the plants were put back"));
            return;
        }
        CurrentGameData.postMessage(BeghouledMessages.SWAP_RESOLVED.getFormatted(c1, r1, c2, r2) + result);
    }
}
