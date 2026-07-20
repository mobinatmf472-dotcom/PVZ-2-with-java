package services;

import factories.PlantFactory;
import models.Game;
import models.enums.messages.BeghouledMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantType;
import models.gameStrategies.miniGames.Beghouled;

import java.util.ArrayList;
import java.util.List;

/**
 * سرویس تخته Beghouled — تمام منطق پازلی داک اینجاست:
 * پر کردن اولیه، جابه‌جایی، تشخیص مچ ۳+، خورشیددهی (k-2 خورشید + بونوس زنجیره)،
 * سقوط و پر شدن تصادفی، ریست تخته وقتی هیچ حرکتی نیست، و تبدیل گروهی برای ارتقا.
 * از توابع موجود پروژه استفاده می‌کند: PlantFactory.createNewPlant، CurrentGameData.spawnPlant/unregisterEntity/findTile.
 */
public class BeghouledBoardService {

    private final Beghouled strategy;
    private final PlantFactory plantFactory = new PlantFactory();

    public BeghouledBoardService(Beghouled strategy) {
        this.strategy = strategy;
    }

    private CurrentGameData gameData() {
        return CurrentGameData.getCurrentGameData();
    }

    private int rows() {
        return Game.ROWS;
    }

    private int cols() {
        return Game.PLAYABLE_COLS;
    }

    // ==================== دسترسی به تخته ====================

    /** گیاه زنده روی یک خانه (مستقیم از لیست سراسری گیاهان، چون لیست تایل هر تیک بازسازی می‌شود) */
    public Plant livingPlantAt(int row, int col) {
        CurrentGameData data = gameData();
        if (data == null) return null;
        for (Plant plant : data.getPlants()) {
            if (plant != null && plant.getRow() == row && plant.getColumn() == col && plant.getHp() > 0) {
                return plant;
            }
        }
        return null;
    }

    public PlantType typeAt(int row, int col) {
        Plant plant = livingPlantAt(row, col);
        return plant == null ? null : plant.getPlantType();
    }

    public boolean hasCrater(int row, int col) {
        CurrentGameData data = gameData();
        if (data == null) return false;
        Tile tile = data.findTile(row, col);
        return tile != null && tile.hasCrater();
    }

    // ==================== پر کردن اولیه و ریست ====================

    /** طبق داک: کل زمین اول بازی با گیاهان تصادفی پر می‌شود (بدون مچ آماده از اول) */
    public void fillInitialBoard(List<PlantType> types) {
        randomFillBoard(types);
        ensureBoardHasMoves(null);
    }

