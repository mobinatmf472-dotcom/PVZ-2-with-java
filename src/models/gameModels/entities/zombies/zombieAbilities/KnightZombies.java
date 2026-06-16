package models.gameModels.entities.zombies.zombieAbilities;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;

public class KnightZombies implements ZombieAbility{
    private int coolDown;
    private int lastTickOfDoingIt;//final

    private void knighting(int range, int selfX, int selfY){
        if(CurrentGameData.getElapsedTime() - lastTickOfDoingIt >= coolDown) {
            for(int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getLivingThings().size; i++) {
                if(CurrentGameData.getLivingThings().get(i) instanceof Zombie && Zombie.type.equals("simple")
                        (selfX - CurrentGameData.getLivingThings().get(i).position.x <= range && selfX - CurrentGameData.getLivingThings().get(i).position.x <= range)){
                    CurrentGameData.getLivingThings().get(i).armorType = ArmorType.BUCKET;
                }
            }
        }
    }

    @Override
    public void update() {

    }


}
