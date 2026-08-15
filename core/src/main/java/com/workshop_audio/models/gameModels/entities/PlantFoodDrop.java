package com.workshop.models.gameModels.entities;

import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantFoodDropState;

public class PlantFoodDrop extends Entity implements GridObject {

    private static final float DROP_ANIM_SECONDS = 0.4f;
    private static final float GROUND_LIFETIME_SECONDS = 10f;
    private static final float DROP_HEIGHT = 40f;

    private Tile tile;
    private PlantFoodDropState state = PlantFoodDropState.DROPPING;
    private float dropSecondsElapsed = 0f;
    private float groundSecondsLeft = GROUND_LIFETIME_SECONDS;
    private boolean collected = false;

    public PlantFoodDrop(Tile tile) {
        super();
        this.tile = tile;
        if (tile != null) {
            this.position = new Vec2(tile.getCol() * 100f, tile.getRow() * 100f - DROP_HEIGHT);
        } else {
            this.position = new Vec2(0, 0);
        }
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.registerEntity(this);
        }
    }

    @Override
    // هر فریم (بر اساس delta) افتادن و طول عمر غذای گیاه روی زمین را به‌روز می‌کند
    public String update(float delta) {
        if (collected || tile == null || position == null) return "";

        if (state == PlantFoodDropState.DROPPING) {
            dropSecondsElapsed += delta;
            float progress = Math.min(1f, dropSecondsElapsed / DROP_ANIM_SECONDS);
            position.y = (tile.getRow() * 100f - DROP_HEIGHT) + DROP_HEIGHT * progress;
            if (progress >= 1f) {
                position.y = tile.getRow() * 100f;
                state = PlantFoodDropState.ON_GROUND;
            }
        } else if (state == PlantFoodDropState.ON_GROUND) {
            groundSecondsLeft -= delta;
            if (groundSecondsLeft <= 0f) {
                collected = true;
                removeFromGame();
            }
        }
        return "";
    }

    // غذای گیاه را از روی زمین جمع می‌کند (وقتی بازیکن روی آن کلیک/هاور می‌کند)
    public String collect() {
        if (collected) return "";
        collected = true;
        state = PlantFoodDropState.COLLECTED;
        String message = "";
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.increasePlantFood();
            message = GameMechanismMessages.GLOWING_ZOMBIE_DROPPED_FOOD.getFormatted(gameData.getPlantFoodCount());
            CurrentGameData.postMessage(message);
        }
        removeFromGame();
        return message;
    }

    public PlantFoodDropState getState() {
        return state;
    }

    @Override
    public Tile getTile() {
        return tile;
    }

    public void setTile(Tile tile) {
        this.tile = tile;
    }

    public boolean isCollected() {
        return collected;
    }
}
