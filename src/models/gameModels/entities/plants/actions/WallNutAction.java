package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;
import services.TiledService;

import java.util.List;

public class WallNutAction implements PlantAction {

    public enum ReactionType {
        REFLECT_DAMAGE,
        SHIFT_LANE,
        DROP_SUN,
        EXPLODE_ON_DEATH,
        ATTRACT_ZOMBIES
    }

    private ReactionType type;
    private int effectValue;

    private int reactionDurationTicks;
    private int currentTick = 0;

    private int attractTick = 0;

    private Object lastAttacker;

    public WallNutAction(ReactionType type, int effectValue, int reactionDurationTicks) {
        this.type = type;
        this.effectValue = effectValue;
        this.reactionDurationTicks = reactionDurationTicks;
    }

    public void onTakeDamage(Plant plant, Object attacker, int damageAmount) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return;
        }

        if (plant.getState() == PlantState.IDLE) {
            this.lastAttacker = attacker;
            plant.setState(PlantState.ACTIONING);
            this.currentTick = 0;
        }
    }

    @Override
    // هر تیک وضعیت دفاعی گردو را بر اساس سلامتی‌اش به‌روز می‌کند
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return "";
        }

        if (type == ReactionType.ATTRACT_ZOMBIES) {
            attractTick++;
            if (attractTick >= reactionDurationTicks) {
                attractTick = 0;
                attractZombies(plant);
            }
            return "";
        }

        if (type == ReactionType.SHIFT_LANE && plant.getState() == PlantState.IDLE) {
            Zombie eater = findEater(plant);
             if (eater != null) {
                this.lastAttacker = eater;
                plant.setState(PlantState.ACTIONING);
                this.currentTick = 0;
            }
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= reactionDurationTicks) {
                    executeAction(plant);

                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                    lastAttacker = null;
                }
                break;

            default:
                break;
        }
        return "";
    }

    @Override
    // منطق دفاعی گردو هنگام درگیری با زامبی را اجرا می‌کند
    public void executeAction(Plant plant) {
        boolean isEnemyZombie = (lastAttacker instanceof Zombie) && !((Zombie) lastAttacker).isHypnotized();

        switch (type) {
            case REFLECT_DAMAGE:
                if (isEnemyZombie) {
                    models.gameModels.CurrentGameData.postMessage("Endurian reflected " + effectValue + " damage back!");
                    ((Zombie) lastAttacker).takeDamage(effectValue);
                }
                break;

            case SHIFT_LANE:
                if (isEnemyZombie) {
                    models.gameModels.CurrentGameData.postMessage("Garlic forced zombie to change lane!");
                    ((Zombie) lastAttacker).shiftLane();
                }
                break;

            case DROP_SUN:
                models.gameModels.CurrentGameData.postMessage("Sun Bean dropped " + effectValue + " suns!");
                for (int i = 0; i < 5; i++) {
                    new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
                }
                break;

            default:
                break;
        }
    }

    private Zombie findEater(Plant plant) {
        if (plant.getTile() == null) return null;
        for (Zombie zombie : plant.getTile().getZombies()) {
            if (zombie.isHypnotized()) continue;
            if (zombie.getZombieState() == models.gameModels.enums.ZombieState.DEAD) continue;
            if (zombie.getTarget() == plant) return zombie;
        }
        return null;
    }

    private void attractZombies(Plant plant) {
        if (plant.getTile() == null) return;
        int myRow = plant.getTile().getRow();
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), Math.max(1, effectValue))) {
            if (tile.getRow() == myRow) continue;
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (zombie.isHypnotized()) continue;
                if (zombie.getZombieState() == models.gameModels.enums.ZombieState.DEAD) continue;
                zombie.moveToRow(myRow);
                models.gameModels.CurrentGameData.postMessage("Sweet Potato pulled a zombie into its lane!");
            }
        }
    }

    @Override
    public void onPlantDeath(Plant plant) {
        onDeath(plant);
    }

    public void onDeath(Plant plant) {
        plant.setState(PlantState.DEAD);

        if (type == ReactionType.EXPLODE_ON_DEATH) {
            models.gameModels.CurrentGameData.postMessage("Explode-o-nut died! Exploding for " + effectValue + " damage!");

            List<Tile> affectedTiles = TiledService.getInstance().getTilesIn3x3Area(plant.getTile());

            for (Tile tile : affectedTiles) {
                for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {

                    if (!zombie.isHypnotized()) {
                        zombie.takeDamage(effectValue);
                    }
                }
            }
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.effectValue += upgrade.dmg_chg;

        if ("Sun Drop +5".equals(upgrade.special_modifier)) {
            this.effectValue += 5;
        }
    }
}