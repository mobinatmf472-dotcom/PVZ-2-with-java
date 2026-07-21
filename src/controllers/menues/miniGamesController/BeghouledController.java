package controllers.menues.miniGamesController;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.messages.BeghouledErrors;
import models.enums.messages.BeghouledMessages;
import models.gameModels.BeghouledUpgrade;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameStrategies.miniGames.Beghouled;
import services.BeghouledBoardService;
import models.enums.messages.GameMenuMessages;


public class BeghouledController {

    private CurrentGameData currentGameData;

    private void refreshCurrentGame() {
        this.currentGameData = GeneralApp.getInstance().getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.getRamApp().setCurrentGame(currentGameData.getCurrGame());
        }
    }

    private boolean ensureActiveGame() {
        refreshCurrentGame();
        return currentGameData != null && currentGameData.getCurrGame() != null;
    }

    private Beghouled getStrategy() {
        if (currentGameData == null || currentGameData.getCurrGame() == null) return null;
        if (currentGameData.getCurrGame().getGameStrategy() instanceof Beghouled beghouled) return beghouled;
        return null;
    }

    private boolean isInsideBoard(int x, int y) {
        return x >= 0 && x < Game.PLAYABLE_COLS && y >= 0 && y < Game.ROWS;
    }

    // ==================== show map (مخصوص همین گیم) ====================

    public String showMap() {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        BeghouledBoardService board = strategy.getBoardService();

        Tile[][] grid = currentGameData.getGamePlay();
        if (grid == null) return GameMenuMessages.MAP_EMPTY.getFormatted();

        StringBuilder mapBuilder = new StringBuilder();
        mapBuilder.append("Current Game Map (Beghouled - Level ").append(strategy.getLevel()).append("):\n");
        mapBuilder.append("Matches: ").append(strategy.getMatchesMade()).append("/").append(strategy.getTargetMatches())
                .append(" | Beghouled suns: ").append(strategy.getBeghouledSuns()).append("\n");
        mapBuilder.append("(# = crater | Z = zombie | _ = empty | P=Peashooter R=Repeater G=Mega Gatling Pea ")
                .append("W=Wall-nut T=Tall-nut C=Cabbage-pult M=Melon-pult N=Winter Melon S=Snow Pea K=Kernel-pult B=Bonk Choy X=Cactus)\n");
        mapBuilder.append("The last column shown with ( ) is the zombie spawn column, not part of the puzzle board.\n");

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                Tile tile = grid[row][col];
                StringBuilder cellBuilder = new StringBuilder();

                if (tile != null && tile.hasCrater()) cellBuilder.append("#");

                Plant plant = board.livingPlantAt(row, col);
                if (plant != null) cellBuilder.append(plantSymbol(plant.getPlantType()));

                if (hasLivingZombieAt(row, col)) cellBuilder.append("Z");

                String cell = (cellBuilder.length() == 0) ? "_" : cellBuilder.toString();
                cell = String.format("%-3s", cell);

                if (col >= Game.PLAYABLE_COLS) mapBuilder.append("(").append(cell).append(") ");
                else mapBuilder.append("[").append(cell).append("] ");
            }
            mapBuilder.append("\n");
        }
        return mapBuilder.toString();
    }

    private boolean hasLivingZombieAt(int row, int col) {
        for (Zombie zombie : currentGameData.getZombies()) {
            if (zombie != null && zombie.getHp() > 0 && zombie.getRow() == row && zombie.getColumn() == col) {
                return true;
            }
        }
        return false;
    }

    private String plantSymbol(PlantType type) {
        switch (type) {
            case PEASHOOTER: return "P";
            case REPEATER: return "R";
            case MEGA_GATLING_PEA: return "G";
            case WALL_NUT: return "W";
            case TALL_NUT: return "T";
            case CABBAGE_PULT: return "C";
            case MELON_PULT: return "M";
            case WINTER_MELON: return "N";
            case SNOW_PEA: return "S";
            case KERNEL_PULT: return "K";
            case BONK_CHOY: return "B";
            case CACTUS: return "X";
            default: return type.getPlantName().substring(0, 1).toUpperCase();
        }
    }

    // ==================== جابه‌جایی گیاه ====================

    /** x = ستون، y = سطر (مطابق قرارداد بقیه دستورهای پروژه) */
    public String swapPlants(int x1, int y1, int x2, int y2) {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        BeghouledBoardService board = strategy.getBoardService();

        if (!isInsideBoard(x1, y1)) return BeghouledErrors.INVALID_LOCATION.getFormatted(x1, y1);
        if (!isInsideBoard(x2, y2)) return BeghouledErrors.INVALID_LOCATION.getFormatted(x2, y2);
        if (Math.abs(x1 - x2) + Math.abs(y1 - y2) != 1) return BeghouledErrors.TILES_NOT_ADJACENT.getFormatted();
        if (board.hasCrater(y1, x1)) return BeghouledErrors.TILE_HAS_CRATER.getFormatted(x1, y1);
        if (board.hasCrater(y2, x2)) return BeghouledErrors.TILE_HAS_CRATER.getFormatted(x2, y2);
        if (board.livingPlantAt(y1, x1) == null) return BeghouledErrors.NO_PLANT_ON_TILE.getFormatted(x1, y1);
        if (board.livingPlantAt(y2, x2) == null) return BeghouledErrors.NO_PLANT_ON_TILE.getFormatted(x2, y2);

        // 🌟 طبق معماری پروژه، زمان فقط با دستور advance time می‌گذرد: سواپ همین الان انجام
        // نمی‌شود، در صف می‌رود و بعد از SWAP_RESOLVE_TICKS تیک (مجموع advance time ها) مچ چک می‌شود.
        if (strategy.hasPendingSwap()) {
            return BeghouledErrors.SWAP_ALREADY_PENDING.getFormatted(strategy.getPendingSwapTicksLeft());
        }
        strategy.queueSwap(y1, x1, y2, x2);
        return BeghouledMessages.SWAP_QUEUED.getFormatted(x1, y1, x2, y2, Beghouled.SWAP_RESOLVE_TICKS);
    }

    // ==================== ارتقا (دقیقا طبق بخش ارتقای داک Beghouled) ====================

    public String upgradePlant(String typeName) {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        BeghouledBoardService board = strategy.getBoardService();

        PlantType from = resolvePlantType(typeName);
        if (from == null) return BeghouledErrors.UNKNOWN_PLANT_TYPE.getFormatted(typeName == null ? "" : typeName.trim());

        BeghouledUpgrade rule = strategy.getUpgradeTable().get(from);
        if (rule == null) {
            return BeghouledErrors.NOT_UPGRADABLE.getFormatted(from.getPlantName(), strategy.getBeghouledSuns());
        }

        if (board.countPlantsOfType(from) == 0) {
            return BeghouledErrors.NO_PLANTS_TO_UPGRADE.getFormatted(from.getPlantName(), strategy.getBeghouledSuns());
        }

        // شکست به خاطر کمبود خورشید: میزان خورشید فعلی حتما در پیام می‌آید
        if (!strategy.spendBeghouledSuns(rule.getSunCost())) {
            return BeghouledErrors.NOT_ENOUGH_SUN.getFormatted(
                    from.getPlantName(), rule.getTo().getPlantName(), rule.getSunCost(), strategy.getBeghouledSuns());
        }

        // طبق داک: همه گیاهان هم‌نوع داخل زمین یکجا تبدیل می‌شوند
        int count = board.transformAll(from, rule.getTo());

        StringBuilder result = new StringBuilder();
        result.append(BeghouledMessages.UPGRADE_DONE.getFormatted(
                count, from.getPlantName(), rule.getTo().getPlantName(), rule.getSunCost(), strategy.getBeghouledSuns()));

        // اگر تبدیل گروهی خودش مچ ساخت، مثل مچ عادی حل می‌شود
        result.append(board.resolveExistingMatches());
        return result.toString();
    }

    private PlantType resolvePlantType(String raw) {
        if (raw == null) return null;
        String normalized = raw.trim().toLowerCase().replaceAll("[\\s_\\-]+", "");
        if (normalized.isEmpty()) return null;
        for (PlantType type : PlantType.values()) {
            if (type.name().toLowerCase().replaceAll("[\\s_\\-]+", "").equals(normalized)) return type;
            if (type.getPlantName().toLowerCase().replaceAll("[\\s_\\-]+", "").equals(normalized)) return type;
        }
        return null;
    }

    // ==================== نمایش وضعیت ====================

    /** خورشیدهای Beghouled جدا از خورشیدهای عادی بازی هستند */
    public String showSunAmount() {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        return BeghouledMessages.SUN_AMOUNT.getFormatted(strategy.getBeghouledSuns());
    }

    public String showProgress() {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();

        int zombiesOnLawn = 0;
        for (Zombie zombie : currentGameData.getZombies()) {
            if (zombie != null && zombie.getHp() > 0) zombiesOnLawn++;
        }
        String progress = BeghouledMessages.PROGRESS.getFormatted(
                strategy.getMatchesMade(), strategy.getTargetMatches(), strategy.getBeghouledSuns(), zombiesOnLawn);
        if (strategy.hasPendingSwap()) {
            int[] p = strategy.getPendingSwapCoords();
            progress += BeghouledMessages.PENDING_SWAP_STATUS.getFormatted(
                    p[1], p[0], p[3], p[2], strategy.getPendingSwapTicksLeft());
        }
        return progress;
    }

    // ارتقای مخصوص همین مرحله
    public String showUpgradeTable() {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();

        StringBuilder sb = new StringBuilder("=== Upgrade table (Level " + strategy.getLevel() + ") ===\n");
        sb.append(String.format("| %-15s | %-18s | %-8s |%n", "From", "To", "Sun cost"));
        sb.append("|-----------------|--------------------|----------|\n");
        for (BeghouledUpgrade upgrade : strategy.getUpgradeTable().values()) {
            sb.append(String.format("| %-15s | %-18s | %-8d |%n",
                    upgrade.getFrom().getPlantName(), upgrade.getTo().getPlantName(), upgrade.getSunCost()));
        }
        sb.append("Usage: upgrade plant -t <plant name>  (upgrades ALL plants of that type on the board)\n");
        return sb.toString();
    }

    // ==================== دستورهای دیباگ ====================

    public String cheatAddSuns(int count) {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        strategy.addBeghouledSuns(count);
        return BeghouledMessages.CHEAT_SUNS_ADDED.getFormatted(count, strategy.getBeghouledSuns());
    }

    public String cheatAddMatches(int count) {
        if (!ensureActiveGame()) return BeghouledErrors.NO_ACTIVE_GAME.getFormatted();
        Beghouled strategy = getStrategy();
        if (strategy == null) return BeghouledErrors.NOT_BEGHOULED_MODE.getFormatted();
        strategy.addMatches(count);
        return BeghouledMessages.CHEAT_MATCHES_ADDED.getFormatted(
                count, strategy.getMatchesMade(), strategy.getTargetMatches());
    }
}
