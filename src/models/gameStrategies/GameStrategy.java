package models.gameStrategies;

public interface GameStrategy {
    public void setUpSurrounding();
    public void spawnZombies();
    public boolean checkWining();
    public void sunMaking();
    public void onTick();//do something special at a special time
    public void handleSurroundingEffect();
}
