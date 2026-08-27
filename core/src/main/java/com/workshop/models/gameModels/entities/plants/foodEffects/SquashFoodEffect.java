package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SquashFoodEffect implements PlantFoodEffect {
    private static final float HOP_SECONDS = 0.7f;
    private static final int TARGETS = 2;

    private final List<Zombie> hops = new ArrayList<>();
    private int hopIndex = -1;
    private float hopSeconds = 0f;
    private boolean jumpingLeft = false;
    private boolean started = false;
    private boolean finished = false;

    public boolean isJumpingLeft() {
        return jumpingLeft;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!started) {
            started = true;
            pickTargets(plant);
            if (hops.isEmpty()) {
                finished = true;
                plant.setDisplayTile(null);
                return;
            }
            startHop(plant, 0);
        }

        hopSeconds += delta;
        if (hopSeconds < HOP_SECONDS) return;

        crushCurrent();
        int next = hopIndex + 1;
        if (next < hops.size()) {
            startHop(plant, next);
        } else {
            plant.setDisplayTile(null);
            finished = true;
        }
    }

    private void pickTargets(Plant plant) {
        hops.clear();
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        if (data == null) return;
        List<Zombie> candidates = new ArrayList<>();
        for (Zombie zombie : data.getZombies()) {
            if (zombie == null || zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
            candidates.add(zombie);
        }
        Collections.shuffle(candidates);
        for (int i = 0; i < Math.min(TARGETS, candidates.size()); i++) {
            hops.add(candidates.get(i));
        }
    }

    private void startHop(Plant plant, int index) {
        hopIndex = index;
        hopSeconds = 0f;
        Zombie zombie = hops.get(index);
        Tile home = plant.getTile();
        Tile target = tileOf(zombie, home);
        jumpingLeft = target != null && home != null && target.getCol() < home.getCol();
        plant.setDisplayTile(target != null ? target : home);
        CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " crushed a random zombie!");
    }

    private void crushCurrent() {
        if (hopIndex < 0 || hopIndex >= hops.size()) return;
        Zombie zombie = hops.get(hopIndex);
        if (zombie != null && !zombie.isDeadOrDying() && !zombie.isHypnotized()) {
            zombie.takeExplosionDamage(1800);
        }
    }

    private Tile tileOf(Zombie zombie, Tile fallback) {
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        if (data != null && zombie != null) {
            Tile tile = data.findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null) return tile;
        }
        return fallback;
    }

    @Override
    public void executeEffect(Plant plant) {
        if (!started) {
            started = true;
            pickTargets(plant);
            if (!hops.isEmpty()) startHop(plant, 0);
        }
    }

    @Override
    public void reset() {
        hops.clear();
        hopIndex = -1;
        hopSeconds = 0f;
        jumpingLeft = false;
        started = false;
        finished = false;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }
}
