package models.gameModels.entities.zombies.zombieAbilities;
import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.tiles.GraveTile;
import models.gameModels.entities.tiles.Tile;

import java.util.concurrent.ThreadLocalRandom;

public class BuildGrave implements ZombieAbility{
    private int lastTickOfDoingIt;
// گیاه داشت چی

    private void buildGrave(){
        for (int i=0; i <2;i++) {
            int x = ThreadLocalRandom.current().nextInt(1, 10);
            int y = ThreadLocalRandom.current().nextInt(1, 6);

            GeneralApp.getCurrentGameData().setTile(x,y, new GraveTile());
        }

    }

    @Override
    public void update () {
        if (CurrentGameData.getCurrentGameData().getElapsedTick() >= 50){
            buildGrave();

        }
    }
}
