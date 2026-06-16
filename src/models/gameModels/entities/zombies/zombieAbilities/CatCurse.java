package models.gameModels.entities.zombies.zombieAbilities;

<<<<<<< HEAD
import models.gameModels.entities.plants.Plant;

public class CatCurse implements ZombieAbility{
    private int coolDown;//final
=======
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class CatCurse implements ZombieAbility{
    private int coolDown;//final
    private int lastTickOfDoingIt;

    private void catCurse (Plant target, Zombie self) {
        if (CurrentGameData.getElapsedTime() - lastTickOfDoingIt >= coolDown) {
            //effect of catcurse applied and so its not eatable
            //bool to tell that stunned
        }

        if (GameServices.isColiding(self, target)) {
            //effect of catcurse applied and so its not eatable
            //bool to tell that stunned
        }
    }

    private void chooseTarget(){

    }

    @Override
    public void update() {

    }
}
