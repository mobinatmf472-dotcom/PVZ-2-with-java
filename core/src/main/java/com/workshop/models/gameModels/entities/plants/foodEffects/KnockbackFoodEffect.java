package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class KnockbackFoodEffect implements PlantFoodEffect {
    private final float pushDistanceUnits;
    private final float animationSeconds;
    private float currentSeconds = 0f;
    private boolean finished = false;

    public KnockbackFoodEffect(float pushDistanceUnits, float animationDurationTicks) {
        this.pushDistanceUnits = pushDistanceUnits;
        // Same legacy-tick convention as the other food effects: 10 ticks = 1 second.
        this.animationSeconds = animationDurationTicks / 10f;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        currentSeconds += delta;
        if (currentSeconds >= animationSeconds) {
            executeEffect(plant);
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        Tile centerTile = plant.getTile();
        if (centerTile == null) return;

        List<Tile> pushTiles = new ArrayList<>();
        pushTiles.add(centerTile);
        pushTiles.addAll(TiledService.getInstance().getTilesAheadInRow(centerTile));

        for (Tile tile : pushTiles) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (zombie.isDeadOrDying() || zombie.isHypnotized()) continue;
                // Zombies move toward negative x; pushing back means increasing x.
                zombie.changePosition(new Vector2(pushDistanceUnits, 0f));
            }
        }
    }

    @Override
    public void reset() {
        this.currentSeconds = 0f;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
