package models.gameModels.entities;

public abstract class Living extends Entity{
    private int hp;
    private final int firstHp;
    private boolean isAlive=true;

    public void decreaseHP(int decreasing){
        hp -= decreasing;
        if (hp <=0)
            die();
    }
    public void increaseHP(int increasing){
        hp += increasing;
    }


    public int getHp() {
        return hp;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void die(){
        hp =0;
        isAlive=false;
    }

    public int getFirstHp() {
        return firstHp;
    }
}
