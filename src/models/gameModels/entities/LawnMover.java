package models.gameModels.entities;

import ObjectDTO.LawnMoverDTO;
import models.gameModels.Vec2;

public class LawnMover extends Entity implements Moveable {

    private int line;
    private double speed;
    private boolean isActive = false;
    private boolean isDestroyed = false;

    public LawnMover(int line, double speed) {
        this.line = line;
        this.speed = speed;
        this.position = new Vec2(-100f, line * 100f);
    }

    @Override
    public void changePosition(Vec2 distance) {
        if (this.position != null && distance != null) {
            this.position = new Vec2(
                this.position.x + distance.x,
                this.position.y + distance.y
            );
        }
    }

    public void setActive(boolean b) {
        this.isActive = b;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.isDestroyed = destroyed;
    }

    public int getLine() {
        return line;
    }

    @Override
    public String update() {
        if (isDestroyed || !isActive || this.position == null) {
            return "";
        }

        changePosition(new Vec2((float) speed, 0));

        if (this.position.x > 1000) {
            isDestroyed = true;
            isActive = false;
        }

        return "";
    }

    public double getSpeed() {
        return speed;
    }

    public LawnMoverDTO toDTO() {
        LawnMoverDTO dto = new LawnMoverDTO();

        dto.line = this.line;
        dto.speed = this.speed;
        dto.isActive = this.isActive;
        dto.isDestroyed = this.isDestroyed;

        if (this.position != null) {
            dto.x = this.position.x;
            dto.y = this.position.y;
        }

        return dto;
    }

    public void restoreFromDTO(LawnMoverDTO dto) {
        this.line = dto.line;
        this.speed = dto.speed;
        this.isActive = dto.isActive;
        this.isDestroyed = dto.isDestroyed;

        if (this.position == null) {
            this.position = new Vec2(dto.x, dto.y);
        } else {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }
    }
}
