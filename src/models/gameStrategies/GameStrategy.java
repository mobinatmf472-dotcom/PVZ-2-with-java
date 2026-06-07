package gameStrategies;

public interface GameStrategy {
    public void setUpSerrounding();
    public void spawnZombies();
    public boolean checkWining();
    public void sunMaking();
    public void onTick(); //do something special at a special time
}
