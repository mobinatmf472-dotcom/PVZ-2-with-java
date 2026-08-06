package com.workshop.models.gameStrategies.miniGames;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameStrategies.GameStrategy;
import com.workshop.models.Vase;
import com.workshop.services.PlayerSessionService;

public class VaseBreaker implements GameStrategy {
    private Game game;

    public VaseBreaker(Game game) {
        this.game = game;
    }

    @Override
    // زمین مینی‌گیم کوزه‌شکن را با کوزه‌ها آماده می‌کند
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();

        for (int row = 0; row < 5; row++) {
            for (int col = 5; col < 10; col++) {
                Vase.Type type;
                int rand = (int) (Math.random() * 100);

                if (rand < 10) {
                    type = Vase.Type.GARGANTUAR_VASE;
                } else if (rand < 40) {
                    type = Vase.Type.PLANT_VASE;
                } else {
                    type = Vase.Type.NORMAL;
                }

                Tile tile = gameData.findTile(row, col);
                if (tile != null) {
                    tile.setVase(new Vase(type, row, col));
                }
            }
        }
    }

    @Override
    public String spawnZombies() {
        return "";
    }

    @Override
    // شرط برد مینی‌گیم کوزه‌شکن را بررسی می‌کند
    public boolean checkWining() {
        CurrentGameData data = game.getCurrentGameData();
        boolean allVasesBroken = true;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 5; j++) {
                Vase entity = data.findTile(j, i).getVase();
                if (entity != null) {
                    allVasesBroken = false;
                    break;
                }
            }
        }
        boolean noZombiesAlive = data.getZombies().isEmpty();

        boolean win =  allVasesBroken && noZombiesAlive;
        if(win){
            GeneralApp.getCurrentPlayer().increasePassedMinigames();
            new PlayerSessionService().persistCurrentPlayer();
            return win;
        }
        return false;
    }

    @Override
    public String sunMaking() {
        return "";
    }

    @Override
    public void onTick(float delta) {
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }
}
