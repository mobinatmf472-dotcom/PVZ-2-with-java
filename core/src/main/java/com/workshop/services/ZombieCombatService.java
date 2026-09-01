package com.workshop.services;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.StealSun;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieTagType;
import com.workshop.models.gameModels.enums.ZombieType;

import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class ZombieCombatService {

    private static final float PROSPECTOR_DYNAMITE_SECONDS = 10f;
    private static final float THROW_GRAVITY = 6.0f;
    private static final float THROW_INITIAL_SPEED_Z = -40f;
    private static final float ICE_CONNECT_GAP = 120f;
    private static final float ICE_FRONT_INSET = 50f;
    private static final float PLANT_HIT_RADIUS = 50f;
    private static final float NEAR_FINISH_LINE_X = 150f;

    private ZombieCombatService() {
    }

    public static void syncArmors(Zombie zombie) {
        ArrayList<ArmorType> armors = zombie.getArmorsRaw();
        ArrayList<Integer> armorsHp = zombie.getArmorsHpRaw();
        if (armors == null) {
            armors = new ArrayList<>();
            zombie.setArmorsRaw(armors);
        }
        if (armorsHp == null) {
            armorsHp = new ArrayList<>();
            zombie.setArmorsHpRaw(armorsHp);
        }
        while (armorsHp.size() < armors.size()) {
            armorsHp.add(armors.get(armorsHp.size()).getHp());
        }
        while (armorsHp.size() > armors.size()) {
            armorsHp.remove(armorsHp.size() - 1);
        }
    }

    public static ArrayList<ArmorType> getArmors(Zombie zombie) {
        syncArmors(zombie);
        return zombie.getArmorsRaw();
    }

    public static ArrayList<Integer> getArmorsHp(Zombie zombie) {
        syncArmors(zombie);
        return zombie.getArmorsHpRaw();
    }

    public static boolean hasMetallicArmor(Zombie zombie) {
        syncArmors(zombie);
        for (ArmorType armorType : zombie.getArmorsRaw()) {
            if (armorType != null && armorType.isMetallic()) return true;
        }
        return false;
    }

    public static boolean stealOneMetallicArmor(Zombie zombie) {
        syncArmors(zombie);
        ArrayList<ArmorType> armors = zombie.getArmorsRaw();
        ArrayList<Integer> armorsHp = zombie.getArmorsHpRaw();
        for (int index = armors.size() - 1; index >= 0; index--) {
            ArmorType armorType = armors.get(index);
            if (armorType != null && armorType.isMetallic()) {
                armors.remove(index);
                if (index < armorsHp.size()) armorsHp.remove(index);
                syncArmors(zombie);
                return true;
            }
        }
        return false;
    }

    public static int stealAllMetallicArmors(Zombie zombie) {
        int stolen = 0;
        while (stealOneMetallicArmor(zombie)) stolen++;
        return stolen;
    }

    public static void applyDamage(Zombie zombie, int damage, boolean hitBarrel) {
        if (zombie.isDeadOrDying()) return;

        syncArmors(zombie);
        ArrayList<ArmorType> armors = zombie.getArmorsRaw();
        ArrayList<Integer> armorsHp = zombie.getArmorsHpRaw();
        int remainingDamage = damage;

        for (int index = armors.size() - 1; index >= 0; index--) {
            if (remainingDamage <= 0) break;
            ArmorType armorType = armors.get(index);
            if (!hitBarrel && armorType == ArmorType.BARREL) continue;

            int currentArmorHp = armorsHp.get(index);
            if (currentArmorHp > remainingDamage) {
                armorsHp.set(index, currentArmorHp - remainingDamage);
                remainingDamage = 0;
            } else {
                remainingDamage -= currentArmorHp;
                armors.remove(index);
                armorsHp.remove(index);
                if (zombie.getType() == ZombieType.KNIGHT) {
                    remainingDamage = 0;
                }
            }
        }

        if (remainingDamage > 0) {
            zombie.setHp(zombie.getHp() - remainingDamage);
        }

        zombie.setHitFlashActive(true);
    }

    public static String rollItemDrop(Zombie zombie) {
        java.util.Random random = new java.util.Random();
        if (random.nextInt(100) >= 10) return "";

        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return "";

        switch (random.nextInt(3)) {
            case 0 -> {
                player.addCoins(50);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(50, "coin", player.getCoins(), "coin");
            }
            case 1 -> {
                player.addDiamonds(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1, "diamond", player.getDiamonds(),
                        "diamond");
            }
            default -> {
                player.addPots(1);
                return GameMechanismMessages.ZOMBIE_DROPPED_ITEM.getFormatted(1, "pot", player.getPots(), "pot");
            }
        }
    }

    public static String dying(Zombie zombie) {
        if (zombie.isDeadOrDying()) return "";
        zombie.setHp(0);
        zombie.setZombieState(zombie.isKilledByExplosion() ? ZombieState.POWDERED : ZombieState.DEAD);
        zombie.setDeathAnimSecondsLeft(zombie.isKilledByExplosion() ? 1.5f : 1.6f);

        if (CurrentGameData.getCurrentGameData() != null) {
            CurrentGameData.getCurrentGameData().increaseKilledZombies();
        }

        for (ZombieAbility ability : zombie.getAbilities()) {
            if (ability instanceof StealSun stealSunAbility) {
                stealSunAbility.returnSuns();
            }
        }

        dropBarrelAsObstacleIfNeeded(zombie);

        CurrentGameData.postMessage(zombie.getType() + " died!");
        if (zombie.isKilledByExplosion()) {
            CurrentGameData.postMessage(zombie.getType() + " was powdered by the explosion!");
        }

        if (zombie.isGlowing() && CurrentGameData.getCurrentGameData() != null) {
            CurrentGameData gameData = CurrentGameData.getCurrentGameData();
            Tile foodTile = gameData.findTile(zombie.getRow(), zombie.getColumn());
            if (foodTile != null) {
                new com.workshop.models.gameModels.entities.PlantFoodDrop(foodTile);
                CurrentGameData.postMessage(zombie.getType() + " dropped a plant food! pick it up from the ground.");
                CurrentGameData.postCollectPlantFoodMessage();
            } else {
                gameData.increasePlantFood();
            }
        }

        String questMessages = QuestService.onZombieKilled(zombie);
        String dropMessage = rollItemDrop(zombie);
        String result = questMessages + dropMessage;
        if (!result.isEmpty()) {
            CurrentGameData.postMessage(result);
        }
        return result;
    }

    private static void handleDeath(Zombie zombie) {
        zombie.dying();
        MioPointService.onZombieKilled(zombie);
    }

    private static void updateHitFlash(Zombie zombie, float delta) {
        if (zombie.getHitFlashSecondsRemaining() > 0f) {
            zombie.setHitFlashSecondsRemaining(Math.max(0f, zombie.getHitFlashSecondsRemaining() - delta));
        }
    }

    private static void finishAllstarKickIfNeeded(Zombie zombie) {
        if (zombie.getPendingAllstarKickTarget() == null) return;
        if (zombie.getAbilityAnimationSecondsRemaining() > 0f) return;
        CombatLivings kickTarget = zombie.getPendingAllstarKickTarget();
        zombie.setPendingAllstarKickTarget(null);
        zombie.setHasEatenPlant(true);
        if (kickTarget instanceof Plant plant && plant.getHp() > 0) {
            plant.die();
        } else if (kickTarget instanceof Zombie hypnotized && !hypnotized.isDeadOrDying()) {
            hypnotized.takeDamage(Math.max(1, hypnotized.getHp()));
        }
    }

    private static boolean updateMovementAndAbilities(Zombie zombie, float delta) {
        if (zombie.getMovementStrategy() != null) {
            zombie.getMovementStrategy().updateStrategies(zombie, CurrentGameData.getCurrentGameData());
            zombie.getMovementStrategy().applyMovement(zombie, delta);
        }
        updateHitFlash(zombie, delta);

        boolean frozenSolid = zombie.isFrozenSolid();

        if (!frozenSolid) {
            List<ZombieAbility> abilities = zombie.getAbilities();
            for (int index = abilities.size() - 1; index >= 0; index--) {
                abilities.get(index).update(delta);
            }
        }

        if (zombie.getAbilityAnimationSecondsRemaining() > 0f) {
            float remaining = zombie.getAbilityAnimationSecondsRemaining() - delta;
            zombie.setAbilityAnimationSecondsRemaining(Math.max(0f, remaining));
            zombie.setZombieState(ZombieState.USING_ABILITY);
        }
        finishAllstarKickIfNeeded(zombie);

        zombie.updateCombatEffects(delta);
        return frozenSolid;
    }

    private static void releaseFinishedTarget(Zombie zombie) {
        if (zombie.getTarget() instanceof Plant plant && zombie.shouldPassThroughPlant(plant)) {
            zombie.setTarget(null);
            zombie.setZombieState(zombie.isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING);
            return;
        }
        if (zombie.getTarget() != null && (zombie.getTarget().getHp() <= 0
                || (zombie.getTarget() instanceof Plant && ((Plant) zombie.getTarget()).isCatCursed()))) {
            if (zombie.getTarget() instanceof Plant && zombie.getTarget().getHp() <= 0) {
                zombie.setHasEatenPlant(true);
            }
            zombie.setTarget(null);
            zombie.setZombieState(ZombieState.MOVING);
        }
    }

    private static void attackTarget(Zombie zombie, boolean frozenSolid, float delta) {
        if (zombie.getTarget() instanceof Plant plant && zombie.shouldPassThroughPlant(plant)) {
            zombie.setTarget(null);
            return;
        }
        if (zombie.getTarget() != null && zombie.getAttackStrategy() != null && !frozenSolid) {
            if (zombie.getType() == ZombieType.NEWS_PAPER
                    && (zombie.getArmorsRaw() == null || zombie.getArmorsRaw().isEmpty())) {
                zombie.getAttackStrategy().attack(zombie.getTarget(), delta);
                zombie.getAttackStrategy().attack(zombie.getTarget(), delta);
            }
            zombie.getAttackStrategy().attack(zombie.getTarget(), delta);
        }
    }

    private static void moveWhenNoTarget(Zombie zombie, float delta) {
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

    public static void update(Zombie zombie, float delta) {
        if (zombie.getZombieState() == ZombieState.DEAD || zombie.getZombieState() == ZombieState.POWDERED) {
            zombie.setDeathAnimSecondsLeft(zombie.getDeathAnimSecondsLeft() - delta);
            if (zombie.getDeathAnimSecondsLeft() <= 0f) {
                zombie.die();
            }
            return;
        }
        if (zombie.isAirborne()) {
            updateThrownPhysics(zombie, delta);
            return;
        }
        if (zombie.getSpawnTime() < 0 && CurrentGameData.getCurrentGameData() != null) {
            zombie.setSpawnTime(CurrentGameData.getCurrentGameData().getElapsedTime());
            if (zombie.getPosition() != null) zombie.setSpawnX(zombie.getPosition().x);
        }
        updateProspectorDynamite(zombie);
        if (zombie.getAttackFx() != ZombieAttackFx.NONE) {
            zombie.setAttackFxSeconds(zombie.getAttackFxSeconds() + delta);
        }
        if (zombie.getHp() <= 0) {
            handleDeath(zombie);
            return;
        }

        if (zombie.getTornadoDelaySeconds() > 0f) {
            zombie.setTornadoDelaySeconds(zombie.getTornadoDelaySeconds() - delta);
            return;
        }

        boolean frozenSolid = updateMovementAndAbilities(zombie, delta);

        releaseFinishedTarget(zombie);
        if (zombie.getAbilityAnimationSecondsRemaining() <= 0f) {
            attackTarget(zombie, frozenSolid, delta);
        }
        moveWhenNoTarget(zombie, delta);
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

    public static boolean isSubmerged(Zombie zombie) {
        if (!zombie.hasTag(ZombieTagType.CAN_GO_UNDER_WATER)) return false;
        if (zombie.getTarget() != null || zombie.getZombieState() == ZombieState.ATTACKING) return false;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;
        Tile tile = gameData.findTile(zombie.getRow(), zombie.getColumn());
        return tile != null && tile.getType() == TileType.WATER;
    }

    public static boolean isDeadOrDying(Zombie zombie) {
        return zombie.getZombieState() == ZombieState.DEAD || zombie.getZombieState() == ZombieState.POWDERED;
    }

    public static boolean isNearFinishLine(Zombie zombie) {
        if (zombie.isComingFromBehind()) return false;
        return !zombie.isDeadOrDying() && zombie.getPosition() != null && zombie.getPosition().x <= NEAR_FINISH_LINE_X;
    }

    public static String getAttackAnimClipName(Zombie zombie) {
        return zombie.getAttackStrategy() != null ? zombie.getAttackStrategy().getCurrentAnimClipName() : null;
    }

    public static String getAbilityAnimClipName(Zombie zombie) {
        if (zombie.getAbilities() == null) return null;
        for (ZombieAbility ability : zombie.getAbilities()) {
            String clipName = ability.getCurrentAnimClipName();
            if (clipName != null) return clipName;
        }
        return null;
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

    public static void forceStopAttackingIfTargeting(Zombie zombie, CombatLivings removedTarget) {
        if (removedTarget != null && zombie.getTarget() == removedTarget) {
            zombie.setTarget(null);
            zombie.setZombieState(zombie.isFlyingNow() ? ZombieState.FLYING : ZombieState.MOVING);
        }
    }

    public static void prepareForAttacking(Zombie zombie, CombatLivings target) {
        zombie.setTarget(target);
        zombie.setZombieState(ZombieState.ATTACKING);
    }

    public static boolean hasAttachedBarrel(Zombie zombie) {
        return zombie.getType() == ZombieType.BARREL_ROLLER
                && !zombie.didDropBarrelAsObstacle()
                && zombie.getArmors().contains(ArmorType.BARREL);
    }

    public static void dropBarrelAsObstacleIfNeeded(Zombie zombie) {
        if (zombie.getType() != ZombieType.BARREL_ROLLER || zombie.didDropBarrelAsObstacle()) return;
        syncArmors(zombie);
        ArrayList<ArmorType> armors = zombie.getArmorsRaw();
        ArrayList<Integer> armorsHp = zombie.getArmorsHpRaw();
        int barrelIndex = armors.indexOf(ArmorType.BARREL);
        if (barrelIndex < 0) return;

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;
        Tile[][] gamePlay = gameData.getGamePlay();
        int barrelRow = zombie.getRow();
        int barrelCol = zombie.getColumn();
        if (gamePlay == null || barrelRow < 0 || barrelRow >= gamePlay.length
                || barrelCol < 0 || barrelCol >= gamePlay[barrelRow].length
                || gamePlay[barrelRow][barrelCol] == null) {
            return;
        }

        int remainingBarrelHp = barrelIndex < armorsHp.size() ? armorsHp.get(barrelIndex) : ArmorType.BARREL.getHp();
        if (!gamePlay[barrelRow][barrelCol].hasBarrel()) {
            Barrel leftover = new Barrel();
            leftover.setHp(Math.max(1, remainingBarrelHp));
            gamePlay[barrelRow][barrelCol].setBarrel(leftover);
            CurrentGameData.postMessage(String.format("The barrel remains at (%d, %d)", barrelCol, barrelRow));
        }

        armors.remove(barrelIndex);
        if (barrelIndex < armorsHp.size()) armorsHp.remove(barrelIndex);
        syncArmors(zombie);
        zombie.setBarrelDroppedAsObstacle(true);
    }

    public static void updateProspectorDynamite(Zombie zombie) {
        if (zombie.getType() != ZombieType.PROSPECTOR || zombie.isComingFromBehind() || !zombie.isDynamiteLit()) {
            return;
        }
        if (zombie.getSpawnTime() < 0 || CurrentGameData.getCurrentGameData() == null) return;
        if (CurrentGameData.getCurrentGameData().getElapsedTime() - zombie.getSpawnTime()
                < PROSPECTOR_DYNAMITE_SECONDS) {
            return;
        }
        explodeProspector(zombie);
    }

    private static void explodeProspector(Zombie zombie) {
        zombie.setDynamiteLit(false);
        zombie.setComingFromBehind(true);
        if (zombie.getPosition() != null) zombie.getPosition().x = 50f;
        float base = (float) (Math.abs(zombie.getType().getSpeedPerTick()) * GeneralApp.difficultyIncreaseFactor());
        if (zombie.getSpeed() != null) zombie.getSpeed().x = base;
        CurrentGameData.postMessage(zombie.getType() + " dynamite exploded and landed at the house!");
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

    public static boolean isIgnoredByForwardProjectiles(Zombie zombie) {
        return zombie.isComingFromBehind();
    }
}
