package models.gameModels;

public class Vec2 {
   public float x;
   public float y;

    public Vec2(float x, float y) {
        this.x = x;
        this.y = y;
    }


    public float distanceTo(Vec2 other) {
        return (float) Math.hypot(other.x - this.x, other.y - this.y);
    }

}
