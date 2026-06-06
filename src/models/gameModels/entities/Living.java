package models.gameModels.entities;

public abstract class Living extends Entity{
    private int HP;

    public void decreaseHP(){}
    public void increaseHP(){}
    public void dying(){}

    public int getHP() {
        return HP;
    }
}
