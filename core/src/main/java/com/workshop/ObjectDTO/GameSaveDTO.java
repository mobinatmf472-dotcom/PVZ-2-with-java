package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.*;
import java.util.*;

public class GameSaveDTO {
    public String saveId;
    public String savedAt;
    public String chapterName;
    public int chapterNumber;
    public int chapterLevel;
    public GameStrategyType strategyType;
    public SpecialLevelType specialLevelType;
    public int timedWarTargetKills;
    public float timedWarDurationSeconds;
    public boolean timedWarMissionCompleted;
    public List<Float> recentZombieKillTimestamps = new ArrayList<>();
    public int maxPlantLosses;
    public boolean gameOver;
    public int sunAmount;
    public int plantFoodCount;
    public float elapsedTime;
    public int killedZombies;
    public int plantsLostCount;
    public int zombiesKilledWithLawnMover;
    public int zombiesKilledInFirstColumn;
    public List<ZombieType> allowedZombies = new ArrayList<>();
    public List<PlantType> chosenPlants = new ArrayList<>();
    public List<PlantType> boostedPlantTypes = new ArrayList<>();
    public List<TileDTO> tiles = new ArrayList<>();
    public List<PlantDTO> plants = new ArrayList<>();
    public List<ZombieDTO> zombies = new ArrayList<>();
    public List<SunDTO> suns = new ArrayList<>();
    public List<ProjectileDTO> projectiles = new ArrayList<>();
    public List<LawnMoverDTO> lawnMovers = new ArrayList<>();
    public Map<String, Float> lastPlantingTimes = new HashMap<>();
}
