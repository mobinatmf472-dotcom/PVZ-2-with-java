package models.gameStrategies;

import models.Game;
import models.GeneralApp;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import services.SettingsService;

import java.util.ArrayList;
import java.util.List;

public abstract class NormalGame implements GameStrategy {
    private Game game;
    private List<Wave> waves;
    private int zombieSpawnCooldown;
    private int spawnSunCooldown;
    private Wave currentWave;
    private int rowsCount = 5;

    private int lastZombieSpawnTick = 50;
    private int lastSunSpawnTick = 0;

    NormalGame(Game game) {
        this.game = game;
        this.waves = game.getWaves();
    }


    @Override
    public void setUpSurrounding() {
        //nothing special to happen
    }

    @Override
    public String spawnZombies() {
        String result = "";
        ArrayList<Entity> game1 = this.game.getCurrentGameData().getCurrentLivingThings();

        if (currentWave.isAllSpwaned()) {
            int allHp = 0;
            for (int i = 0; i < game1.size(); i++) {
                if (game1.get(i) instanceof Zombie) allHp += ((Zombie) game1.get(i)).getHp();
            }

            if (allHp <= currentWave.getAllHp() / 4) {
                currentWave = waves.get(currentWave.getIndex() + 1);
                result = "spawn zombies at wave" + currentWave.getIndex();
            }
        }

        if (GeneralApp.getCurrentGameData().getElapsedTick() - lastZombieSpawnTick >= zombieSpawnCooldown) {
            int index = (int) (Math.random() * 100) % currentWave.getZombies().size();
            Zombie zombie = currentWave.getZombies().get(index);
            int x = 9 * 100; int y = index % rowsCount * 100;
            // set the position by y and x

            currentWave.getZombies().remove(zombie);

            if (currentWave.getZombies().size() == 0) currentWave.setAllSpwaned(true);

            game1.add(zombie);
        }

        return result;
    }

    @Override
    public boolean checkWining() {
        if (currentWave.getIndex() + 1 == waves.size() && currentWave.isAllSpwaned()) {
            if (currentWave.getAllHp() <= 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void sunMaking() {
        SettingsService settingsService = new SettingsService();
        this.spawnSunCooldown = (int) (Math.max ((int)(GeneralApp.getCurrentGameData().getElapsedTick() / 20 + 6), 12) * settingsService.getSunDropRateMultiplier());

        if (GeneralApp.getCurrentGameData().getElapsedTick() - lastSunSpawnTick >= spawnSunCooldown) {
            int x = (int) (Math.random() * 100) % 9;
            int y = (int) (Math.random() * 100) % rowsCount;
            Tile[][] tiles = game.getGameplay();

            int type = (int) (Math.random() * 1000) % 20;
            Sun sun = new Sun();
            sun.setTile(tiles[x][y]);
            switch (type) {
                case 0:
                    sun.setRadioactive(true);
                    sun.setValue(25);
                    break;
                case 1: case 2: case 3:
                    sun.setValue(100);
                    break;
                default:
                    sun.setValue(25);
            }
        }
    }

    @Override
    public void onTick() {
        //nothing special to happen
    }

    @Override
    public void handleSurroundingEffect() {
        //nothing special to happen
    }
}
