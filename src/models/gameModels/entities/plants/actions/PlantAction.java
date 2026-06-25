package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;

public interface PlantAction {

    void executeAction(Plant plant);
    //این میتونه بعدا ارگومان های متفاوت بده یا حتی ریتزن تایپ متفاوت داشته باشه
    void update(Plant plant);
}
