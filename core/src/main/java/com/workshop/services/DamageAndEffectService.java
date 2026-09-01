package com.workshop.services;

import java.util.ArrayList;
import java.util.List;
import com.workshop.models.Game;
import com.workshop.models.gameModels.effects.*;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.entities.zombies.zombieAbilities.DefenceSpin;

public class DamageAndEffectService {
    private final Game game;

    public DamageAndEffectService(Game game) {
        this.game = game;
    }

    void applyProjectileDamageToGrave(PlantProjectile plantProj, Tile currentTile) {
        if (currentTile.hasGrave()) {
            if (plantProj.getType() == PlantProjectileType.GRAPE) {
                if (!plantProj.hasAlreadyHit(currentTile.getGrave())) {
                    plantProj.markHit(currentTile.getGrave());
                    String released = currentTile.destroyGraveAndReleaseBonus();
                    com.workshop.models.gameModels.CurrentGameData.postMessage(
                            "The grave at (" + currentTile.getCol() + ", " + currentTile.getRow()
                                    + ") was destroyed!" + released);
                }
            } else {
                currentTile.getGrave().decreaseHP(plantProj.getDamage());

                if (plantProj.getType() == PlantProjectileType.BULB
                        || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                        || plantProj.getType() == PlantProjectileType.BULB_BLUE
                        || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
                    plantProj.deflectDiagonallyOnce();
                } else {
                    plantProj.onHit();
                }

                if (currentTile.getGrave().getHp() <= 0) {
                    String released = currentTile.destroyGraveAndReleaseBonus();
                    com.workshop.models.gameModels.CurrentGameData.postMessage(
                            "The grave at (" + currentTile.getCol() + ", " + currentTile.getRow()
                                    + ") was destroyed!" + released);
                }
            }
        }
    }

    void applyProjectileDamageToBarrel(PlantProjectile plantProj, Tile[][] dataTiles, int row, int col) {
        com.workshop.models.gameModels.entities.Barrel barrel = dataTiles[row][col].getBarrel();
        if (plantProj.getType() == PlantProjectileType.GRAPE) {
            if (!plantProj.hasAlreadyHit(barrel)) {
                plantProj.markHit(barrel);
                barrel.decreaseHP(plantProj.getDamage());
                bounceGrape(plantProj);
                if (barrel.getHp() <= 0) {
                    dataTiles[row][col].setBarrel(null);
                    com.workshop.models.gameModels.entities.zombies.zombieAbilities.BarrelRoll.releaseImps(row, col);
                }
            }
        } else {
            barrel.decreaseHP(plantProj.getDamage());

            if (plantProj.getType() == PlantProjectileType.BULB
                    || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                    || plantProj.getType() == PlantProjectileType.BULB_BLUE
                    || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
                plantProj.deflectDiagonallyOnce();
            } else {
                plantProj.onHit();
            }
            if (barrel.getHp() <= 0) {
                dataTiles[row][col].setBarrel(null);
                com.workshop.models.gameModels.entities.zombies.zombieAbilities.BarrelRoll.releaseImps(row, col);
            }
        }
    }

    void damageZombieFromPlantProjectile(Zombie zombie, PlantProjectile plantProj) {
        if (zombie == null || plantProj == null) return;
        int damage = plantProj.getDamage();
        if (plantProj.getType() != null && plantProj.getType().isStraightShooter()) {
            zombie.takeDamageHittingBarrel(damage);
        } else {
            zombie.takeDamage(damage);
        }
    }

