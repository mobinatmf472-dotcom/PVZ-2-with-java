package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.tiles.GraveTile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

public class BuildGrave implements ZombieAbility {

    private static final int GRAVES_TO_BUILD = 2;
    private static final int CAST_DURATION_TICKS = 20;
    private static final int COOLDOWN_TICKS = 50;

    private boolean isCasting = false;
    private int castStartTick = -1;
    private int lastTickOfDoingIt = -9999;

    private void buildGrave() {
        for (int i = 0; i < GRAVES_TO_BUILD; i++) {
            int x = ThreadLocalRandom.current().nextInt(1, 10);
            int y = ThreadLocalRandom.current().nextInt(1, 6);

            Tile[][] gamePlay = GeneralApp.getCurrentGameData().getGamePlay();
            Tile currentTile = gamePlay[y][x];


            // اگر خانه خالی/مناسب نبود، قبر نساز
            if (currentTile == null || currentTile instanceof GraveTile) {
                i--;
                continue;
            }

            // اگر روی خانه چیزی هست، اینجا باید طبق منطق بازی تصمیم بگیری:
            // مثلا یا ردش کنی، یا گیاه را حذف کنی، یا اجازه ساخت ندهی.
            boolean occupied = false;
            for (Entity entity : GeneralApp.getCurrentGameData().getCurrentLivingThings()) {
                if (entity.getPosition().x == x && entity.getPosition().y == y) {
                    occupied = true;
                    break;
                }
            }

            if (occupied) {
                i--;
                continue;// اگر موجودیتی اونجا بود قبر نمیزاریم براش
            }

            GeneralApp.getCurrentGameData().setTile(x, y, new GraveTile());
        }
    }

    @Override
    public void update() {
        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

        // شروع کست
        if (!isCasting && currentTick - lastTickOfDoingIt >= COOLDOWN_TICKS) {
            isCasting = true;
            castStartTick = currentTick;
        }

        // در حال کست
        if (isCasting) {
            if (currentTick - castStartTick >= CAST_DURATION_TICKS) {
                buildGrave();
                isCasting = false;
                lastTickOfDoingIt = currentTick;
            }
        }
    }
}
