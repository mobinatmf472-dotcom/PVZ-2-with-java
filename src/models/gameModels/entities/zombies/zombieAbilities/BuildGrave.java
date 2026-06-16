package models.gameModels.entities.zombies.zombieAbilities;
import models.GeneralApp;
import models.gameModels.entities.tiles.GraveTile;
import models.gameModels.entities.tiles.Tile;

public class BuildGrave implements ZombieAbility{
    private int coolDown;//final


    private void buildGrave(int x, int y){
        Tile[][] gameplay = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getGameplay();
        gameplay[x][y] = new GraveTile();

    }

    @Override
    public void update (float delta) {

    }
}
