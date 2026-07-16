package models.gameStrategies.miniGames;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.GameStrategy;
import models.Vase;
import services.PlayerSessionService;

public class VaseBreaker implements GameStrategy {
    private Game game;

    public VaseBreaker(Game game) {
        this.game = game;
    }

    @Override
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();

        // قرار دادن کوزه‌ها در سمت راست زمین (ستون‌های ۵ تا ۹)
        for (int row = 0; row < 5; row++) {
            for (int col = 5; col < 10; col++) {
                Vase.Type type;
                int rand = (int) (Math.random() * 100);

                // توزیع منطقی‌تر: 10% غول، 20% گیاه، 70% عادی
                if (rand < 10) {
                    type = Vase.Type.GARGANTUAR_VASE;
                } else if (rand < 30) {
                    type = Vase.Type.PLANT_VASE;
                } else {
                    type = Vase.Type.NORMAL; // نوع معمولی پیش‌فرض
                }

                // پیدا کردن تایل مورد نظر و ست کردن کوزه در آن
                Tile tile = gameData.findTile(row, col);
                if (tile != null) {
                    tile.setVase(new Vase(type, row, col)); // فرض بر وجود متد setVase در کلاس Tile
                }
            }
        }
    }

    @Override
    public String spawnZombies() {
        // در مینی‌گیم کوزه‌شکنی، زامبی‌ها خودبه‌خود اسپاون نمی‌شوند!
        // آن‌ها فقط زمانی اسپاون می‌شوند که بازیکن کوزه‌ای را بشکند.
        return "";
    }

    @Override
    public boolean checkWining() {
        CurrentGameData data = game.getCurrentGameData();
        boolean allVasesBroken = true;

        // بررسی اینکه آیا هنوز کوزه‌ای در زمین باقی مانده است یا خیر
        for (Entity entity : data.getCurrentLivingThings()) {
            if (entity instanceof Vase) {
                allVasesBroken = false;
                break;
            }
        }

        // بررسی اینکه آیا همه زامبی‌ها کشته شده‌اند
        boolean noZombiesAlive = data.getZombies().isEmpty();

        // بازیکن زمانی برنده می‌شود که هیچ کوزه‌ای نمانده باشد و تمام زامبی‌ها مرده باشند
        boolean win =  allVasesBroken && noZombiesAlive;
        if(win){
            GeneralApp.getCurrentPlayer().increasePassedMinigames();
            new PlayerSessionService().persistCurrentPlayer();
            return win;
        }
        return false;
    }

    @Override
    public String sunMaking() {
        return ""; // خورشیدی از آسمان نمی‌افتد
    }

    @Override
    public void onTick() {
        // نیازی به لاجیک خاصی در اینجا نیست
    }

    @Override
    public void handleSurroundingEffect() {
        // نیازی به افکت محیطی نیست
    }
}
