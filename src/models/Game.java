package models;
import gameStrategies.GameStrategy;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

import java.util.List;

public class Game {
    int chapterLevel, chapter;
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Entity> currentLivingThings;
    private int elapsedTick;
    private List<Wave> waves;

    GameStrategy gameStrategy;
}
