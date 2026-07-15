package models;

import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.GameStrategyType;
import models.gameStrategies.miniGames.IZombie;
import models.gameStrategies.miniGames.VaseBreaker;
import models.gameStrategies.miniGames.WallNutBowling;
import models.enums.MenuMode;

import java.util.ArrayList;
import java.util.List;

public class MiniGameManager {
    private static MiniGameManager instance;
    private Game currentGame;

    private MiniGameManager() {}

    public static MiniGameManager getInstance() {
        if (instance == null) {
            instance = new MiniGameManager();
        }
        return instance;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    /** استارت مینی‌گیم کوزه‌شکن */
    public String startVaseBreaker() {
        // ۱. آماده‌سازی پارامترهای ورودی سازنده Game
        List<ZombieType> allowedZombies = new ArrayList<>();
        allowedZombies.add(ZombieType.GARGANTUAR); // افزودن زامبی گراگانتوار طبق ساختار بازی

        List<PlantType> allowedPlants = new ArrayList<>();
        List<Wave> waves = new ArrayList<>();

        // ۲. ساخت شیء بازی با سازنده جدید (فصل ۰، مرحله مینی‌گیم)
        // نکته: در صورتی که نام enum مینی‌گیم شما دقیقاً VASE_BREAKER نیست، آن را اصلاح کنید.
        Game game = new Game(allowedZombies, waves, 0, 0, GameStrategyType.VASE_BREAKER);
        CurrentGameData gameData = new CurrentGameData(game);

        // برقراری ارتباط دوطرفه بین مدل‌ها
        game.setCurrentGameData(gameData);
        gameData.setCurrGame(game);

        // ۳. دریافت استراتژی ساخته شده توسط سازنده Game و تنظیم محیط مینی‌گیم
        VaseBreaker strategy = (VaseBreaker) game.getGameStrategy();
        strategy.setUpSurrounding();

        // ثبت در دیتای سراسری اپلیکیشن
        this.currentGame = game;
        GeneralApp.getInstance().setCurrentGameData(gameData);

        // انتقال مستقیم بازیکن به حالت گیم‌پلی
        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
//            player.getRamApp().setCurrMenu(MenuMode.GAME_PLAY);
            player.getRamApp().setCurrentGame(game);
        }

        return "Entered Mini-Game: Vase Breaker!";
    }

    /** استارت مینی‌گیم بولینگ گردو */
    public String startWallNutBowling() {
        // ۱. ساخت موج زامبی‌ها پیش از صدا زدن سازنده Game (چون فیلد ستور موج در کلاس گیم وجود ندارد)
        List<Wave> waves = new ArrayList<>();
        Wave initialWave = new Wave(10000, 1);
        waves.add(initialWave);

        List<ZombieType> allowedZombies = new ArrayList<>();
        List<PlantType> allowedPlants = new ArrayList<>();

        // ۲. ساخت نمونه بازی با فرستادن اطلاعات کامل امواج زامبی به سازنده
        // نکته: در صورتی که نام enum مینی‌گیم بولینگ شما متفاوت است (مثلاً WALL_NUT_BOWLING یا WALLNUT_BOWLING)، آن را هماهنگ کنید.
        Game game = new Game(allowedZombies, waves, 0, 0, GameStrategyType.WALL_NUT_BOWLING);

        CurrentGameData gameData = new CurrentGameData(game);
        game.setCurrentGameData(gameData);

        // ۳. دریافت استراتژی ساخته شده توسط سازنده Game و تنظیم محیط مینی‌گیم
        WallNutBowling strategy = (WallNutBowling) game.getGameStrategy();
        strategy.setUpSurrounding();

        this.currentGame = game;
        GeneralApp.getInstance().setCurrentGameData(gameData);

        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
            player.getRamApp().setCurrentGame(game);
        }

        return "Entered Mini-Game: Wall-nut Bowling!";
    }

    public String startIZombie() {
        // ۱. انتخاب ۵ نوع زامبی مجاز برای این مرحله (از بین ۱۰ نوع کل پروژه به دلخواه)
        List<ZombieType> allowedZombies = new ArrayList<>();
        allowedZombies.add(ZombieType.ALLSTAR);
        allowedZombies.add(ZombieType.DEFAULT);
        allowedZombies.add(ZombieType.KING);
        allowedZombies.add(ZombieType.BUCKET_HEAD);
        allowedZombies.add(ZombieType.DODO);
        // فرض بر وجود زامبی پنجم مانند زامبی روزنامه‌خوان یا مشابه
        // allowedZombies.add(ZombieType.NEWSPAPER);

        List<PlantType> allowedPlants = new ArrayList<>(); // در این بازی گیاهی انتخاب نمی‌شود
        List<Wave> waves = new ArrayList<>(); // فاقد سیستم امواج کلاسیک زامبی‌ها

        // ۲. ساخت شیء بازی با سازنده جدید
        // نکته: مطمئن شوید انوم مینی‌گیم شما دقیقاً هم‌نام فیلد آخر است (مثلاً I_ZOMBIE)
        Game game = new Game(allowedZombies, waves, 0, 0, GameStrategyType.I_ZOMBIE);
        CurrentGameData gameData = new CurrentGameData(game);

        // برقراری ارتباط دوطرفه مدل‌ها
        game.setCurrentGameData(gameData);
        gameData.setCurrGame(game);

        // ۳. مقداردهی اولیه محیط بر اساس استراتژی من زامبی
        IZombie strategy = (IZombie) game.getGameStrategy();
        strategy.setUpSurrounding();

        // ثبت دیتای سراسری
        this.currentGame = game;
        GeneralApp.getInstance().setCurrentGameData(gameData);

        // ۴. انتقال مستقیم بازیکن به گیم‌پلی (بدون عبور از منوی انتخاب کارت گیاه)
        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
//            player.getRamApp().setCurrMenu(MenuMode.GAME_PLAY);
            player.getRamApp().setCurrentGame(game);
        }

        return "Entered Mini-Game: I, Zombie!";
    }
}