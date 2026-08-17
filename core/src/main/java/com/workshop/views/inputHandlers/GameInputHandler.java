package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.IZombieController;
import com.workshop.models.enums.messages.GameMechanismErrors;
import com.workshop.models.enums.messages.GameMenuMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.GameView;
import com.badlogic.gdx.math.Vector2;

/**
 * هندلر ورودی صفحه‌ی بازی.
 *
 * کلیک روی دکمه‌ها (پاکت‌های گیاه، بیل، غذای گیاه) حالا مستقیماً توسط
 * ClickListener های ویجت‌های اسکین‌دار در GameView مدیریت می‌شود؛ این کلاس فقط:
 *   - حالت تعامل فعلی (PLANT / SHOVEL / PLANT_FOOD) را نگه می‌دارد
 *   - کلیک روی خانه‌های زمین را به فراخوانی کنترلر تبدیل می‌کند
 *   - کلیک راست = لغو حالت فعلی
 *
 * GameView با خواندن getMode() نماد کنار نشانگر موس و هایلایت خانه‌ی هدف را رسم می‌کند.
 */
public class GameInputHandler extends InputAdapter {

    // اضافه شدن CONVEYOR_ITEM برای مینی‌گیم Wall-nut Bowling
    public enum Mode { NONE, PLANT, SHOVEL, PLANT_FOOD, VASE_HAND, ZOMBIE_HAND, CONVEYOR_ITEM }

    private final GameController gameController;
    private final GameView gameView;

    private Mode mode = Mode.NONE;
    private PlantType selectedPlantType = null;
    private ZombieType selectedZombieType = null;
    private int selectedConveyorIndex = -1; // نگه داشتن ایندکس کارت انتخاب شده از نوار نقاله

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

    public ZombieType getSelectedZombieType() {
        return selectedZombieType;
    }

    public int getSelectedConveyorIndex() {
        return selectedConveyorIndex;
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

    // توسط ClickListener ردیف کارت‌های زامبی در (I, Zombie) صدا زده می‌شود
    public void selectZombieHandZombie(ZombieType type) {
        if (mode == Mode.ZOMBIE_HAND && selectedZombieType == type) {
            clearMode();
            return;
        }
        selectedZombieType = type;
        mode = Mode.ZOMBIE_HAND;
    }

    // توسط ClickListener کارت‌های نوار نقاله در (Wall-nut Bowling) صدا زده می‌شود
    public void selectConveyorItem(int index) {
        if (mode == Mode.CONVEYOR_ITEM && selectedConveyorIndex == index) {
            clearMode();
            return;
        }
        selectedConveyorIndex = index;
        mode = Mode.CONVEYOR_ITEM;
    }

    // توسط ClickListener دکمه‌ی بیل در GameView صدا زده می‌شود
    public void toggleShovel() {
        mode = (mode == Mode.SHOVEL) ? Mode.NONE : Mode.SHOVEL;
        selectedPlantType = null;
        selectedZombieType = null;
        selectedConveyorIndex = -1;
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
        selectedZombieType = null;
        selectedConveyorIndex = -1;
    }

    public void clearMode() {
        mode = Mode.NONE;
        selectedPlantType = null;
        selectedZombieType = null;
        selectedConveyorIndex = -1; // ریست کردن ایندکس نوار نقاله
    }

    // فقط کلیک روی خانه‌های زمین و کلیک راست (لغو حالت) به این InputAdapter می‌رسد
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
            if (gameController.collectSunAt(tile[0], tile[1])) return true;
            if (gameController.collectPlantFoodAt(tile[0], tile[1])) return true;

            // خانه‌ی کوزه‌دار (Vase Breaker)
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

    // خطای «تایل وجود ندارد» یعنی کلیک روی محدوده‌ی خارج از بازی (مثلاً ستون فرضی
    // اسپاون زامبی یا هر نقطه‌ی خارج از صفحه‌ی ۹×۵) بوده؛ در این حالت، علاوه بر نمایش خطا،
    // باید از حالت فعلی (کاشت/بیل) هم خارج شویم، دقیقاً همان رفتاری که برای کاشت گیاه وجود دارد.
    private boolean isInvalidLocationError(String error) {
        return GameMechanismErrors.INVALID_LOCATION.getString().equals(error);
    }

    private void onBoardTileClicked(int row, int col) {
        switch (mode) {
            case PLANT: {
                String error = gameController.plantPlant(selectedPlantType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else {
                    gameView.showMessage(error);
                    if (isInvalidLocationError(error)) clearMode();
                }
                break;
            }
            case SHOVEL: {
                String error = gameController.pluckPlant(row, col);
                if (error == null || error.isEmpty()) clearMode();
                else {
                    gameView.showMessage(error);
                    if (isInvalidLocationError(error)) clearMode();
                }
                break;
            }
            case PLANT_FOOD: {
                String error = gameController.feedPlant(row, col);
                if (error == null || error.isEmpty()) clearMode();
                else {
                    gameView.showMessage(error);
                    if (isInvalidLocationError(error)) clearMode();
                }
                break;
            }
            case VASE_HAND: {
                String error = gameController.plantFromVaseHand(selectedPlantType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case ZOMBIE_HAND: {
                // استفاده مستقیم از gameController برای اسپاون زامبی (اصلاح شد)
                String error = (new IZombieController()).plantFromZombieHand(selectedZombieType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case CONVEYOR_ITEM: {
                // اجرای متد پرتاب گردوی بولینگ
                String error = gameController.plantBowlingWallNut(row, col, selectedConveyorIndex);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error); // نمایش اخطار مثل: You can only plant behind the red line
                break;
            }
            case NONE:
            default:
                break;
        }
    }
}
