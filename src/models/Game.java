package models;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.GameStrategy;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

import java.util.List;

public class Game {
    private int chapterLevel, chapter;
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Sun> gameSuns;
    private List<Wave> waves;
    private GameStrategy gameStrategy;


    //left;
}
