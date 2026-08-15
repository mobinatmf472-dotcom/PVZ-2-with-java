package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class BowlingWallNut extends Entity {
    protected double velocityX = 10.0;
    protected double velocityY = 0.0;
    protected int damage = 200;
    protected boolean hasBouncedOnce = false;
    protected Tile currentTile;

    @Override
    // هر فریم حرکت و برخورد گردوی بولینگ را بر اساس delta به‌روز می‌کند
    public String update(float delta) {
        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;
        this.getPosition().x += velocityX * ticksElapsed;
        this.getPosition().y += velocityY * ticksElapsed;

        updateTileLocation();

        if (this.getColumn() > 10) {
            removeFromCurrentTile();
            CurrentGameData.getCurrentGameData().unregisterEntity(this);
            return "it is got out of the field.";
        }

        if (this.getPosition().y <= 50 || this.getPosition().y >= 450) {
            velocityY = -velocityY;
        }

        ArrayList<Zombie> zombies = CurrentGameData.getCurrentGameData().getZombies();
        for (Zombie zombie : zombies) {
            if (isColliding(zombie)) {
                return onHitZombie(zombie);
            }
        }
        return "";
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

    private void removeFromCurrentTile() {
        if (currentTile != null) {
            if (currentTile.getBowlingWallNuts() != null) {
                currentTile.getBowlingWallNuts().remove(this);
            }
            currentTile = null;
        }
    }

    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(zombie.getHp() - damage);

        if (!hasBouncedOnce) {
            velocityY = (Math.random() > 0.5) ? velocityX : -velocityX;
            hasBouncedOnce = true;
        } else {
            velocityY = -velocityY;
        }

        return "Bowling WallNut hit a zombie and bounced!";
    }

    protected boolean isColliding(Entity other) {
        return Math.abs(this.getPosition().x - other.getPosition().x) < 50 &&
                Math.abs(this.getPosition().y - other.getPosition().y) < 50;
    }
}
