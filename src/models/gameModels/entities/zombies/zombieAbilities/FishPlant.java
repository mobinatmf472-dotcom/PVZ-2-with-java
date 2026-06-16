package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.GeneralApp;
import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class FishPlant implements ZombieAbility{
    private int coolDown;//final
    private Zombie self;//final
    private Plant target;

    private void fishPlant(){

    }
    private Plant chooseTarget(){
        float x = self.getPosition().x;
        float y = self.getPosition().y;
        Tile[][] gameplay = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getGameplay();

        if (gameplay[(int)x][(int)y].getPlant() != null) {
            target =  gameplay[(int)x][(int)y].getPlant();
        }

        else if( gameplay[(int)x][y+1].getPlant() != null){
            target = gameplay[(int)x][(int)y+1].getPlant();
        }

        else {
            ArrayList<Plant> plants = new ArrayList<>();
            for(int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++){
                if (GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i) instanceof Plant)
                    plants.add(GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i));
            }

            int index = rand(time) % plants.size();
        }
    }

    @Override
    public void update() {

    }
}
