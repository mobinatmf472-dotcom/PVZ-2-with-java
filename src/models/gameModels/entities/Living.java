package models.gameModels.entities;

public abstract class Living extends Entity{
    private int hp;

    public void decreaseHP(){}
    public void increaseHP(){}
    public void dying(){}

    public int getHp() {
        return hp;
    }
}
