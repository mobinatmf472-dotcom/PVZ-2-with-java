

package factories;


import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantType;

public class PlantFactory {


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
