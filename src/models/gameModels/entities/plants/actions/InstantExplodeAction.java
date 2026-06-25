package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.ExplosionPattern;

import java.util.ArrayList;
import java.util.List;

public class InstantExplodeAction implements PlantAction {

    private int damage;
    private int animationDurationTicks;
    private int currentTick = 0;

    // الگوی انفجار مختص این گیاه
    private ExplosionPattern pattern;

    public InstantExplodeAction(int damage, int animationDurationTicks, ExplosionPattern pattern) {
        this.damage = damage;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;
    }

    @Override
    public void update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        switch (plant.getState()) {
            case IDLE:
                // گیاهان مصرفی به محض کاشته شدن مستقیماً وارد فاز اکشن می‌شوند
                plant.setState(PlantState.ACTIONING);
                break;

            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    // این گیاهان بلافاصله بعد از انفجار از روی زمین پاک می‌شوند
                    plant.setState(PlantState.DEAD);
                }
                break;

            default:
                break;
        }
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = getTargetTiles(plant.getTile());

        //  اعمال دمیج به زامبی‌های موجود در آن کاشی‌ها
        for (Tile tile : affectedTiles) {

            //اعمال دمیچ
        }
    }

    private List<Tile> getTargetTiles(Tile centerTile) {
        List<Tile> targets = new ArrayList<>();

        if (centerTile == null) return targets;

        switch (pattern) {
            case SINGLE_TILE:
                targets.add(centerTile);
                break;

            case AREA_3X3:
                // targets = MapManager.getTilesInRadius(centerTile, 1);
                break;

            case ROW:
                // targets = MapManager.getRowTiles(centerTile.getY());
                break;

            case WHOLE_BOARD:
                // targets = MapManager.getAllTiles();
                break;
        }

        return targets;
    }
}