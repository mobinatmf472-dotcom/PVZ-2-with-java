package model;
import gameStrategies.GameStrategy;
import model.gameModels.Wave;
import model.gameModels.entities.Entity;
import model.gameModels.entities.plants.Plant;
import model.gameModels.entities.zombies.Zombie;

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
