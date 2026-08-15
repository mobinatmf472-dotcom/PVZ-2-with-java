package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.IZombieController;
import com.workshop.models.enums.messages.GameMechanismErrors;
import com.workshop.models.enums.messages.GameMenuMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.GameView;

/**
 * هندلر ورودی صفحه‌ی بازی.
 *
 * کلیک روی دکمه‌ها (پاکت‌های گیاه، بیل، غذای گیاه) حالا مستقیماً توسط
 * ClickListener های ویجت‌های اسکین‌دار در GameView مدیریت می‌شود؛ این کلاس فقط:
 *   - حالت تعامل فعلی (PLANT / SHOVEL / PLANT_FOOD) را نگه می‌دارد
 *   - کلیک روی خانه‌های زمین را به فراخوانی کنترلر تبدیل می‌کند
 *   - کلیک راست = لغو حالت فعلی
 *
 * GameView با خواندن getMode()/getSelectedPlantType() نماد کنار نشانگر موس
 * و هایلایت خانه‌ی هدف را رسم می‌کند.
 */
public class GameInputHandler extends InputAdapter {

    public enum Mode { NONE, PLANT, SHOVEL, PLANT_FOOD, VASE_HAND, ZOMBIE_HAND }

    private final GameController gameController;
    private final GameView gameView;

    private Mode mode = Mode.NONE;
    private PlantType selectedPlantType = null;

    public GameInputHandler(GameController gameController, GameView gameView) {
        this.gameController = gameController;
        this.gameView = gameView;
    }

    public Mode getMode() {
        return mode;
    }

    public PlantType getSelectedPlantType() {
        return selectedPlantType;
    }

    // توسط ClickListener ویجت پاکت گیاه در GameView صدا زده می‌شود
    public void selectPlant(PlantType type) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || type == null) return;

        // کلیک مجدد روی گیاه انتخاب‌شده = لغو انتخاب
        if (mode == Mode.PLANT && selectedPlantType == type) {
            clearMode();
            return;
        }

        // اگر قابل‌کاشت نباشد (کول‌داون یا کمبود خورشید) خطای مناسب نمایش داده می‌شود (طبق داک)
        if (!gameView.isPlantableNow(type, gameData)) {
            if (!gameView.hasEnoughSunFor(type, gameData)) {
                gameView.showMessage(GameMechanismErrors.NOT_ENOUGH_SUN.getString());
            } else {
                gameView.showMessage(GameMechanismErrors.PLANT_ON_COOLDOWN.getString());
            }
            return;
        }

        selectedPlantType = type;
        mode = Mode.PLANT;
    }

    // توسط ClickListener ردیف «دست کوزه» (Vase Breaker) صدا زده می‌شود
    public void selectVaseHandPlant(PlantType type) {
        if (mode == Mode.VASE_HAND && selectedPlantType == type) {
            clearMode();
            return;
        }
        selectedPlantType = type;
        mode = Mode.VASE_HAND;
    }

    // توسط ClickListener دکمه‌ی بیل در GameView صدا زده می‌شود
    public void toggleShovel() {
        mode = (mode == Mode.SHOVEL) ? Mode.NONE : Mode.SHOVEL;
        selectedPlantType = null;
    }

    // توسط ClickListener دکمه‌ی غذای گیاه در GameView صدا زده می‌شود
    public void togglePlantFood() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null && gameData.getPlantFoodCount() <= 0) {
            gameView.showMessage(GameMenuMessages.NOT_ENOUGH_PLANT_FOOD.getFormatted());
            return;
        }
        mode = (mode == Mode.PLANT_FOOD) ? Mode.NONE : Mode.PLANT_FOOD;
        selectedPlantType = null;
    }

    public void clearMode() {
        mode = Mode.NONE;
        selectedPlantType = null;
    }

    // فقط کلیک روی خانه‌های زمین و کلیک راست (لغو حالت) به این InputAdapter می‌رسد؛
    // Stageِ Scene2D (که در InputMultiplexer قبل از این هندلر آمده) کلیک روی
    // پاکت‌ها و دکمه‌های بیل/غذا را زودتر مصرف می‌کند.
    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;

        // کلیک راست: لغو حالت فعلی و برگشت به نشانگر عادی
        if (button == Input.Buttons.RIGHT) {
            clearMode();
            return true;
        }
        if (button != Input.Buttons.LEFT) return false;

        Vector2 world = gameView.screenToWorld(screenX, screenY);

        // کلیک روی خانه‌های زمین
        int[] tile = gameView.worldToTile(world.x, world.y);
        if (tile != null) {
            // جمع‌کردن خورشید/غذای گیاهِ روی زمین همیشه اول بررسی می‌شود (مستقل از
            // حالت فعلی کاشت/بیل/غذا)، دقیقاً مثل بازی اصلی: کلیک روی خورشید یا
            // غذای گیاه، آن را از صفحه حذف و به شمارنده‌ی مربوطه اضافه می‌کند.
            // در صورت جمع‌شدن موفق، کلیک همینجا مصرف می‌شود و حالت فعلی دست‌نخورده می‌ماند
            if (gameController.collectSunAt(tile[0], tile[1])) return true;
            if (gameController.collectPlantFoodAt(tile[0], tile[1])) return true;

            // خانه‌ی کوزه‌دار (Vase Breaker): همیشه اول کوزه شکسته می‌شه، فارغ از حالت فعلی
            if (gameData.findTile(tile[0], tile[1]) != null
                    && gameData.findTile(tile[0], tile[1]).getVase() != null) {
                String error = gameController.breakVase(tile[0], tile[1]);
                if (error != null && !error.isEmpty()) gameView.showMessage(error);
                return true;
            }

            onBoardTileClicked(tile[0], tile[1]);
            return true;
        }

        // کلیک روی جای خالی: لغو حالت فعلی
        clearMode();
        return true;
    }

    private ZombieType selectedZombieType = null;

    public ZombieType getSelectedZombieType() {
        return selectedZombieType;
    }

    public void selectZombieHandZombie(ZombieType type) {
        if (mode == Mode.ZOMBIE_HAND && selectedZombieType == type) {
            clearMode();
            return;
        }
        selectedZombieType = type;
        mode = Mode.ZOMBIE_HAND;
    }

    private void onBoardTileClicked(int row, int col) {
        switch (mode) {
            case PLANT: {
                String error = gameController.plantPlant(selectedPlantType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case SHOVEL: {
                String error = gameController.pluckPlant(row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case PLANT_FOOD: {
                String error = gameController.feedPlant(row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case VASE_HAND: {
                String error = gameController.plantFromVaseHand(selectedPlantType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case ZOMBIE_HAND: {
                String error = (new IZombieController()).plantFromZombieHand(selectedZombieType, row, col); // متدِ بک‌اند
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }

            case NONE:
            default:
                break;
        }
    }
}
