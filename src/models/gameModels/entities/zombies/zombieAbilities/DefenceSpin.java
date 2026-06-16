package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.zombies.Zombie;
import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class DefenceSpin implements ZombieAbility{
    private Zombie self;//final
    private boolean isComing = false;
    private ArrayList<Projectile> comingProjectiles;

    private void isComing(){
        for(int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++){
            Entity x = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i);
            if (x instanceof PlantProjectile){
                if(x.getPosition().x - self.getPosition().x < 4){
                    isComing = true;
                    comingProjectiles.add((Projectile) x);
                }
            }
        }
    }

    private void spin(){
        isComing();
        if (!isComing) return;

        self.getSpeed().x *= 2;
        for(int i = 0; i < comingProjectiles.size(); i++){
            if (GameServices.isCollinding(comingProjectiles.get(i), self)){
                comingProjectiles.get(i).getSpeed().x *= -1;
            }
        }
    }//استفاده اش؟

    private void reflect(Plant attacker){

    }

    @Override
    public void update() {

    }
}
