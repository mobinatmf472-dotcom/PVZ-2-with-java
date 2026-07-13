package models;
import models.gameModels.entities.Sun;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Sun;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.tiles.Tile;
import models.gameStrategies.GameStrategy;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

import java.util.List;

public class Game {

    public Tile[][] getGameplay() {
        return gameplay;
    }

    public void setGameplay(Tile[][] gameplay) {
        this.gameplay = gameplay;
    }

    private Tile[][] gameplay;
    private int chapterLevel, chapter;
    private List<Zombie> allowedZombies;
    private List<Plant> allowedPlants;
    private List<Sun> gameSuns;
    private int elapsedTick;
    private List<Wave> waves;
    private GameStrategy gameStrategy;
    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    private CurrentGameData currentGameData;

    public double getElapsedTime() {
        return elapsedTick;
    }

    public GameStrategy getGameStrategy() {
        return gameStrategy;
    }

    public List<Sun> getSuns(){return gameSuns;}

    public void update () {
        // call all the updates of all living creatures

        // collision handling due to services
    }

    /** آیا بازی باخته شده؟ (زامبی بعد از مصرف ماشین چمن‌زنی به انتهای ردیف برسد) */
    private boolean gameOver = false;

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }
}
