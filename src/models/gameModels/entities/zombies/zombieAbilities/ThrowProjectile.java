package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.ZombieProjectile;
import models.gameModels.enums.Direction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThrowProjectile implements ZombieAbility {
    private Map<Direction,Integer> directionsAndCount;
    ZombieProjectile projectile;

    private void throwProjectile(){}

    @Override
    public void update() {

    }
}
