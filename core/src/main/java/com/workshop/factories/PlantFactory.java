

package com.workshop.factories;


import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantType;

public class PlantFactory {


    public Plant createImitaterPlant(PlantType copiedType) {

        return createNewPlant(copiedType);
    }

    public Plant createNewPlant( PlantType plantType){
        Plant plant = new Plant(plantType.getFirstHp(),plantType.createAction(), plantType, plantType.getTags());

        com.workshop.models.Player player = com.workshop.models.GeneralApp.getCurrentPlayer();
        if (player != null) {
            int typeLevel = player.getPlantLevel(plantType);
            if (typeLevel > 1) {
                plant.setLevel(typeLevel);
            }
        }
        return plant;
    }
}
