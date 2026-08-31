package com.workshop.views.inputHandlers;

import com.badlogic.gdx.InputAdapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.views.GameView;

/**
 * Couch Play - P1 mouse handler (plant role).
 *
 * Click a plant card to select it, then click a tile to plant.
 * Routes through IZombieVersus.tryPlacePlant() which uses the
 * separate plantSun economy instead of the shared zombie sun.
 */
public class CouchPlayMouseHandler extends InputAdapter {

    private final GameView gameView;
    private PlantType selectedPlant = null;
    private Runnable onStateChanged;

    public CouchPlayMouseHandler(GameView gameView) {
        this.gameView = gameView;
    }

    public void setOnStateChanged(Runnable r) { this.onStateChanged = r; }
    public PlantType getSelectedPlant() { return selectedPlant; }

    /** Called by UI card click listeners in CouchPlayScreen */
    public void selectPlant(PlantType type) {
        if (type == null) { selectedPlant = null; notifyChange(); return; }
        if (selectedPlant == type) {
            selectedPlant = null;
        } else {
            // affordability check using plantSun from strategy
            IZombieVersus vs = getVersusStrategy();
            if (vs != null && vs.getPlantSun() < type.getSunCost()) {
                if (gameView != null)
                    gameView.showMessage("P1: not enough sun (need " + type.getSunCost() + ")");
                return;
            }
            selectedPlant = type;
        }
        notifyChange();
    }

    /** Called when a tile on the board is clicked (from CouchPlayScreen touchDown hook) */
    public void onTileClicked(int row, int col) {
        if (selectedPlant == null) {
            if (gameView != null) gameView.showMessage("P1: click a plant card first");
            return;
        }
        IZombieVersus vs = getVersusStrategy();
        if (vs == null) {
            if (gameView != null) gameView.showMessage("P1: game not ready");
            return;
        }
        String result = vs.tryPlacePlant(selectedPlant, row, col);
        boolean ok = (result == null || result.isEmpty());
        if (ok) {
            if (gameView != null) gameView.showMessage("P1 planted " + selectedPlant.getPlantName());
            selectedPlant = null;
        } else {
            if (gameView != null) gameView.showMessage("P1: " + result);
        }
        notifyChange();
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == com.badlogic.gdx.Input.Buttons.RIGHT) {
            selectedPlant = null;
            notifyChange();
            return true;
        }
        // Board tile mapping is done in CouchPlayScreen which calls onTileClicked
        return false;
    }

    private IZombieVersus getVersusStrategy() {
        CurrentGameData gd = CurrentGameData.getCurrentGameData();
        if (gd == null || gd.getCurrGame() == null) return null;
        if (gd.getCurrGame().getGameStrategy() instanceof IZombieVersus vs) return vs;
        return null;
    }

    private void notifyChange() {
        if (onStateChanged != null) onStateChanged.run();
    }
}
