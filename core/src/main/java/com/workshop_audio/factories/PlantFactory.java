

package com.workshop.factories;


import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantType;

public class PlantFactory {


    public Plant createImitaterPlant(PlantType copiedType) {
        Plant plant = new Plant(copiedType.getFirstHp(), copiedType.createAction(), PlantType.IMITATER,
                copiedType.getTags());
        plant.setSunCost(copiedType.getSunCost());
        com.workshop.models.Player player = com.workshop.models.GeneralApp.getCurrentPlayer();
        if (player != null) {
            int typeLevel = player.getPlantLevel(copiedType);
            if (typeLevel > 1) {
                plant.setLevel(typeLevel);
            }
        }
        return plant;
    }

    public Plant createNewPlant( PlantType plantType){
        Plant plant = new Plant(plantType.getFirstHp(),plantType.createAction(), plantType, plantType.getTags());
        // لول ویژگی «نوع گیاه» است (منوی کلکسیون)؛ گیاه جدید با لول فعلی نوعش کاشته می‌شود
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
