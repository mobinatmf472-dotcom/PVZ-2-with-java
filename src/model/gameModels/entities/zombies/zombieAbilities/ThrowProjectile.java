package model.gameModels.entities.zombies.zombieAbilities;

import model.gameModels.entities.ZombieProjectile;
import model.gameModels.entities.plants.Plant;
import model.gameModels.enums.Direction;

import java.util.Map;

public class ThrowProjectile implements ZombieAbility {
    private Map<Direction,Integer> directionsAndCount;
    private ZombieProjectile projectile;

    private Plant findTarget(Direction dir, int whichOne){return null;}

    private void throwProjectile(){}

    @Override
    public void update() {

    }
}
