package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.ExplosionPattern;

import java.util.ArrayList;
import java.util.List;

public class TrapExplodeAction implements PlantAction {

    private boolean isArmed;
    private int damage;
    private int armingDelayTicks;
    private int animationDurationTicks;
    private int currentTick = 0;

    private ExplosionPattern pattern;

    public TrapExplodeAction(int damage, int armingDelayTicks, int animationDurationTicks, ExplosionPattern pattern) {
        this.damage = damage;
        this.armingDelayTicks = armingDelayTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;
        this.isArmed = (armingDelayTicks <= 0);
    }

    @Override
    public void update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    plant.setState(PlantState.DEAD);
                }
                break;

            default:
                if (!isArmed) {
                    currentTick++;
                    if (currentTick >= armingDelayTicks) {
                        isArmed = true;
                        currentTick = 0;
                    }
                }
                break;
        }
    }

    public void triggerTrap(Plant plant) {
        if (isArmed && plant.getState() != PlantState.ACTIONING) {
            plant.setState(PlantState.ACTIONING);
            currentTick = 0;
        }
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = getTargetTiles(plant.getTile());

        //  اعمال دمیج به زامبی‌های موجود در آن کاشی‌ها
        for (Tile tile : affectedTiles) {
            // ZombieManager.applyDamageToTile(tile, damage);
        }
    }

    private List<Tile> getTargetTiles(Tile centerTile) {
        List<Tile> targets = new ArrayList<>();

        // اگر گیاه روی کاشی نباشد، لیست خالی برمی‌گردد
        if (centerTile == null) return targets;

        switch (pattern) {
            case SINGLE_TILE:
                targets.add(centerTile);
                break;

            case AREA_3X3:
                // در اینجا باید از سیستم مپ بازی بخواهید کاشی‌های مجاور را بدهد
                // targets = MapManager.getTilesInRadius(centerTile, 1);
                break;

            case ROW:
                // گرفتن تمام کاشی‌های هم‌ردیف (همان لاین)
                // targets = MapManager.getRowTiles(centerTile.getY());
                break;

            case WHOLE_BOARD:
                // گرفتن تمام کاشی‌های روی نقشه
                // targets = MapManager.getAllTiles();
                break;
        }

        return targets;
    }
}