package com.workshop.models.gameStrategies.miniGames;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameStrategies.GameStrategy;
import com.workshop.models.Vase;
import com.workshop.services.PlayerSessionService;

public class VaseBreaker implements GameStrategy {
    private Game game;
    private boolean winHandled = false;

    public VaseBreaker(Game game) {
        this.game = game;
    }

    @Override
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return; // Null-Check ایمنی

        // رفع باگ IndexOutOfBounds: ستون‌های زمین بازی از 0 تا 8 هستند.
        // کوزه‌ها را از ستون 4 تا 8 (نیمه راست زمین) قرار می‌دهیم.
        for (int row = 0; row < 5; row++) {
            for (int col = 4; col < 9; col++) {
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
    public void spawnZombies() {
    }

    @Override
    public boolean checkWining() {
        if (winHandled) return true; // جلوگیری از تکرار ذخیره در دیتابیس

        CurrentGameData data = game.getCurrentGameData();
        if (data == null) return false;

        boolean allVasesBroken = true;

        for (int col = 0; col < 9; col++) {
            for (int row = 0; row < 5; row++) {
                Tile tile = data.findTile(row, col);
                if (tile != null && tile.getVase() != null) {
                    allVasesBroken = false;
                    break;
                }
            }
            if (!allVasesBroken) break;
        }

        boolean noZombiesAlive = data.getZombies().isEmpty();
        boolean win = allVasesBroken && noZombiesAlive;

        if (win && !winHandled) {
            winHandled = true;
            if (GeneralApp.getCurrentPlayer() != null) {
                GeneralApp.getCurrentPlayer().increasePassedMinigames();
                new PlayerSessionService().persistCurrentPlayer();
            }
            return true;
        }
        return false;
    }

    @Override
    public void sunMaking() {
    }

    @Override
    public void onTick(float delta) {
    }

    @Override
    public void handleSurroundingEffect(float delta) {
    }
}
