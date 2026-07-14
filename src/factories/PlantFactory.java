package factories;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.plants.Spect;
import models.gameModels.enums.PlantType;

public class PlantFactory {
    private static final Map<String, Spect> plantRegistry = new HashMap<>();
    private static final Gson gson = new Gson();
    private static boolean plantsLoaded = false;

    private static class PlantJsonRoot {
        @SerializedName("plants")
        List<Spect> plants;
    }

    public static void loadPlantsFromJson(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            PlantJsonRoot root = gson.fromJson(reader, PlantJsonRoot.class);
            plantRegistry.clear();
            if (root != null && root.plants != null) {
                for (Spect spect : root.plants) {
                    if (spect != null && spect.getName() != null) {
                        plantRegistry.put(normalizeName(spect.getName()), spect);
                    }
                }
            }
            plantsLoaded = true;
        } catch (IOException e) {
            System.err.println("[Error] Failed to load plants JSON file: " + e.getMessage());
        }
    }

    private static void ensurePlantsLoaded() {
        if (plantsLoaded) return;
        String[] possiblePaths = {
                "src/dataBase/Plant.Json",
                "dataBase/Plant.Json",
                "Plant.Json"
        };
        for (String path : possiblePaths) {
            if (new File(path).exists()) {
                loadPlantsFromJson(path);
                return;
            }
        }
        plantsLoaded = true;
    }

    private static String normalizeName(String name) {
        return name == null ? "" : name.trim().toLowerCase().replace("-", " ").replace("_", " ");
    }

    public static Map<String, Spect> getPlantRegistry() {
        ensurePlantsLoaded();
        return plantRegistry;
    }

    public static Spect getSpectForPlant(PlantType plantType) {
        ensurePlantsLoaded();
        if (plantType == null) return null;
        Spect spect = plantRegistry.get(normalizeName(plantType.getPlantName()));
        if (spect != null) return spect;
        return plantRegistry.get(normalizeName(plantType.name()));
    }

    public Plant createNewPlant(PlantType plantType) {
        Plant plant = new Plant(plantType.getFirstHp(), plantType.createAction(), plantType, plantType.getTags());
        plant.setSpect(getSpectForPlant(plantType));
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