    /** پر کردن تصادفی همه خانه‌های خالی غیرچاله، بدون ساختن مچ آماده */
    private void randomFillBoard(List<PlantType> types) {
        PlantType[][] board = new PlantType[rows()][cols()];
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                if (hasCrater(row, col)) continue;
                if (livingPlantAt(row, col) != null) {
                    board[row][col] = typeAt(row, col);
                    continue;
                }
                PlantType chosen;
                int guard = 0;
                do {
                    chosen = types.get((int) (Math.random() * types.size()));
                } while (createsImmediateMatch(board, row, col, chosen) && ++guard < 50);
                board[row][col] = chosen;
                placeNewPlant(row, col, chosen);
            }
        }
    }

    private boolean createsImmediateMatch(PlantType[][] board, int row, int col, PlantType type) {
        return (col >= 2 && board[row][col - 1] == type && board[row][col - 2] == type)
                || (row >= 2 && board[row - 1][col] == type && board[row - 2][col] == type);
    }

    /** طبق داک: وقتی هیچ حرکت مچ‌سازی ممکن نیست، کل تخته با گیاهان تصادفی از نو چیده می‌شود */
    private void resetBoard() {
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                Plant plant = livingPlantAt(row, col);
                if (plant != null) removeBoardPlant(plant);
            }
        }
        randomFillBoard(strategy.getBoardPlantTypes());
    }

    /**
     * تضمین وجود حداقل یک حرکت مچ‌ساز؛ در غیر این صورت ریست تخته + اعلان.
     * اگر report=null باشد (مثلا وسط تیک بعد از ایجاد چاله) اعلان با postMessage خودکار چاپ می‌شود.
     */
    public void ensureBoardHasMoves(StringBuilder report) {
        int guard = 0;
        while (!hasAnyPossibleMove() && guard++ < 20) {
            resetBoard();
            String message = BeghouledMessages.BOARD_RESET.getFormatted();
            if (report != null) report.append(message);
            else CurrentGameData.postMessage(message);
        }
    }

    // ==================== ساخت/حذف گیاه (استفاده مجدد از کد پروژه) ====================

    public void placeNewPlant(int row, int col, PlantType type) {
        CurrentGameData data = gameData();
        if (data == null) return;
        Tile tile = data.findTile(row, col);
        if (tile == null || tile.hasCrater()) return;
        Plant plant = plantFactory.createNewPlant(type);
        if (plant == null) return;
        plant.setTile(tile);
        data.spawnPlant(plant);
    }

    public void removeBoardPlant(Plant plant) {
        CurrentGameData data = gameData();
        if (data == null || plant == null) return;
        if (plant.getTile() != null) plant.getTile().removePlant(plant);
        data.unregisterEntity(plant);
    }

    // ==================== جابه‌جایی ====================

    /**
     * جابه‌جایی دو گیاه همسایه. طبق داک جابه‌جایی فقط وقتی مجاز است که مچ بسازد؛
     * در غیر این صورت گیاهان برمی‌گردند و null برگشت داده می‌شود (کنترلر ارور می‌دهد).
     */
    public String performSwap(int row1, int col1, int row2, int col2) {
        Plant plant1 = livingPlantAt(row1, col1);
        Plant plant2 = livingPlantAt(row2, col2);
        if (plant1 == null || plant2 == null) return null;

        swapPlants(plant1, plant2);

        if (findAllMatches().isEmpty()) {
            swapPlants(plant1, plant2); // برگرداندن به حالت قبل
            return null;
        }

        StringBuilder report = new StringBuilder();
        report.append(BeghouledMessages.SWAP_DONE.getFormatted(col1, row1, col2, row2));
        report.append(resolveExistingMatches(false));
        return report.toString();
    }

    private void swapPlants(Plant plant1, Plant plant2) {
        Tile tile1 = plant1.getTile();
        Tile tile2 = plant2.getTile();
        if (tile1 == null || tile2 == null) return;
        tile1.removePlant(plant1);
        tile2.removePlant(plant2);
        plant1.setTile(tile2);
        plant2.setTile(tile1);
        tile2.addPlant(plant1);
        tile1.addPlant(plant2);
    }

    // ==================== تشخیص و حل مچ‌ها ====================

    /** یک ردیف مچ‌شده (حداقل ۳ گیاه هم‌نوع پشت سر هم) که لحظه تشخیص ثبت می‌شود */
    public static class Match {
        final List<Plant> plants;
        final PlantType type;

        Match(List<Plant> plants, PlantType type) {
            this.plants = plants;
            this.type = type;
        }
    }

    /** اسکن کامل تخته: همه ردیف‌های افقی و عمودی ۳+ هم‌نوع */
    public List<Match> findAllMatches() {
        List<Match> matches = new ArrayList<>();

        // افقی
        for (int row = 0; row < rows(); row++) {
            int col = 0;
            while (col < cols()) {
                PlantType type = typeAt(row, col);
                if (type == null) {
                    col++;
                    continue;
                }
                int end = col + 1;
                while (end < cols() && typeAt(row, end) == type) end++;
                if (end - col >= 3) {
                    List<Plant> run = new ArrayList<>();
                    for (int c = col; c < end; c++) run.add(livingPlantAt(row, c));
                    matches.add(new Match(run, type));
                }
                col = end;
            }
        }

        // عمودی
        for (int col = 0; col < cols(); col++) {
            int row = 0;
            while (row < rows()) {
                PlantType type = typeAt(row, col);
                if (type == null) {
                    row++;
                    continue;
                }
                int end = row + 1;
                while (end < rows() && typeAt(end, col) == type) end++;
                if (end - row >= 3) {
                    List<Plant> run = new ArrayList<>();
                    for (int r = row; r < end; r++) run.add(livingPlantAt(r, col));
                    matches.add(new Match(run, type));
                }
                row = end;
            }
        }
        return matches;
    }

    /** حل مچ‌های موجود روی تخته (مثلا بعد از ارتقا)؛ بار اول عادی، بارهای بعد زنجیره‌ای */
    public String resolveExistingMatches() {
        return resolveExistingMatches(false);
    }

    private String resolveExistingMatches(boolean firstBatchIsCascade) {
        StringBuilder report = new StringBuilder();
        boolean cascade = firstBatchIsCascade;
        int guard = 0;
        while (guard++ < 30) {
            List<Match> matches = findAllMatches();
            if (matches.isEmpty()) break;
            resolveMatches(matches, cascade, report);
            cascade = true; // مچ‌های بعدی حاصل پر شدن تصادفی هستند => بونوس زنجیره (طبق داک)
        }
        ensureBoardHasMoves(report);
        return report.toString();
    }

    /**
     * خورشیددهی طبق داک:
     * مچ ۳تایی = ۱ خورشید ۵۰تایی؛ مچ kتایی = (k-2) خورشید؛ مچ زنجیره‌ای یک خورشید اضافه.
     */
    private void resolveMatches(List<Match> matches, boolean cascade, StringBuilder report) {
        for (Match match : matches) {
            int size = match.plants.size();
            int suns = (size - 2) + (cascade ? 1 : 0);
            int sunValue = suns * Beghouled.SUN_VALUE;

            boolean wasBelowTarget = strategy.getMatchesMade() < strategy.getTargetMatches();
            strategy.addBeghouledSuns(sunValue);
            strategy.addMatches(1);

            BeghouledMessages message = cascade ? BeghouledMessages.CASCADE_MATCH : BeghouledMessages.MATCH_MADE;
            report.append(message.getFormatted(size, match.type.getPlantName(), suns, sunValue,
                    strategy.getBeghouledSuns(), strategy.getMatchesMade(), strategy.getTargetMatches()));

            if (wasBelowTarget && strategy.getMatchesMade() >= strategy.getTargetMatches()) {
                report.append(BeghouledMessages.TARGET_REACHED.getFormatted(strategy.getTargetMatches()));
            }

            for (Plant plant : match.plants) {
                if (plant != null) removeBoardPlant(plant);
            }
        }
        collapseAndRefill();
    }

    /**
     * جاذبه: گیاهان هر ستون به پایین‌ترین خانه‌های غیرچاله سقوط می‌کنند و خانه‌های
     * خالی‌مانده با گیاه تصادفی پر می‌شوند. طبق داک همین پر شدن تصادفی می‌تواند
     * مچ زنجیره‌ای بسازد (در حلقه resolveExistingMatches با بونوس حل می‌شود).
     */
    private void collapseAndRefill() {
        List<PlantType> types = strategy.getBoardPlantTypes();
        for (int col = 0; col < cols(); col++) {
            List<PlantType> stack = new ArrayList<>();
            for (int row = rows() - 1; row >= 0; row--) {
                Plant plant = livingPlantAt(row, col);
                if (plant != null) {
                    stack.add(plant.getPlantType());
                    removeBoardPlant(plant);
                }
            }
            int stackIndex = 0;
            for (int row = rows() - 1; row >= 0; row--) {
                if (hasCrater(row, col)) continue; // گیاهان از روی چاله رد می‌شوند ولی رویش نمی‌نشینند
                PlantType type = (stackIndex < stack.size())
                        ? stack.get(stackIndex++)
                        : types.get((int) (Math.random() * types.size()));
                placeNewPlant(row, col, type);
            }
        }
    }

    // ==================== بررسی وجود حرکت (شبیه‌سازی روی نوع‌ها، بدون جابه‌جایی واقعی) ====================

    public boolean hasAnyPossibleMove() {
        PlantType[][] board = snapshotBoard();
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                if (canSwapCreateMatch(board, row, col, row, col + 1)) return true;
                if (canSwapCreateMatch(board, row, col, row + 1, col)) return true;
            }
        }
        return false;
    }

    private PlantType[][] snapshotBoard() {
        PlantType[][] board = new PlantType[rows()][cols()];
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                board[row][col] = typeAt(row, col);
            }
        }
        return board;
    }

    private boolean canSwapCreateMatch(PlantType[][] board, int row1, int col1, int row2, int col2) {
        if (row2 >= rows() || col2 >= cols()) return false;
        if (board[row1][col1] == null || board[row2][col2] == null) return false;

        PlantType temp = board[row1][col1];
        board[row1][col1] = board[row2][col2];
        board[row2][col2] = temp;

        boolean makesMatch = makesMatchAt(board, row1, col1) || makesMatchAt(board, row2, col2);

        temp = board[row1][col1];
        board[row1][col1] = board[row2][col2];
        board[row2][col2] = temp;

        return makesMatch;
    }

    private boolean makesMatchAt(PlantType[][] board, int row, int col) {
        PlantType type = board[row][col];
        if (type == null) return false;
        int horizontal = 1 + lineCount(board, row, col, 0, -1, type) + lineCount(board, row, col, 0, 1, type);
        int vertical = 1 + lineCount(board, row, col, -1, 0, type) + lineCount(board, row, col, 1, 0, type);
        return horizontal >= 3 || vertical >= 3;
    }

    private int lineCount(PlantType[][] board, int row, int col, int dRow, int dCol, PlantType type) {
        int count = 0;
        int r = row + dRow;
        int c = col + dCol;
        while (r >= 0 && r < rows() && c >= 0 && c < cols() && board[r][c] == type) {
            count++;
            r += dRow;
            c += dCol;
        }
        return count;
    }

    // ==================== ارتقا ====================

    public int countPlantsOfType(PlantType type) {
        int count = 0;
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                if (typeAt(row, col) == type) count++;
            }
        }
        return count;
    }

    /** طبق داک: با پرداخت هزینه، «تمام» گیاهان هم‌نوع داخل زمین یکجا تبدیل می‌شوند */
    public int transformAll(PlantType from, PlantType to) {
        int count = 0;
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                Plant plant = livingPlantAt(row, col);
                if (plant != null && plant.getPlantType() == from) {
                    removeBoardPlant(plant);
                    placeNewPlant(row, col, to);
                    count++;
                }
            }
        }
        return count;
    }
}
