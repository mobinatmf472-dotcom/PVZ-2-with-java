package models.gameModels.entities;

public abstract class Living extends Entity{
    private int hp;
    private boolean isAlive=true;

    public void decreaseHP(){}
    public void increaseHP(){}
    public void dying(){}

    public int getHp() {
        return hp;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void die(){}
}
