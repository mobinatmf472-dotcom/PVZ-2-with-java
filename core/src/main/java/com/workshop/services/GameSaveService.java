package com.workshop.services;

import com.workshop.ObjectDTO.*;
import com.workshop.factories.*;
import com.workshop.models.*;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.*;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.*;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.GameStrategyType;

import java.time.LocalDateTime;
import java.util.*;

public class GameSaveService {
    public static GameSaveDTO createDTO(CurrentGameData data, String chapterName) {
        if (data == null || data.getCurrGame() == null) return null;
        Game game = data.getCurrGame();
        GameSaveDTO dto = new GameSaveDTO();
        dto.saveId = UUID.randomUUID().toString();
        dto.savedAt = LocalDateTime.now().toString();
        dto.chapterName = chapterName;
        dto.chapterNumber = game.getChapter();
        dto.chapterLevel = game.getChapterLevel();
        dto.strategyType = game.getStrategyType();
        dto.specialLevelType = game.getSpecialLevelType();
        dto.timedWarTargetKills = game.getTimedWarTargetKills();
        dto.timedWarDurationSeconds = game.getTimedWarDurationSeconds();
        dto.timedWarMissionCompleted = data.isTimedWarMissionCompleted();
        dto.recentZombieKillTimestamps = data.getRecentZombieKillTimestampsSnapshot();
        dto.maxPlantLosses = game.getMaxPlantLosses();
        dto.gameOver = game.isGameOver();
        dto.sunAmount = data.getSunAmount();
        dto.plantFoodCount = data.getPlantFoodCount();
        dto.elapsedTime =  data.getElapsedTime();//l
        dto.killedZombies = data.getKilledZombies();
        dto.plantsLostCount = data.getPlantsLostCount();
        dto.zombiesKilledWithLawnMover = data.getZombiesKilledWithLawnMover();
        dto.zombiesKilledInFirstColumn = data.getZombiesKilledInFirstColumn();
        dto.allowedZombies = new ArrayList<>(game.getAllowedZombies());
        if (data.getChosenPlants() != null) dto.chosenPlants = new ArrayList<>(data.getChosenPlants());
        if (data.getBoostedPlantTypes() != null) dto.boostedPlantTypes = new ArrayList<>(data.getBoostedPlantTypes());
        dto.lastPlantingTimes = new HashMap<>(data.getLastPlantingTimes());
        for (Tile[] row : data.getGamePlay()) for (Tile tile : row) if (tile != null) dto.tiles.add(tile.toDTO());
        for (Plant plant : data.getPlants()) dto.plants.add(plant.toDTO());
        for (Zombie zombie : data.getZombies()) dto.zombies.add(zombie.toDTO());
        for (Sun sun : data.getSunsOnFloor()) dto.suns.add(sun.toDTO());
        for (Projectile projectile : data.getProjectiles()) {
            if (projectile instanceof PlantProjectile pp) dto.projectiles.add(pp.toDTO());
            else if (projectile instanceof ZombieProjectile zp) dto.projectiles.add(zp.toDTO());
        }
        for (LawnMover lawnMover : data.getLawnMovers()) dto.lawnMovers.add(lawnMover.toDTO());
        return dto;
    }

    public static CurrentGameData restore(GameSaveDTO dto) {
        if (dto == null) return null;
        Game game = new Game(dto.allowedZombies, new ArrayList<>(), dto.chapterNumber, dto.chapterLevel,
                dto.strategyType != null ? dto.strategyType : GameStrategyType.NORMAL);
        game.setSpecialLevelType(dto.specialLevelType);
        game.setTimedWarTargetKills(dto.timedWarTargetKills);
        game.setTimedWarDurationSeconds(dto.timedWarDurationSeconds);
        game.setMaxPlantLosses(dto.maxPlantLosses);
        game.setGameOver(dto.gameOver);
        game.setSurroundingSetUp(true); // saved have once done the setup
        CurrentGameData data = new CurrentGameData(game);
        game.setCurrentGameData(data);
        data.setCurrGame(game);
        Tile[][] map = new TileSaveLoader().createRestoredMap(dto.tiles, Game.ROWS, Game.TOTAL_COLS);
        for (int rowIndex = 0; rowIndex < map.length; rowIndex++) for (int colIndex = 0; colIndex < map[0]
            .length; colIndex++) data.setTile(rowIndex, colIndex, map[rowIndex][colIndex]);
        data.clearLawnMovers();
        data.setElapsedTime(dto.elapsedTime);
        data.setSunAmount(dto.sunAmount);
        data.setPlantFoodCount(dto.plantFoodCount);
        data.setKilledZombies(dto.killedZombies);
        data.setTimedWarMissionCompleted(dto.timedWarMissionCompleted);
        data.restoreRecentZombieKillTimestamps(dto.recentZombieKillTimestamps);
        data.setPlantsLostCount(dto.plantsLostCount);
        data.setZombiesKilledWithLawnMover(dto.zombiesKilledWithLawnMover);
        data.setZombiesKilledInFirstColumn(dto.zombiesKilledInFirstColumn);
        data.setChosenPlants(dto.chosenPlants);
        data.setBoostedPlantTypes(dto.boostedPlantTypes);
        data.getLastPlantingTimes().clear();
        if (dto.lastPlantingTimes != null) data.getLastPlantingTimes().putAll(dto.lastPlantingTimes);
        PlantSaveLoader plantLoader = new PlantSaveLoader(new PlantFactory());
        for (Plant plant : plantLoader.createRestoredPlants(dto.plants)) {
            Tile tile = data.findTile(plant.getSavedRow(), plant.getSavedCol());
            if (tile != null) plant.setTile(tile);
            data.spawnPlant(plant);
        }
        for (Zombie zombie : new ZombieSaveLoader().createRestoredZombies(dto.zombies)) data.spawnZombie(zombie);
        new SunSaveLoader().createRestoredSuns(dto.suns, data);
        new ProjectileSaveLoader().createRestoredProjectiles(dto.projectiles, data);
        for (LawnMover mover : new LawnMoverSaveLoader().createRestoredLawnMovers(dto.lawnMovers)) data
                .registerEntity(mover);
        GeneralApp.getInstance().setCurrentGameData(data);
        return data;
    }
}
