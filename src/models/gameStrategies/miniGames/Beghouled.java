package models.gameStrategies.miniGames;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.messages.BeghouledMessages;
import models.gameModels.BeghouledUpgrade;
import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameStrategies.NormalGame;
import services.BeghouledBoardService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * استراتژی مینی‌گیم Beghouled (ترکیب سه‌تایی) — طبق داک:
 * - کل زمین اول بازی با گیاهان تصادفی پر می‌شود (بدون مچ آماده).
 * - خورشید آسمانی نداریم؛ خورشید فقط از مچ‌ها به دست می‌آید و جدا از خورشید عادی است.
 * - مچ kتایی = (k-2) خورشید ۵۰تایی؛ مچ زنجیره‌ای (بعد از پر شدن تصادفی) یک خورشید بونوس دارد.
 * - خورده شدن گیاه توسط زامبی = چاله؛ دیگر هیچ‌چیز آنجا قرار نمی‌گیرد.
 * - برد = رسیدن به تعداد مچ هدف (هر مرحله بیشتر)؛ بعد همه زامبی‌های زمین نابود می‌شوند.
 * - موج زامبی‌ها بی‌پایان ادامه دارد تا بازیکن به هدف برسد یا ببازد.
 */
public class Beghouled extends NormalGame {

    /** تعداد مچ هدف هر مرحله (مرحله ۱ تا ۳) */
    private static final int[] TARGET_MATCHES = {10, 15, 20};

    /** ارزش هر خورشید Beghouled طبق داک */
    public static final int SUN_VALUE = 50;

    /** خورشید شروع بازی — به اندازه یک ارتقای معمولی تا بازیکن از همان اول استراتژی داشته باشد */
    public static final int STARTING_SUNS = 500;

    private final int level;
    private final BeghouledBoardService boardService;

    /** جدول ارتقای مخصوص همین مرحله (LinkedHashMap تا ترتیب نمایش جدول حفظ شود) */
    private final Map<PlantType, BeghouledUpgrade> upgradeTable = new LinkedHashMap<>();

    /** خورشیدهای Beghouled — کاملا جدا از sunAmount عادی CurrentGameData */
    private int beghouledSuns = STARTING_SUNS;

    private int matchesMade = 0;

    /** گارد تا کارهای لحظه برد (نابودی زامبی‌ها + شمارنده پلیر) فقط یک بار انجام شود */
    private boolean victoryHandled = false;

    // ==================== سواپ در انتظار (زمان فقط با دستور advance time می‌گذرد) ====================

    /** چند تیک از advance time باید بگذرد تا سواپ انجام و مچ چک شود (هماهنگ با تایم اسپاون زامبی‌ها) */
    public static final int SWAP_RESOLVE_TICKS = 100;

    /** سواپ در انتظار: {row1, col1, row2, col2} — null یعنی سواپی در صف نیست */
    private int[] pendingSwap = null;

    /** چند تیک دیگر تا resolve شدن سواپ در انتظار مانده است */
    private int pendingSwapTicksLeft = 0;

    public Beghouled(Game game) {
        super(game);
        this.level = Math.max(1, Math.min(3, game.getChapterLevel()));
        this.boardService = new BeghouledBoardService(this);
        buildUpgradeTable();
    }

    // ==================== تنظیمات هر مرحله ====================

    /**
     * گیاهان تصادفی تخته هر مرحله (طبق داک: گیاهان مراحل کمی با هم فرق دارند).
     * نکته مهم: فقط گیاهان بدون طول عمر (lifespan) انتخاب شده‌اند تا مرگ طبیعی شروم‌ها
     * به اشتباه چاله نسازد (چاله فقط برای خورده شدن توسط زامبی است).
     */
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

    /**
     * جدول ارتقا طبق خواسته داک:
     * - حداقل یک ارتقای دو مرحله‌ای (Cabbage-pult -> Melon-pult -> Winter Melon یا Repeater -> Mega Gatling Pea)
     * - ارتقا برای حداقل سه گیاه متفاوت در هر مرحله
     * - ارتقاهای مراحل کمی با هم فرق دارند
     */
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

