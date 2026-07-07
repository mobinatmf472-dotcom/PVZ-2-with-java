package controllers;

import models.Game;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import services.SettingsService;

public class GameEngine {
    Game game;
    int tick;

    GameEngine (Game game){
        this.game = game;
    }

    public void setUpSurround () {
        game.getGameStrategy().setUpSurrounding();
    }
    
    public void run(){
        while (tick > 0) {
            StringBuilder result = new StringBuilder();
            GameStrategy gameStrategy = game.getGameStrategy();

            //check it's ended or not
            if (gameStrategy.checkWining()) {
                result.append("you won");
                return ;
            } else {
                for (Zombie zombie : game.getCurrentGameData().getZombies()) {
                    if (zombie.getPosition().x < 0 ) {
                        result.append("you lose");
                        return ;
                    }
                }
            }

            game.update();
            gameStrategy.sunMaking();
            gameStrategy.onTick();
            gameStrategy.handleSurroundingEffect();
            result.append(gameStrategy.spawnZombies());


            tick--;
        }
    }

    private void affectTheDifficultyInGame () {
        for (int i = 0; i < game.getCurrentGameData().getZombies().size(); i++) {
            SettingsService settingsService = new SettingsService();
            Zombie z = game.getCurrentGameData().getZombies().get(i);
            z.setHitPoints((int)(z.getHitPoints() * settingsService.getZombieHealthMultiplier()));
            z.setWavePointCost((int)(z.getWavePointCost() * settingsService.getSunDropRateMultiplier()));
            z.setHp((int)(z.getHp() * settingsService.getZombieHealthMultiplier()));
        }

        GameStrategy gameStrategy = game.getGameStrategy();

    }
}
