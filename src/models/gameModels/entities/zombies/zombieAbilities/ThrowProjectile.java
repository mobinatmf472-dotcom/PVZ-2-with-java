package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.ZombieProjectile;
import models.gameModels.entities.plants.Plant;
import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;

public class ThrowProjectile implements ZombieAbility {
    private ZombieProjectile projectile;//final
    private ArrayList<Plant> target;//final
    private Zombie self;

    private void findTarget(String zombieType){
        switch (zombieType) {
            case "hunter" -> {
                int xVal = -1;
                for (int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++){
                    Entity x = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i);

                    if(x instanceof Plant && x.getPosition().y == self.getPosition().y && x.getPosition().x <= self.getPosition().x) {
                        if (x.getPosition().x > xVal) target.add((Plant) x);
                    }
                }
            }
            case "octopus" -> {
                for (int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++){
                    Entity x = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i);

                    if(x instanceof Plant && x.getPosition().y == self.getPosition().y && x.getPosition().x <= self.getPosition().x) {
                        target.add((Plant) x);
                    }
                }
            }
        }
    }

    private void throwProjectile(ArrayList<Plant> target, String zombieType){
        switch (zombieType) {
            case "hunter" -> {
                ZombieProjectile zombieProjectile = new ZombieProjectile();
                GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().add(zombieProjectile);
                zombieProjectile.getSpeed() = self.getPosition() - target.get(0).getPosition();
            }
            case "octopus" -> {
                for (int i = 0; i < target.size(); i++){
                    ZombieProjectile zombieProjectile = new ZombieProjectile();
                    GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().add(zombieProjectile);
                    zombieProjectile.getSpeed() = self.getPosition() - target.get(i).getPosition();
                }
            }
        }
    }

    @Override
    public void update() {

    }
}
