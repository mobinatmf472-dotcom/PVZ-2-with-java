

package factories;


import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantType;

public class PlantFactory {


    public Plant createImitaterPlant(PlantType copiedType) {
        Plant plant = new Plant(copiedType.getFirstHp(), copiedType.createAction(), PlantType.IMITATER,
                copiedType.getTags());
        plant.setSunCost(copiedType.getSunCost());
        models.Player player = models.GeneralApp.getCurrentPlayer();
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
        models.Player player = models.GeneralApp.getCurrentPlayer();
        if (player != null) {
            int typeLevel = player.getPlantLevel(plantType);
            if (typeLevel > 1) {
                plant.setLevel(typeLevel);
            }
        }
        return plant;
    }
}
