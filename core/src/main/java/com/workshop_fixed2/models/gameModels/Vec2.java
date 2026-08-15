package com.workshop.models.gameModels;

public class Vec2 {
   public float x;
   public float y;

    public Vec2(float xPosition, float yPosition) {
        this.x = xPosition;
        this.y = yPosition;
    }

    public float distanceTo(Vec2 other) {
        return (float) Math.hypot(other.x - this.x, other.y - this.y);
    }

}
