package models.gameModels.entities;

import models.gameModels.Vec2;

public abstract class Entity {
    private final int id;
    private static int nextId=1;
    protected Vec2 position;

    protected Entity() {
        this.id = nextId;
        nextId++;
    }

    public  void changePosition(Vec2 distance) {
        if (position == null || distance == null) return;
        position.x+= distance.x;
        position.y += distance.y;
    }

    public static int getNextId() {
        return nextId;
    }

    public Vec2 getPosition() {
        return position;
    }


    public int getRow(){
        return (int)(position.y/100);
    }

    public int getColumn(){
        return (int)(position.x/100);
    }

    public abstract String update();

    /**
     * 🌟 حذف کامل این موجود از بازی از طریق سیستم مرکزی چرخه حیات.
     * از همه لیست‌های CurrentGameData (و تایل مربوطه) یکجا حذف می‌شود.
     */
    public void removeFromGame() {
        models.gameModels.CurrentGameData gameData = models.gameModels.CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.unregisterEntity(this);
        }
    }

    public void setPosition(Vec2 position) {
        this.position = position;
    }
}
