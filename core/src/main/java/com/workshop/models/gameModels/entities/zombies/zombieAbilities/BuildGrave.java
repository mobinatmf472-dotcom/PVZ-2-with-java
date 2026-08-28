package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

public class BuildGrave implements ZombieAbility {

    private static final int GRAVES_TO_BUILD = 2;
    private float castDurationSeconds = 2.0f;
    private float cooldownSeconds = 15.0f;
    private static final int MAX_TRIES = 40;
    private static final int MAX_GRAVES_ON_BOARD = 8;

    private final Zombie self;
    private boolean isCasting = false;
    private float castCounter = 0;
    private float lastCastSeconds = 0;
    private boolean timerInitialized = false;

    public BuildGrave(Zombie self) {
        this.self = self;
    }

    @Override
    public void configureTiming(float actionDurationSeconds, float cooldownSeconds) {
        if (!Float.isNaN(actionDurationSeconds) && actionDurationSeconds > 0f) {
            this.castDurationSeconds = actionDurationSeconds;
        }
        if (!Float.isNaN(cooldownSeconds) && cooldownSeconds > 0f) {
            this.cooldownSeconds = cooldownSeconds;
        }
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
    // هر فریم زمان ساخت قبر جدید را بررسی می‌کند
    public void update(float delta) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        float currentSeconds = gameData.getElapsedTime();

        if (!timerInitialized) {
            timerInitialized = true;
            lastCastSeconds = currentSeconds;
        }

        if (!isCasting) {
            if (currentSeconds - lastCastSeconds >= cooldownSeconds) {
                isCasting = true;
                castCounter = 0;
                lastCastSeconds = currentSeconds;
                self.triggerAbilityAnimation(castDurationSeconds);
            }
            return;
        }

        castCounter += delta;
        if (castCounter >= castDurationSeconds) {
            buildGraves();
            isCasting = false;
            castCounter = 0;
        }
    }
}
