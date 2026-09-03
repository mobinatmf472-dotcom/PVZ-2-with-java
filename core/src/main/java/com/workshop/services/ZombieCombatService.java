package com.workshop.services;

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
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class ZombieCombatService {

    private static final float PROSPECTOR_DYNAMITE_SECONDS = 10f;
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
                CurrentGameData.postCollectedItemMessage(GameMechanismMessages.COLLECTED_COINS.getFormatted());
                return "";
            }
            case 1 -> {
                player.addDiamonds(1);
                CurrentGameData.postCollectedItemMessage(GameMechanismMessages.COLLECTED_ONE.getFormatted("gem"));
                return "";
            }
            default -> {
                player.addPots(1);
                CurrentGameData.postCollectedItemMessage(GameMechanismMessages.COLLECTED_ONE.getFormatted("pot"));
                return "";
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

    public static void update(Zombie zombie, float delta) {
        if (zombie.getZombieState() == ZombieState.DEAD || zombie.getZombieState() == ZombieState.POWDERED) {
            zombie.setDeathAnimSecondsLeft(zombie.getDeathAnimSecondsLeft() - delta);
            if (zombie.getDeathAnimSecondsLeft() <= 0f) {
                zombie.die();
            }
            return;
        }
        if (zombie.isAirborne()) {
            ZombieMovementService.updateThrownPhysics(zombie, delta);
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
        ZombieMovementService.moveWhenNoTarget(zombie, delta);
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

    public static boolean isIgnoredByForwardProjectiles(Zombie zombie) {
        return zombie.isComingFromBehind();
    }
}
