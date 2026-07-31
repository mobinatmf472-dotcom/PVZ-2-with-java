package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;
import java.util.List;

public class JalapenoZombieAbility implements ZombieAbility {
    private int timerTicks = 0;
    private final int EXPLODE_TIME = 100;
    private Zombie zombie;

    public JalapenoZombieAbility(Zombie zombie) {
        this.zombie = zombie;
    }

    @Override
    public void update() {
        if (zombie == null || zombie.getHp() <= 0) return;

        timerTicks++;
        if (timerTicks >= EXPLODE_TIME) {
            explode();
        }
    }

    // انفجار زامبی هالوپینو را اجرا می‌کند
    private void explode() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        int row = zombie.getRow();
        Tile[][] gamePlay = gameData.getGamePlay();

        models.gameModels.CurrentGameData.postMessage(String.format("Jalapeno Zombie exploded on row " + row + "!"));

        for (int col = 0; col < gamePlay[row].length; col++) {
            Tile tile = gamePlay[row][col];
            if (tile != null) {
                List<Plant> plants = new ArrayList<>(tile.getPlants());
                for (Plant plant : plants) {
                    plant.decreaseHP(2000);
                }
            }
        }

        zombie.takeDamageDirectly(9999);
    }
}