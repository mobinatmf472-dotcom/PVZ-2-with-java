package models.gameModels.effects;

import models.gameModels.entities.plants.Plant;

public interface Effect {
    void update(Plant effected);
}
