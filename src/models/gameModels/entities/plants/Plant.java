package models.gameModels.entities.plants;

import models.gameModels.effects.Effect;
import models.gameModels.entities.GridObject;
import models.gameModels.entities.Living;
import models.gameModels.entities.plants.actions.PlantAction;
import models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.PlantTags;

import java.util.List;

public class Plant extends Living implements GridObject {
    private Tile tile;

    @Override
    public Tile getTile() {
        return null;
    }


    private List<PlantTags> tags;//final

    private  List<PlantAction> actions;//final

    private PlantFoodEffect plantFoodEffect;//final

    private  List<Effect> effect;

    private PlantState state;

    private int sunCost;

    private Spect spect;//final //maxHp/ baseDamage/ interVal/



    private int hp;

    private int timesShotByHunter = 0;


    public void applyFoodEffect(){

        plantFoodEffect.applyFoodEffect(this);
    }

    public void executeAction(){
        for(PlantAction a : actions){
            a.executeAction(this);
        }
    }

    public void updateProfile(UpdatePlantLevelInfo infoََ){



    }



}