    // ==================== چرخه بازی ====================

    /** پر کردن کل زمین با گیاهان تصادفی در شروع بازی (طبق داک) */
    @Override
    public void setUpSurrounding() {
        boardService.fillInitialBoard(getBoardPlantTypes());
    }

    /** در Beghouled خورشید آسمانی نداریم؛ خورشید فقط از مچ‌ها به دست می‌آید */
    @Override
    public String sunMaking() {
        return "";
    }

    /** موج‌ها بی‌پایان ادامه دارند: تا رسیدن به هدف، همیشه موج بعدی در راه است */
    @Override
    public void onTick() {
        makeWavesEndless();
        tickPendingSwap();
    }

    private void makeWavesEndless() {
        ensureInitialized();
        if (waves == null || currentWave == null) return;
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            int nextIndex = waves.size();
            waves.add(new Wave(200 + 50 * level + 50 * Math.min(nextIndex, 10), nextIndex));
        }
    }

    /**
     * شرط برد طبق داک: رسیدن به تعداد مچ هدف مرحله.
     * در لحظه برد همه زامبی‌های داخل زمین نابود می‌شوند و شمارنده
     * مینی‌گیم‌های پاس‌شده پلیر (مثل بقیه مینی‌گیم‌ها) زیاد می‌شود.
     */
    @Override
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

    /**
     * هوک مرگ گیاه (از Plant.dying صدا زده می‌شود):
     * طبق داک اگر زامبی گیاهی را بخورد، جای آن چاله می‌شود و دیگر هیچ گیاهی
     * آنجا قرار نمی‌گیرد. پیام چاله با postMessage در خروجی همان تیک نمایش داده می‌شود.
     * نکته: حذف گیاهان توسط مچ/ارتقا از unregisterEntity استفاده می‌کند نه dying،
     * پس فقط خورده شدن واقعی توسط زامبی به اینجا می‌رسد.
     */
    @Override
    public void onPlantDying(Plant plant) {
        if (plant == null || plant.getTile() == null) return;
        Tile tile = plant.getTile();
        if (tile.hasCrater()) return;

        tile.setCrater(true);
        CurrentGameData.postMessage(
                BeghouledMessages.CRATER_CREATED.getFormatted(tile.getCol(), tile.getRow()));

        // اگر با ایجاد چاله دیگر هیچ حرکت مچ‌سازی ممکن نباشد، تخته ریست می‌شود (طبق داک)
        boardService.ensureBoardHasMoves(null);
    }

    // ==================== خورشیدها و مچ‌های Beghouled ====================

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

    /** خرج کردن خورشید برای ارتقا؛ اگر کافی نباشد false برمی‌گردد و چیزی کم نمی‌شود */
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

    // ==================== منطق سواپ در انتظار ====================

    public boolean hasPendingSwap() {
        return pendingSwap != null;
    }

    public int getPendingSwapTicksLeft() {
        return pendingSwapTicksLeft;
    }

    public int[] getPendingSwapCoords() {
        return pendingSwap;
    }

    /** ثبت سواپ در صف؛ مچ همین الان چک نمی‌شود، بلکه بعد از گذشتن SWAP_RESOLVE_TICKS تیک از advance time */
    public void queueSwap(int row1, int col1, int row2, int col2) {
        pendingSwap = new int[]{row1, col1, row2, col2};
        pendingSwapTicksLeft = SWAP_RESOLVE_TICKS;
    }

    /** هر تیک advance time یکی کم می‌شود (از onTick)؛ با رسیدن به صفر، سواپ انجام و مچ چک می‌شود */
    private void tickPendingSwap() {
        if (pendingSwap == null) return;
        pendingSwapTicksLeft--;
        if (pendingSwapTicksLeft > 0) return;

        int r1 = pendingSwap[0], c1 = pendingSwap[1], r2 = pendingSwap[2], c2 = pendingSwap[3];
        pendingSwap = null;
        pendingSwapTicksLeft = 0;

        // در این فاصله ممکن است زامبی گیاه را خورده یا چاله ساخته باشد؛ دوباره چک می‌کنیم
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
