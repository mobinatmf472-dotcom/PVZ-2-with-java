package models.gameModels.entities.zombies.zombieAbilities;
import controllers.CollisionService;
import models.gameModels.Vec2;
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
    // to dooooooooooooooooooooooooooooooooo
    private final Zombie self;
    private boolean isComing = false;
    private ArrayList<Projectile> comingProjectiles;

    public DefenceSpin(Zombie self) {
        this.self = self;
    }

    private void isComing(){
        for(Entity entity: GeneralApp.getCurrentGameData().getCurrentLivingThings()){

            if (entity instanceof PlantProjectile){
                if(entity.getPosition().x- self.getPosition().x < 4){
                    isComing = true;
                    comingProjectiles.add((Projectile) entity);
                }
            }
        }
    }

    private void spin(){
        isComing();
        if (!isComing) return;

        self.setSpeed(new Vec2(self.getSpeed().x * 2,self.getSpeed().x * 2));

        for(int i = 0; i < comingProjectiles.size(); i++){
            if (CollisionService.checkZombieWithProjectile(comingProjectiles.get(i),self)){
                self.setSpeed(new Vec2(self.getSpeed().x * -1,self.getSpeed().y));
            }
        }
    }//استفاده اش؟


    @Override
    public void update() {

    }
}
