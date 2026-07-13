package models.gameModels.entities;

public abstract class Living extends Entity{
    protected int hp;
    private final int firstHp;
    private boolean isAlive=true;

    protected Living(int firstHp) {
        this.hp=firstHp;
        this.firstHp=firstHp;
        super();
    }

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
        // 🌟 حذف خودکار از تمام لیست‌های CurrentGameData و تایل (سیستم مرکزی چرخه حیات)
        removeFromGame();
    }



    public int getFirstHp() {
        return firstHp;
    }

    public void setHp(int hp) {
        this.hp=hp;
    }
}
