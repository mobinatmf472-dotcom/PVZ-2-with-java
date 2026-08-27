package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.SunType;
import com.workshop.services.TiledService;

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

    private float reactionDurationSeconds;
    private float currentSeconds = 0f; // was currentTick (int)

    private float attractSeconds = 0f; // was attractTick (int)

    private Object lastAttacker;

    // reactionDurationTicks arrives in legacy ticks; stored as seconds
    public WallNutAction(ReactionType type, int effectValue, int reactionDurationTicks) {
        this.type = type;
        this.effectValue = effectValue;
        this.reactionDurationSeconds = reactionDurationTicks / 10f;
    }

    @Override
    // هر فریم (بر اساس delta) وضعیت دفاعی گردو را بر اساس سلامتی‌اش به‌روز می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return;
        }

        if (type == ReactionType.ATTRACT_ZOMBIES) {
            attractSeconds += delta;
            if (attractSeconds >= reactionDurationSeconds) {
                attractSeconds = 0f;
                attractZombies(plant);
            }
            return;
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentSeconds += delta;
                if (currentSeconds >= reactionDurationSeconds) {
                    executeAction(plant);
                    currentSeconds = 0f;
                    plant.setState(PlantState.IDLE);
                    lastAttacker = null;
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void onBitten(Plant plant, Zombie attacker) {
        if (plant == null || plant.getState() == PlantState.DEAD) return;
        if (attacker == null || attacker.isHypnotized() || attacker.isDeadOrDying()) return;
        this.lastAttacker = attacker;
        switch (type) {
            case REFLECT_DAMAGE:
            case SHIFT_LANE:
            case DROP_SUN:
                executeAction(plant);
                lastAttacker = null;
                break;
            default:
                break;
        }
    }

    @Override
    // منطق دفاعی گردو هنگام درگیری با زامبی را اجرا می‌کند
    public void executeAction(Plant plant) {
        boolean isEnemyZombie = (lastAttacker instanceof Zombie) && !((Zombie) lastAttacker).isHypnotized();

        switch (type) {
            case REFLECT_DAMAGE:
                if (isEnemyZombie) {
                    com.workshop.models.gameModels.CurrentGameData
                            .postMessage("Endurian reflected " + effectValue + " damage back!");
                    ((Zombie) lastAttacker).takeDamage(effectValue);
                }
                break;

            case SHIFT_LANE:
                if (isEnemyZombie) {
                    com.workshop.models.gameModels.CurrentGameData.postMessage("Garlic forced zombie to change lane!");
                    ((Zombie) lastAttacker).shiftLane();
                }
                break;

            case DROP_SUN:
                if (plant.getTile() != null) {
                    com.workshop.models.gameModels.CurrentGameData.postMessage("Sun Bean dropped " + effectValue + " sun!");
                    new Sun(effectValue, false, plant.getTile());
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
            if (zombie.isDeadOrDying()) continue;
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
                if (zombie.isDeadOrDying()) continue;
                zombie.moveToRow(myRow);
                com.workshop.models.gameModels.CurrentGameData.postMessage("Sweet Potato pulled a zombie into its lane!");
            }
        }
    }

    @Override
    public void onArmorBroken(Plant plant, Zombie attacker) {
        if (type != ReactionType.EXPLODE_ON_DEATH) return;
        explode(plant, attacker);
    }

    @Override
    public void onPlantDeath(Plant plant) {
        onDeath(plant);
    }

    public void onDeath(Plant plant) {
        plant.setState(PlantState.DEAD);
        if (type == ReactionType.EXPLODE_ON_DEATH) {
            explode(plant, findEater(plant));
        }
    }

    private void explode(Plant plant, Zombie attacker) {
        if (attacker == null) attacker = findEater(plant);
        com.workshop.models.gameModels.CurrentGameData
                .postMessage("Explode-o-nut exploded for " + effectValue + " damage!");
        if (plant.getTile() != null) {
            List<Tile> affectedTiles = TiledService.getInstance().getTilesIn3x3Area(plant.getTile());
            for (Tile tile : affectedTiles) {
                for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                    if (!zombie.isHypnotized() && !zombie.isDeadOrDying()) {
                        zombie.takeExplosionDamage(effectValue);
                    }
                }
            }
        }
        if (attacker != null && !attacker.isHypnotized() && !attacker.isDeadOrDying()) {
            attacker.takeExplosionDamage(effectValue);
        }
    }

    @Override
    public void applyBuff(String buffType) {
        if ("REFLECT_UP".equals(buffType) && type == ReactionType.REFLECT_DAMAGE) {
            this.effectValue += 10;
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.effectValue += upgrade.dmgChg;

        if ("Sun Drop +5".equals(upgrade.specialModifier)) {
            this.effectValue += 5;
        }
        if ("Reflect Dmg +5".equals(upgrade.specialModifier)) {
            this.effectValue += 5;
        }
    }
}
