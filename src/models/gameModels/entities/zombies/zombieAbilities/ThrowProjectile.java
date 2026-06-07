package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.ZombieProjectile;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.Direction;

import java.util.Map;

public class ThrowProjectile implements ZombieAbility {
    private Map<Direction,Integer> directionsAndCount;///final
    private ZombieProjectile projectile;//final

    private Plant findTarget(Direction dir, int whichOne){return null;}

    private void throwProjectile(){}

    @Override
    public void update() {

    }
}
