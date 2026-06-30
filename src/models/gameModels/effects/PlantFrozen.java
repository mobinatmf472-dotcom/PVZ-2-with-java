package models.gameModels.effects;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;

public class PlantFrozen implements Effect {
    int frequency;//1 2 3
    //


    public int getFrequency() {
        return frequency;
    }

    public void increaseFrequency(Plant effected){
        frequency++;
        if (frequency> 3)
            effected.die();
    }

    public void decreaseFrequency(Plant effected){
        frequency--;
        if(frequency <1)
            effected.getEffects().remove(this);
    }

    @Override
    public void update(CombatLivings effected) {

    }
}
