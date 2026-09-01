package com.workshop.factories;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.List;


public class ZombieSaveLoader {

    public List<Zombie> createRestoredZombies(List<ZombieDTO> savedZombieDtos) {
        List<Zombie> restoredZombies = new ArrayList<>();

        if (savedZombieDtos == null || savedZombieDtos.isEmpty()) {
            return restoredZombies;
        }

        for (ZombieDTO dto : savedZombieDtos) {

            Zombie rawZombie = ZombieFactory.createNewZombieForLoad(dto.zombieType);

            rawZombie.restoreFromDTO(dto);

            restoredZombies.add(rawZombie);
        }

        return restoredZombies;
    }
}
