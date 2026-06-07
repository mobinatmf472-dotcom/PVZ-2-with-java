package models.gameModels.entities.plants;

import models.gameModels.entities.GridObject;
import models.gameModels.entities.Living;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantTags;

public class Plant extends Living implements GridObject {
    private Tile tile;

    @Override
    public Tile getTile() {
        return null;
    }


    private  final List<PlantTags>tags;

    private final List<PlantAction> actions;

    private final PlantFoodEffect plantFoodEffect;

    private  List<Effect> effect;

    private State state;

    private final Spect spect; //maxHp/ baseDamage/ interVal/



    private int hp;

    public void applyFoodEffect(){

        plantFoodEffect.applyFoodEffect()
    }

    public void executeAction(){
        for(PlantAction a : actions){
            a.executeAction(this);
        }
    }

    public void updateProfile(UpdatePlantLevelInfo infoََ){



    }



}
