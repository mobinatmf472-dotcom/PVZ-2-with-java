package factories;

import ObjectDTO.PlantDTO;
import models.gameModels.entities.plants.Plant;

import java.util.ArrayList;
import java.util.List;

/**
 * تبدیل PlantDTOهای خوانده‌شده از JSON به Plant واقعی بازی.
 * مسیر درست Load:
 * PlantDTO -> PlantFactory.createNewPlant(type) -> Plant.restoreFromDTO(dto) -> CurrentGameData.spawnPlant(plant)
 */
public class PlantSaveLoader {

    private final PlantFactory plantFactory;

    public PlantSaveLoader(PlantFactory plantFactory) {
        this.plantFactory = plantFactory;
    }

    public List<Plant> createRestoredPlants(List<PlantDTO> savedDtos) {
        List<Plant> restoredPlants = new ArrayList<>();
        if (savedDtos == null || savedDtos.isEmpty()) return restoredPlants;

        for (PlantDTO dto : savedDtos) {
            if (dto == null || dto.plantType == null) continue;

            Plant rawPlant = plantFactory.createNewPlant(dto.plantType);
            rawPlant.restoreFromDTO(dto);
            restoredPlants.add(rawPlant);
        }

        return restoredPlants;
    }
}