    void applyProjectileHit(PlantProjectile plantProj, Zombie hitTarget, List<Zombie> zombies) {
        if (tryJugglerReflect(plantProj, hitTarget)) return;
        applyExplorerTorchFromProjectile(plantProj, hitTarget);
        applyProspectorIceFromProjectile(plantProj, hitTarget);
        plantProj.markHit(hitTarget);

        if (plantProj.getType() == PlantProjectileType.BULB
                || plantProj.getType() == PlantProjectileType.BULB_FOOD_EFFECT
                || plantProj.getType() == PlantProjectileType.BULB_BLUE
                || plantProj.getType() == PlantProjectileType.BULB_ORANGE) {
            plantProj.deflectDiagonallyOnce();
        } else if (!plantProj.consumePierce()) {
            plantProj.onHit();
        }
        if (plantProj.getType() == PlantProjectileType.POISON_PEA) {
            damageZombieFromPlantProjectile(hitTarget, plantProj);
            hitTarget.addEffect(new Poisoned(game.getElapsedTime(), plantProj.getDamage()));
        } else if (plantProj.getType() == PlantProjectileType.BUTTER) {
            hitTarget.addEffect(new Butter(game.getElapsedTime()));
            damageZombieFromPlantProjectile(hitTarget, plantProj);
        } else {
            damageZombieFromPlantProjectile(hitTarget, plantProj);
        }
        applySnowEffect(plantProj, hitTarget);
        applyFireEffect(plantProj, hitTarget);
        applySplashDamage(plantProj, hitTarget, zombies);
    }

