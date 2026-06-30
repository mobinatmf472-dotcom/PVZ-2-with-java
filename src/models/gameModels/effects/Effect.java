package models.gameModels.effects;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;

public interface Effect {
    void update(CombatLivings effected);
}
