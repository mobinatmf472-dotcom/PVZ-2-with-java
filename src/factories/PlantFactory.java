//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package factories;

//import com.google.gson.Gson;
//import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.plants.Spect;
import models.gameModels.entities.plants.actions.PlantAction;
import models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantType;

public class PlantFactory {
   /* private PlantActionAndFoodEffectFactory plantActionAndFoodEffectFactory = new PlantActionAndFoodEffectFactory();
    private static final Map<String, Spect> plantRegistry = new HashMap();
    private static final Gson gson = new Gson();

    public static void loadPlantsFromJson(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            Type mapType = (new TypeToken<Map<String, Spect>>() {
            }).getType();
            Map<String, Spect> loadedPlants = (Map)gson.fromJson(reader, mapType);
            if (loadedPlants != null) {
                plantRegistry.clear();
                plantRegistry.putAll(loadedPlants);
                System.out.println("[Success] " + plantRegistry.size() + " plant specs loaded into RAM successfully!");
            }
        } catch (IOException e) {
            System.err.println("[Error] Failed to load plants JSON file: " + e.getMessage());
            e.printStackTrace();
        }

    }

    public static Map<String, Spect> getPlantRegistry() {
        return plantRegistry;
    }

    public Plant createPlant(String name) {
        Spect spect = (Spect)plantRegistry.get(name);
        ArrayList<PlantAction> actions = new ArrayList();
        PlantAction plantAction = (PlantAction)this.plantActionAndFoodEffectFactory.getPlantActions().get(spect.getCategory());
        actions.add(plantAction);
        PlantFoodEffect plantFoodEffect = (PlantFoodEffect)this.plantActionAndFoodEffectFactory.getPlantFoodEffect().get(spect.getCategory());
        Plant plant = new Plant(spect);
        plant.setPlantAction(actions);
        plant.setPlantFoodEffect(plantFoodEffect);
        return plant;
    }

    */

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
