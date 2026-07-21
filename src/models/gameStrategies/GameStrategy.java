package models.gameStrategies;

public interface GameStrategy {
    public void setUpSurrounding();
    public String spawnZombies();
    public boolean checkWining();
    public String sunMaking();
    public void onTick();
    public void handleSurroundingEffect();

    default String checkLosing() {
        return null;
    }

    default void onPlantDying(models.gameModels.entities.plants.Plant plant) {
    }
}
