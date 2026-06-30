//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package factories;

import java.util.HashMap;
import java.util.Map;
import models.gameModels.enums.PlantCategory;
import models.gameModels.entities.plants.actions.*;
import models.gameModels.entities.plants.actions.ExploreAction;
import models.gameModels.entities.plants.actions.HomingAction;
import models.gameModels.entities.plants.actions.LobberAction;
import models.gameModels.entities.plants.actions.ModifierAction;
import models.gameModels.entities.plants.actions.ShootingAction;
import models.gameModels.entities.plants.actions.StrikeThroughAction;
import models.gameModels.entities.plants.foodEffects.ExplorePlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.HomingPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.LobberPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.MeleePlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.ModifierPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.ShooterPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.StrikeThroughPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.SunProducerPlantFoodEffect;
import models.gameModels.entities.plants.foodEffects.WallNutPlantFoodEffect;

public class PlantActionAndFoodEffectFactory {

    private Map<PlantCategory, PlantAction> plantActions = new HashMap();
    private Map<PlantCategory, PlantFoodEffect> plantFoodEffect = new HashMap();

    public PlantActionAndFoodEffectFactory() {
        this.plantActions.put(PlantCategory.EXPLOSIVE, new ExploreAction());
        this.plantActions.put(PlantCategory.HOMING, new HomingAction());
        this.plantActions.put(PlantCategory.MELEE, new MeleeAction());
        this.plantActions.put(PlantCategory.LOBBER, new LobberAction());
        this.plantActions.put(PlantCategory.SHOOTER, new ShootAction());
        this.plantActions.put(PlantCategory.SUN_PRODUCER, new ProduceSunAction());
        //this.plantActions.put(PlantType.MODIFIER, new ModifierAction());
        this.plantActions.put(PlantCategory.WALL_NUT, new WallNutAction());
     //   this.plantActions.put(PlantType.STRIKE_THROUGH, new StrikeThroughAction());
        this.plantFoodEffect.put(PlantCategory.EXPLOSIVE, new ExplorePlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.HOMING, new HomingPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.MELEE, new MeleePlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.LOBBER, new LobberPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.SHOOTER, new ShooterPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.SUN_PRODUCER, new SunProducerPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.MODIFIER, new ModifierPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.WALL_NUT, new WallNutPlantFoodEffect());
        this.plantFoodEffect.put(PlantCategory.STRIKE_THROUGH, new StrikeThroughPlantFoodEffect());
    }

    public Map<PlantCategory, PlantAction> getPlantActions() {
        return this.plantActions;
    }

    public Map<PlantCategory, PlantFoodEffect> getPlantFoodEffect() {
        return this.plantFoodEffect;
    }
}
