package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


public class BowlingWallNut extends Entity {


    public static final float MIN_Y = 50f;
    public static final float MAX_Y = 450f;


    protected static final float SAME_ZOMBIE_HIT_COOLDOWN = 0.45f;

    protected double velocityX = 10.0;
    protected double velocityY = 0.0;
    protected int damage = 200;
    protected boolean hasBouncedOnce = false;
    protected int hitCount = 0;
    protected boolean removed = false;
    protected Tile currentTile;


    private final Map<Zombie, Float> recentlyHit = new HashMap<>();

    @Override

    public void update(float delta) {
        if (removed || this.getPosition() == null) return;

        tickHitCooldowns(delta);

        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;
        this.getPosition().x += velocityX * ticksElapsed;
        this.getPosition().y += velocityY * ticksElapsed;




        clampInsideBoard();

        updateTileLocation();

        if (this.getColumn() > 10) {
            kill();
            return;
        }

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        ArrayList<Zombie> zombies = new ArrayList<>(gameData.getZombies());
        for (Zombie zombie : zombies) {
            if (zombie == null || zombie.getHp() <= 0) continue;
            if (recentlyHit.containsKey(zombie)) continue;
            if (!isColliding(zombie)) continue;

            recentlyHit.put(zombie, SAME_ZOMBIE_HIT_COOLDOWN);
            onHitZombie(zombie);



            if (removed || !continuesAfterHit()) return;
        }
    }

    private void tickHitCooldowns(float delta) {
        if (recentlyHit.isEmpty()) return;
        Iterator<Map.Entry<Zombie, Float>> iterator = recentlyHit.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Zombie, Float> entry = iterator.next();
            float remaining = entry.getValue() - delta;
            if (remaining <= 0f || entry.getKey() == null || entry.getKey().getHp() <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    private void clampInsideBoard() {
        if (this.getPosition().y < MIN_Y) {
            this.getPosition().y = MIN_Y;
            if (velocityY < 0) velocityY = -velocityY;
        } else if (this.getPosition().y > MAX_Y) {
            this.getPosition().y = MAX_Y;
            if (velocityY > 0) velocityY = -velocityY;
        }
    }

    public int getColumn() {
        return (int) (this.getPosition().x / 100);
    }

    public int getRow() {
        return (int) (this.getPosition().y / 100);
    }

    public void setCurrentTile(Tile currentTile) {
        this.currentTile = currentTile;
    }


    public float getVelocityX() {
        return (float) velocityX;
    }

    public float getVelocityY() {
        return (float) velocityY;
    }


    public int getHitCount() {
        return hitCount;
    }

    public boolean isRemoved() {
        return removed;
    }

    private void updateTileLocation() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        Tile newTile = gameData.findTile(getRow(), getColumn());

        if (currentTile != newTile) {
            removeFromCurrentTile();
            if (newTile != null) {
                currentTile = newTile;
                if (currentTile.getBowlingWallNuts() != null) {
                    currentTile.getBowlingWallNuts().add(this);
                }
            }
        }
    }

    protected void removeFromCurrentTile() {
        if (currentTile != null) {
            if (currentTile.getBowlingWallNuts() != null) {
                currentTile.getBowlingWallNuts().remove(this);
            }
            currentTile = null;
        }
    }


    protected void kill() {
        if (removed) return;
        removed = true;
        removeFromCurrentTile();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) gameData.unregisterEntity(this);
    }

    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(zombie.getHp() - damage);
        deflectAfterHit();
        return "";
    }


    protected void deflectAfterHit() {
        hitCount++;
        double speed = Math.abs(velocityX) > 0.001 ? Math.abs(velocityX) : 10.0;

        if (!hasBouncedOnce) {
            hasBouncedOnce = true;
            velocityY = (Math.random() > 0.5) ? speed : -speed;
        } else if (Math.abs(velocityY) < 0.001) {
            velocityY = speed;
        } else {
            velocityY = -velocityY;
        }
    }


    protected boolean continuesAfterHit() {
        return false;
    }

    protected boolean isColliding(Entity other) {
        if (other == null || other.getPosition() == null || this.getPosition() == null) return false;
        return Math.abs(this.getPosition().x - other.getPosition().x) < 50 &&
                Math.abs(this.getPosition().y - other.getPosition().y) < 50;
    }
}
