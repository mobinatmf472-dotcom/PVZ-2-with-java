package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.views.GameView;

/**
 * Couch Play - P2 keyboard handler (zombie role).
 *
 * 1-5        : select zombie type
 * W/S Up/Down: move cursor row
 * A/D Left/Right: move cursor column
 * Space/Enter: place zombie at cursor  (calls IZombieVersus.tryPlaceZombie directly)
 * Esc/Q      : deselect
 */
public class CouchPlayKeyboardHandler extends InputAdapter {

    private static final ZombieType[] ZOMBIE_SLOTS = {
        ZombieType.DEFAULT,
        ZombieType.BUCKET_HEAD,
        ZombieType.ALLSTAR,
        ZombieType.KING,
        ZombieType.DODO
    };

    private final GameView gameView;
    private ZombieType selectedZombie = null;
    private int cursorRow = 2;
    private int cursorCol = 6;
    private Runnable onStateChanged;

    public CouchPlayKeyboardHandler(GameView gameView) {
        this.gameView = gameView;
    }

    public void setOnStateChanged(Runnable r) { this.onStateChanged = r; }
    public ZombieType getSelectedZombie() { return selectedZombie; }
    public int getCursorRow() { return cursorRow; }
    public int getCursorCol() { return cursorCol; }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Keys.NUM_1: selectSlot(0); return true;
            case Keys.NUM_2: selectSlot(1); return true;
            case Keys.NUM_3: selectSlot(2); return true;
            case Keys.NUM_4: selectSlot(3); return true;
            case Keys.NUM_5: selectSlot(4); return true;
            case Keys.W: case Keys.UP:    moveCursor(-1, 0); return true;
            case Keys.S: case Keys.DOWN:  moveCursor(+1, 0); return true;
            case Keys.A: case Keys.LEFT:  moveCursor(0, -1); return true;
            case Keys.D: case Keys.RIGHT: moveCursor(0, +1); return true;
            case Keys.SPACE: case Keys.ENTER: placeZombie(); return true;
            case Keys.ESCAPE: case Keys.Q:
                selectedZombie = null;
                notifyChange();
                return true;
        }
        return false;
    }

    private void selectSlot(int index) {
        ZombieType type = ZOMBIE_SLOTS[index];
        if (selectedZombie == type) {
            selectedZombie = null;
            notifyChange();
            return;
        }
        // check affordability from zombie sun (gameData.getSunAmount)
        CurrentGameData gd = CurrentGameData.getCurrentGameData();
        if (gd != null) {
            int price = IZombie.getZombiePrice(type);
            if (gd.getSunAmount() < price) {
                if (gameView != null) gameView.showMessage("P2: not enough sun (need " + price + ")");
                return;
            }
        }
        selectedZombie = type;
        notifyChange();
    }

    private void moveCursor(int dRow, int dCol) {
        cursorRow = Math.max(0, Math.min(4, cursorRow + dRow));
        cursorCol = Math.max(IZombieVersus.ZOMBIE_SPAWN_MIN_COL, Math.min(8, cursorCol + dCol));
        notifyChange();
    }

    private void placeZombie() {
        if (selectedZombie == null) {
            if (gameView != null) gameView.showMessage("P2: press 1-5 to select a zombie");
            return;
        }
        // Get strategy directly - bypass IZombieController which checks instanceof IZombie only
        CurrentGameData gd = CurrentGameData.getCurrentGameData();
        if (gd == null || gd.getCurrGame() == null) {
            if (gameView != null) gameView.showMessage("P2: no active game");
            return;
        }
        String result;
        if (gd.getCurrGame().getGameStrategy() instanceof IZombieVersus vs) {
            result = vs.tryPlaceZombie(selectedZombie, cursorRow, cursorCol);
        } else if (gd.getCurrGame().getGameStrategy() instanceof IZombie iz) {
            // fallback to IZombie single-player (uses shared sun)
            int cost = IZombie.getZombiePrice(selectedZombie);
            if (gd.getSunAmount() < cost) {
                result = "Not enough sun! Need " + cost;
            } else if (cursorCol < 5) {
                result = "Place zombies from col 5 onwards";
            } else {
                com.workshop.models.gameModels.entities.tiles.Tile tile = gd.findTile(cursorRow, cursorCol);
                if (tile == null) {
                    result = "Invalid location";
                } else {
                    gd.decreaseSun(cost);
                    com.workshop.models.gameModels.entities.zombies.Zombie z =
                        com.workshop.factories.ZombieFactory.createNewZombie(selectedZombie, tile);
                    if (z.getPosition() != null) {
                        z.getPosition().x = cursorCol * 100 + 50;
                        z.getPosition().y = cursorRow * 100 + 50;
                    }
                    z.setRow(cursorRow);
                    gd.spawnZombie(z);
                    result = "";
                }
            }
        } else {
            result = "Not in I,Zombie mode";
        }

        boolean ok = (result == null || result.isEmpty());
        if (ok) {
            if (gameView != null) gameView.showMessage("P2 placed " + selectedZombie.name());
            selectedZombie = null;
        } else {
            if (gameView != null) gameView.showMessage("P2: " + result);
        }
        notifyChange();
    }

    private void notifyChange() {
        if (onStateChanged != null) onStateChanged.run();
    }
}
