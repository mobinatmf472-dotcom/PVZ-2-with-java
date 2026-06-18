package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.Vec2;
import models.gameModels.entities.ZombieProjectile;
import models.gameModels.entities.plants.Plant;
import models.GeneralApp;
import models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;

public class ThrowProjectile implements ZombieAbility {
    private ZombieProjectile projectile;//final
    private ArrayList<Plant> targets;//final
    private Zombie self;
    private String type = self.getType();

    public void addingTarget(){
    switch (type) {
        case "hunter" -> {
            int nearestX = -1;

            for (Plant plant : GeneralApp.getCurrentGameData().getPlants()) {
                if( plant.getRow() == self.getRow()
                        && plant.getPosition().getX() <= self.getPosition().getX()) {

                    if (plant.getPosition().getX() > nearestX) {
                        targets.add(plant);
                        nearestX = (int)plant.getPosition().getX();
                    }
                }
            }
        }

        case "octopus" -> {
            for (Plant plant : GeneralApp.getCurrentGameData().getPlants()) {
                if (plant.getRow()== self.getRow()
                        &&plant.getPosition().getX()<= self.getPosition().getX()) {

                    targets.add(plant);
                }
            }
        }
    }
    }

    private void throwProjectile(ArrayList<Plant> target, String zombieType){
        switch (zombieType) {
            case "hunter" -> {
                ZombieProjectile zombieProjectile = new ZombieProjectile();
                GeneralApp.getCurrentGameData().getCurrentLivingThings().add(zombieProjectile);
                zombieProjectile.setSpeed(new Vec2(self.getPosition().getX()- target.getFirst().getPosition().getX(),0));
            }
            case "octopus" -> {
                for (int i = 0; i < target.size(); i++){
                    ZombieProjectile zombieProjectile = new ZombieProjectile();
                    GeneralApp.getCurrentGameData().getCurrentLivingThings().add(zombieProjectile);
                    zombieProjectile.setSpeed(new Vec2(self.getPosition().getX()-target.get(i).getPosition().getX(),0));
                }
            }
        }
    }

    @Override
    public void update() {

    }
}
