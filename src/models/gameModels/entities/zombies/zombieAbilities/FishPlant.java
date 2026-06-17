package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.GeneralApp;
import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class FishPlant implements ZombieAbility{
    private int coolDown;//final
    private Zombie self;//final
    private Plant target;
    //بیام

    private void fishPlant(){

    }
    private Plant chooseTarget(){
        int x = (int) self.getPosition().getX();
        int y = (int) self.getPosition().getY();

        Plant checking=GeneralApp.getCurrentGameData().findTile(x+1,y).getPlant();
        if (checking != null) {
            target =  checking;
        }

        else if( GeneralApp.getCurrentGameData().findTile(x,y+1).getPlant() != null){
            target = GeneralApp.getCurrentGameData().findTile(x,y+1).getPlant();
        }

        else {
            ArrayList<Plant> plants= GeneralApp.getCurrentGameData().getPlants();
            int index = ThreadLocalRandom.current().nextInt(1, plants.size());
            target= plants.get(index);
            }

        }
    @Override
    public void update() {

    }

}


