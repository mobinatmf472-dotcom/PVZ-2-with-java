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


public class GameInputHandler extends InputAdapter {


    public enum Mode {NONE, PLANT, SHOVEL, PLANT_FOOD, VASE_HAND, ZOMBIE_HAND, CONVEYOR_ITEM}

    private final GameController gameController;
    private final GameView gameView;

    private Mode mode = Mode.NONE;
    private PlantType selectedPlantType = null;
    private ZombieType selectedZombieType = null;
    private int selectedConveyorIndex = -1;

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


    public void selectPlant(PlantType type) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || type == null) return;


        if (mode == Mode.PLANT && selectedPlantType == type) {
            clearMode();
            return;
        }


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


    public void selectVaseHandPlant(PlantType type) {
        if (mode == Mode.VASE_HAND && selectedPlantType == type) {
            clearMode();
            return;
        }
        selectedPlantType = type;
        mode = Mode.VASE_HAND;
    }


    public void selectZombieHandZombie(ZombieType type) {
        if (mode == Mode.ZOMBIE_HAND && selectedZombieType == type) {
            clearMode();
            return;
        }
        selectedZombieType = type;
        mode = Mode.ZOMBIE_HAND;
    }


    public void selectConveyorItem(int index) {
        if (mode == Mode.CONVEYOR_ITEM && selectedConveyorIndex == index) {
            clearMode();
            return;
        }
        selectedConveyorIndex = index;
        mode = Mode.CONVEYOR_ITEM;
    }


    public void toggleShovel() {
        mode = (mode == Mode.SHOVEL) ? Mode.NONE : Mode.SHOVEL;
        selectedPlantType = null;
        selectedZombieType = null;
        selectedConveyorIndex = -1;
    }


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
        selectedConveyorIndex = -1;
    }


    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;


        if (button == Input.Buttons.RIGHT) {
            clearMode();
            return true;
        }
        if (button != Input.Buttons.LEFT) return false;

        Vector2 world = gameView.screenToWorld(screenX, screenY);


        int[] tile = gameView.worldToTile(world.x, world.y);
        if (tile != null) {
            if (gameController.collectSunAt(tile[0], tile[1])) return true;
            if (gameController.collectPlantFoodAt(tile[0], tile[1])) return true;


            if (gameData.findTile(tile[0], tile[1]) != null
                && gameData.findTile(tile[0], tile[1]).getVase() != null) {
                String error = gameController.breakVase(tile[0], tile[1]);
                if (error != null && !error.isEmpty()) gameView.showMessage(error);
                return true;
            }

            onBoardTileClicked(tile[0], tile[1]);
            return true;
        }


        clearMode();
        return true;
    }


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
                String error = (new IZombieController()).plantFromZombieHand(selectedZombieType, row, col);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case CONVEYOR_ITEM: {
                String error = gameController.plantBowlingWallNut(row, col, selectedConveyorIndex);
                if (error == null || error.isEmpty()) clearMode();
                else gameView.showMessage(error);
                break;
            }
            case NONE:
            default: break;
        }
    }
}