    private boolean tryJugglerReflect(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.JUGGLER) return false;
        if (!DefenceSpin.canReflect(plantProj)) return false;
        hitTarget.beginJugglerSpin();
        DefenceSpin.reflectProjectile(plantProj);
        return true;
    }

    private void applyExplorerTorchFromProjectile(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.EXPLORER) return;
        if (isIcyProjectile(plantProj)) hitTarget.extinguishTorch();
        if (isFireProjectile(plantProj)) hitTarget.lightTorch();
    }

    private void applyProspectorIceFromProjectile(PlantProjectile plantProj, Zombie hitTarget) {
        if (hitTarget == null || hitTarget.getType() != ZombieType.PROSPECTOR) return;
        if (isIcyProjectile(plantProj)) hitTarget.extinguishDynamite();
    }

    private boolean isIcyProjectile(PlantProjectile plantProj) {
        return plantProj != null && (plantProj.getType() == PlantProjectileType.SNOW_PEA
                || plantProj.getType() == PlantProjectileType.WINTER_MELON);
    }

    private boolean isFireProjectile(PlantProjectile plantProj) {
        return plantProj != null && (plantProj.getType() == PlantProjectileType.FIRE_PEA
                || plantProj.getType() == PlantProjectileType.PEPPER);
    }

    private boolean isIcePlant(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return false;
        PlantType type = plant.getPlantType();
        return type == PlantType.ICEBERG_LETTUCE || type == PlantType.ICE_SHROOM
                || type == PlantType.SNOW_PEA || type == PlantType.WINTER_MELON;
    }

    private boolean isFirePlant(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return false;
        PlantType type = plant.getPlantType();
        return type == PlantType.JALAPENO || type == PlantType.FIRE_PEASHOOTER
                || type == PlantType.TORCHWOOD || type == PlantType.PEPPER_PULT;
    }

    void handleExplorerPlantCollision(Zombie zombie) {
        if (zombie.getPosition() == null) return;
        List<Plant> plants = game.getCurrentGameData().getPlants();
        if (plants == null) return;
        Plant closest = null;
        float bestDist = Zombie.EXPLORER_BURN_RANGE;
        for (Plant plant : plants) {
            if (plant == null || plant.getHp() <= 0 || plant.getPosition() == null) continue;
            if (plant.getRow() != zombie.getRow() || plant.isCatCursed()) continue;
            if (plant.getPosition().x >= zombie.getPosition().x) continue;
            float dist = zombie.getPosition().x - plant.getPosition().x;
            if (dist < bestDist) {
                bestDist = dist;
                closest = plant;
            }
        }
        if (closest == null) return;
        if (isIcePlant(closest)) zombie.extinguishTorch();
        if (isFirePlant(closest)) zombie.lightTorch();
        if (zombie.isTorchLit()) closest.die();
        else zombie.prepareForAttacking(closest);
    }
    private void applySnowEffect(PlantProjectile plantProj, Zombie hitTarget) {
        if (isIcyProjectile(plantProj)) hitTarget.extinguishDynamite();
        if ((plantProj.getType() == PlantProjectileType.SNOW_PEA
                || plantProj.getType() == PlantProjectileType.WINTER_MELON)
                && game.getStrategyType() != GameStrategyType.FROZEN_LAND) {
             float duration = plantProj.getEffectDurationSeconds() > 0
                    ? plantProj.getEffectDurationSeconds() : Chilled.DEFAULT_DURATION_SECONDS;
            hitTarget.addEffect(new Chilled(game.getElapsedTime(), duration));
        }
    }
    private void applyFireEffect(PlantProjectile plantProj, Zombie hitTarget) {
        if (plantProj.getType() == PlantProjectileType.FIRE_PEA
                || plantProj.getType() == PlantProjectileType.PEPPER) {
            for (Effect effect : new ArrayList<>(hitTarget.getEffects())) {
                if (effect instanceof Chilled) ((Chilled) effect).expireNow();
                if (effect instanceof ZombieFrozen) ((ZombieFrozen) effect).expireNow();
            }
        }
    }
    private void applySplashDamage(PlantProjectile plantProj, Zombie hitTarget, List<Zombie> zombies) {
        if (plantProj.getSplashDamage() <= 0) return;
        for (Zombie other : zombies) {
            if (other == hitTarget || other.isHypnotized()
                    || other.isDeadOrDying()) continue;
            if (other.getRow() == hitTarget.getRow() && other.getColumn() == hitTarget.getColumn())
                other.takeDamage(plantProj.getSplashDamage());
        }
    }

    boolean applyProjectileToPlant(Projectile projectile, Plant targetPlant) {
        boolean octopusShot = projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile ozp
                && ozp.getThrower() != null
                && ozp.getThrower().getType() == com.workshop.models.gameModels.enums.ZombieType.OCTOPUS;
        if (octopusShot) {
            com.workshop.models.gameModels.entities.projectile.ZombieProjectile octopusProj =
                    (com.workshop.models.gameModels.entities.projectile.ZombieProjectile) projectile;
            if (!targetPlant.isOctopused()) {
                octopusProj.setPendingOctopusPlant(targetPlant);
            }
            projectile.onHit();
            return true;
        }
        boolean hunterIceShot = projectile instanceof com.workshop.models.gameModels.entities.projectile.ZombieProjectile zp
                && zp.getThrower() != null
                && zp.getThrower().getType() == com.workshop.models.gameModels.enums.ZombieType.HUNTER;
        if (hunterIceShot) {
            if (targetPlant.isFullyFrozen()) return false;
            targetPlant.increaseFreezeLevel();
            if (targetPlant.isFullyFrozen())
                com.workshop.models.gameModels.CurrentGameData.postMessage(targetPlant.getPlantType().getPlantName()
                        + " at (" + targetPlant.getTile().getCol() + ", "
                        + targetPlant.getTile().getRow() + ") is fully frozen by a Hunter ice shot!");
            projectile.onHit(); return true;
        }
        boolean reflectedIcyShot = projectile instanceof PlantProjectile icyPp
                && (icyPp.getType() == PlantProjectileType.SNOW_PEA
                    || icyPp.getType() == PlantProjectileType.WINTER_MELON);
        if (reflectedIcyShot) {
            targetPlant.increaseFreezeLevel();
            projectile.onHit(); return true;
        }
        targetPlant.takeDamage(projectile.getDamage());
        projectile.onHit();
        return true;
    }

    private void bounceGrape(PlantProjectile grape) {
        if (grape == null || grape.getSpeed() == null) return;
        com.badlogic.gdx.math.Vector2 speed = grape.getSpeed();
        if (Math.abs(speed.x) >= Math.abs(speed.y)) speed.x = -speed.x;
        else speed.y = -speed.y;
        if (grape.getPosition() != null) {
            grape.getPosition().x += Math.signum(speed.x) * 8f;
            grape.getPosition().y += Math.signum(speed.y) * 8f;
        }
    }
}
