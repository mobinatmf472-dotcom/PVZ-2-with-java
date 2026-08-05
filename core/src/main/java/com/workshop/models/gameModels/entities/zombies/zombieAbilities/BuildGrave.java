package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

public class BuildGrave implements ZombieAbility {

    private static final int GRAVES_TO_BUILD = 2;
    private static final int CAST_DURATION_TICKS = 20;
    private static final int COOLDOWN_TICKS = 150;
    private static final int MAX_TRIES = 40;
    private static final int MAX_GRAVES_ON_BOARD = 8;

    private final Zombie self;
    private boolean isCasting = false;
    private int castCounter = 0;
    private int lastCastTick = 0;
    private boolean timerInitialized = false;

    public BuildGrave(Zombie self) {
        this.self = self;
    }

    // قبرهای جدید روی زمین می‌سازد
    private void buildGraves() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        Tile[][] gamePlay = gameData.getGamePlay();

        int existingGraves = 0;
        for (Tile[] rowTiles : gamePlay) {
            for (Tile tile : rowTiles) {
                if (tile != null && tile.hasGrave()) existingGraves++;
            }
        }

        int built = 0;
        int tries = 0;

        while (built < GRAVES_TO_BUILD && existingGraves + built < MAX_GRAVES_ON_BOARD && tries < MAX_TRIES) {
            tries++;
            int row = ThreadLocalRandom.current().nextInt(0, gamePlay.length);
            int col = ThreadLocalRandom.current().nextInt(0, Game.PLAYABLE_COLS);

            Tile currentTile = gamePlay[row][col];
            if (currentTile == null || currentTile.hasGrave()) continue;
            if (!currentTile.getPlants().isEmpty() || !currentTile.getZombies().isEmpty()) continue;

            currentTile.setGrave(new Grave());
            built++;
            com.workshop.models.gameModels.CurrentGameData
                    .postMessage("Tomb Raiser threw a bone: a grave rose at (" + col + ", " + row + ")!");
        }
    }

    @Override
    // هر تیک زمان ساخت قبر جدید را بررسی می‌کند
    public void update() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        int currentTick = gameData.getElapsedTick();

        if (!timerInitialized) {
            timerInitialized = true;
            lastCastTick = currentTick;
        }

        if (!isCasting) {
            if (currentTick - lastCastTick >= COOLDOWN_TICKS) {
                isCasting = true;
                castCounter = 0;
                lastCastTick = currentTick;
            }
            return;
        }

        castCounter++;
        if (castCounter >= CAST_DURATION_TICKS) {
            buildGraves();
            isCasting = false;
            castCounter = 0;
        }
    }
}
