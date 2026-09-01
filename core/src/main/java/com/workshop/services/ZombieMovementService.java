package com.workshop.services;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieTagType;
import com.workshop.models.gameModels.enums.ZombieType;

import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class ZombieMovementService {

    private static final float THROW_GRAVITY = 6.0f;
    private static final float THROW_INITIAL_SPEED_Z = -40f;
    private static final float ICE_CONNECT_GAP = 120f;
    private static final float ICE_FRONT_INSET = 50f;
    private static final float PLANT_HIT_RADIUS = 50f;

    private ZombieMovementService() {
    }

    public static void launchTowards(Zombie zombie, float targetX, Vector2 throwOffset) {
        if (zombie.getPosition() == null) return;
        zombie.setAirborne(true);
        zombie.setZombieState(ZombieState.FLYING);
        zombie.setThrowTargetX(targetX);
        zombie.setZ(Zombie.Z_GROUND - 20f);
        zombie.setSpeedZ(THROW_INITIAL_SPEED_Z);
        if (throwOffset != null && throwOffset.y != 0f) {
            zombie.setZ(zombie.getZ() - throwOffset.y);
        }
        if (zombie.getSpeed() == null) zombie.setSpeed(new Vector2());
        zombie.getSpeed().x = 0f;
        zombie.getSpeed().y = 0f;
        aimThrownHorizontalSpeed(zombie);
    }

    private static float remainingThrowFlightTicks(Zombie zombie) {
        float a = 0.5f * THROW_GRAVITY;
        float b = zombie.getSpeedZ();
        float c = zombie.getZ() - Zombie.Z_GROUND;
        float discriminant = b * b - 4f * a * c;
        if (discriminant < 0f || a <= 0f) return -1f;
        return (-b + (float) Math.sqrt(discriminant)) / (2f * a);
    }

    private static void aimThrownHorizontalSpeed(Zombie zombie) {
        if (zombie.getPosition() == null || zombie.getThrowTargetX() < 0f) return;
        if (zombie.getSpeed() == null) zombie.setSpeed(new Vector2());
        float remainingTicks = remainingThrowFlightTicks(zombie);
        if (remainingTicks <= 0.01f) {
            if (Zombie.Z_GROUND - zombie.getZ() <= 8f) {
                zombie.getPosition().x = zombie.getThrowTargetX();
                zombie.getSpeed().x = 0f;
            }
            return;
        }
        zombie.getSpeed().x = (zombie.getThrowTargetX() - zombie.getPosition().x) / remainingTicks;
        zombie.getSpeed().y = 0f;
    }

    public static void updateThrownPhysics(Zombie zombie, float delta) {
        float ticksElapsed = delta * Game.TICKS_PER_SECOND;
        if (zombie.getPosition() != null) {
            zombie.getPosition().y = zombie.getRow() * 100f + 50f;
        }
        aimThrownHorizontalSpeed(zombie);
        zombie.changePosition(new Vector2(zombie.getSpeed() != null ? zombie.getSpeed().x * ticksElapsed : 0f, 0f));
        zombie.setSpeedZ(zombie.getSpeedZ() + THROW_GRAVITY * ticksElapsed);
        zombie.setZ(zombie.getZ() + zombie.getSpeedZ() * ticksElapsed);
        if (zombie.getZ() >= Zombie.Z_GROUND) {
            zombie.setZ(Zombie.Z_GROUND);
            zombie.setSpeedZ(0f);
            zombie.setAirborne(false);
            if (zombie.getPosition() != null && zombie.getThrowTargetX() >= 0f) {
                zombie.getPosition().x = zombie.getThrowTargetX();
                zombie.getPosition().y = zombie.getRow() * 100f + 50f;
            }
            zombie.setThrowTargetX(-1f);
            zombie.setSpeed(new Vector2(
                    (float) (-zombie.getType().getSpeedPerTick() * GeneralApp.difficultyIncreaseFactor()), 0));
            zombie.setZombieState(ZombieState.MOVING);
            CurrentGameData.postMessage(zombie.getType() + " landed!");
        }
    }

    public static void moveWhenNoTarget(Zombie zombie, float delta) {
        if (zombie.getTarget() == null) {
            if (zombie.getType() == ZombieType.FISHERMAN && zombie.getPosition() != null && zombie.getSpeed() != null) {
                float stopX = (Game.PLAYABLE_COLS - 1) * 100f + 50f;
                if (zombie.getPosition().x <= stopX) {
                    zombie.getPosition().x = stopX;
                    zombie.getSpeed().x = 0;
                }
            }
            if (zombie.getAbilityAnimationSecondsRemaining() <= 0f) {
                zombie.setZombieState(zombie.isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING);
            } else if (!(zombie.getType() == ZombieType.JUGGLER && zombie.isJugglerSpinning())) {
                return;
            }
            float ticksElapsed = delta * Game.TICKS_PER_SECOND;
            float dx = zombie.getSpeed().x * ticksElapsed;
            zombie.changePosition(new Vector2(dx, zombie.getSpeed().y * ticksElapsed));
            if (zombie.getType() == ZombieType.FISHERMAN && zombie.getPosition() != null) {
                float stopX = (Game.PLAYABLE_COLS - 1) * 100f + 50f;
                if (zombie.getPosition().x <= stopX) {
                    zombie.getPosition().x = stopX;
                    if (zombie.getSpeed() != null) zombie.getSpeed().x = 0;
                    dx = 0f;
                }
            }
            pushIceChain(zombie, dx);
        }
    }

    public static boolean isSubmerged(Zombie zombie) {
        if (!zombie.hasTag(ZombieTagType.CAN_GO_UNDER_WATER)) return false;
        if (zombie.getTarget() != null || zombie.getZombieState() == ZombieState.ATTACKING) return false;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;
        Tile tile = gameData.findTile(zombie.getRow(), zombie.getColumn());
        return tile != null && tile.getType() == TileType.WATER;
    }

    public static float getCollisionX(Zombie zombie) {
        if (zombie.getPosition() == null) return 0f;
        if (zombie.isPushingArcadeMachine()) {
            return zombie.isHypnotized()
                    ? zombie.getPosition().x + Zombie.ARCADE_MACHINE_FRONT_OFFSET
                    : zombie.getPosition().x - Zombie.ARCADE_MACHINE_FRONT_OFFSET;
        }
        return zombie.getPosition().x;
    }

    public static float getPushFrontX(Zombie zombie) {
        if (zombie.getPosition() == null) return 0f;
        if (zombie.isPushingArcadeMachine()) {
            return zombie.isHypnotized()
                    ? zombie.getPosition().x + Zombie.ARCADE_MACHINE_FRONT_OFFSET
                    : zombie.getPosition().x - Zombie.ARCADE_MACHINE_FRONT_OFFSET;
        }
        List<Zombie> iceChain = getPushedIceChain(zombie);
        if (!iceChain.isEmpty()) {
            Zombie leftmost = iceChain.get(iceChain.size() - 1);
            if (leftmost.getPosition() != null) {
                return leftmost.getPosition().x - ICE_FRONT_INSET;
            }
        }
        return zombie.getPosition().x;
    }

    public static List<Zombie> getPushedIceChain(Zombie zombie) {
        List<Zombie> chain = new ArrayList<>();
        if (zombie.getType() != ZombieType.TROGLOBITE || zombie.getPosition() == null) return chain;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || gameData.getZombies() == null) return chain;

        List<Zombie> inFront = new ArrayList<>();
        for (Zombie other : gameData.getZombies()) {
            if (other == null || other == zombie || other.isDeadOrDying()) continue;
            if (other.getRow() != zombie.getRow()) continue;
            if (!other.isFrozenSolid()) continue;
            if (other.getPosition() == null) continue;
            if (other.getPosition().x >= zombie.getPosition().x) continue;
            inFront.add(other);
        }
        inFront.sort((a, b) -> Float.compare(b.getPosition().x, a.getPosition().x));
        float cursor = zombie.getPosition().x;
        for (Zombie ice : inFront) {
            if (cursor - ice.getPosition().x <= ICE_CONNECT_GAP) {
                chain.add(ice);
                cursor = ice.getPosition().x;
            } else {
                break;
            }
        }
        return chain;
    }

    public static void pushIceChain(Zombie zombie, float dx) {
        if (dx == 0f) return;
        for (Zombie ice : getPushedIceChain(zombie)) {
            if (ice.getPosition() == null) continue;
            ice.getPosition().x += dx;
            ice.getPosition().y = zombie.getPosition().y;
            ice.setRow(zombie.getRow());
        }
    }

    public static boolean pushFrontReached(Zombie zombie, Plant plant) {
        if (plant == null || plant.getPosition() == null || zombie.getPosition() == null) return false;
        if (plant.getRow() != zombie.getRow()) return false;
        float frontX = getPushFrontX(zombie);
        return frontX <= plant.getPosition().x + PLANT_HIT_RADIUS
                && zombie.getPosition().x >= plant.getPosition().x;
    }

    public static void moveToRow(Zombie zombie, int newRow) {
        if (newRow < 0 || newRow > 4 || newRow == zombie.getRow()) return;
        if (zombie.isDeadOrDying()) return;

        Tile oldTile = zombie.getTile();
        if (oldTile != null) {
            oldTile.removeZombie(zombie);
        }

        if (zombie.getPosition() != null) {
            zombie.getPosition().y += (newRow - zombie.getRow()) * 100;
        }
        zombie.setRow(newRow);

        Tile newTile = zombie.getTile();
        if (newTile != null && !newTile.getZombies().contains(zombie)) {
            newTile.addZombie(zombie);
        }

        zombie.setTarget(null);
        zombie.setZombieState(ZombieState.MOVING);
    }

    public static void shiftLane(Zombie zombie) {
        int delta = new java.util.Random().nextBoolean() ? 1 : -1;
        if (zombie.getRow() + delta < 0 || zombie.getRow() + delta > 4) {
            delta = -delta;
        }
        moveToRow(zombie, zombie.getRow() + delta);
    }

    public static ZombieDTO toDTO(Zombie zombie) {
        ZombieDTO dto = new ZombieDTO();

        dto.zombieType = zombie.getType();
        dto.hp = zombie.getHp();
        dto.zombieState = zombie.getZombieState();
        dto.row = zombie.getRow();

        if (zombie.getPosition() != null) {
            dto.x = zombie.getPosition().x;
            dto.y = zombie.getPosition().y;
        }

        dto.isUnderWater = zombie.isUnderWater();
        dto.hasEatenPlant = zombie.isHasEatenPlant();
        dto.isHypnotized = zombie.isHypnotized();

        dto.armors = (zombie.getArmorsRaw() != null) ? new ArrayList<>(zombie.getArmorsRaw()) : new ArrayList<>();
        dto.armorsHp = (zombie.getArmorsHpRaw() != null) ? new ArrayList<>(zombie.getArmorsHpRaw()) : new ArrayList<>();
        return dto;
    }

    public static void restoreFromDTO(Zombie zombie, ZombieDTO dto) {
        zombie.setHp(dto.hp);
        zombie.setZombieState(dto.zombieState);
        zombie.setUnderWater(dto.isUnderWater);
        zombie.setHasEatenPlant(dto.hasEatenPlant);
        zombie.setRow(dto.row);
        if (dto.isHypnotized) {
            zombie.setHypnotized(true);
        }
        if (zombie.getPosition() != null) {
            zombie.getPosition().x = dto.x;
            zombie.getPosition().y = dto.y;
        }
        zombie.setArmorsRaw((dto.armors != null) ? new ArrayList<>(dto.armors) : new ArrayList<>());
        zombie.setArmorsHpRaw((dto.armorsHp != null) ? new ArrayList<>(dto.armorsHp) : new ArrayList<>());
    }
}
