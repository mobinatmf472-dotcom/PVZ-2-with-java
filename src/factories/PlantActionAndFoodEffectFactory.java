//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package factories;

import java.util.HashMap;
import java.util.Map;
import models.enums.PlantType;
import models.gameModels.entities.plants.actions.ExploreAction;
import models.gameModels.entities.plants.actions.HomingAction;
import models.gameModels.entities.plants.actions.LobberAction;
import models.gameModels.entities.plants.actions.MeleeAction;
import models.gameModels.entities.plants.actions.ModifierAction;
import models.gameModels.entities.plants.actions.PlantAction;
import models.gameModels.entities.plants.actions.ProduceSunAction;
import models.gameModels.entities.plants.actions.ShootingAction;
import models.gameModels.entities.plants.actions.StrikeThroughAction;
import models.gameModels.entities.plants.actions.WallNutAction;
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

    private Map<PlantType, PlantAction> plantActions = new HashMap();
    private Map<PlantType, PlantFoodEffect> plantFoodEffect = new HashMap();

    public PlantActionAndFoodEffectFactory() {
        this.plantActions.put(PlantType.EXPLOSIVE, new ExploreAction());
        this.plantActions.put(PlantType.HOMING, new HomingAction());
        this.plantActions.put(PlantType.MELEE, new MeleeAction());
        this.plantActions.put(PlantType.LOBBER, new LobberAction());
        this.plantActions.put(PlantType.SHOOTER, new ShootingAction());
        this.plantActions.put(PlantType.SUN_PRODUCER, new ProduceSunAction());
        this.plantActions.put(PlantType.MODIFIER, new ModifierAction());
        this.plantActions.put(PlantType.WALL_NUT, new WallNutAction());
        this.plantActions.put(PlantType.STRIKE_THROUGH, new StrikeThroughAction());
        this.plantFoodEffect.put(PlantType.EXPLOSIVE, new ExplorePlantFoodEffect());
        this.plantFoodEffect.put(PlantType.HOMING, new HomingPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.MELEE, new MeleePlantFoodEffect());
        this.plantFoodEffect.put(PlantType.LOBBER, new LobberPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.SHOOTER, new ShooterPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.SUN_PRODUCER, new SunProducerPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.MODIFIER, new ModifierPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.WALL_NUT, new WallNutPlantFoodEffect());
        this.plantFoodEffect.put(PlantType.STRIKE_THROUGH, new StrikeThroughPlantFoodEffect());
    }

    public Map<PlantType, PlantAction> getPlantActions() {
        return this.plantActions;
    }

    public Map<PlantType, PlantFoodEffect> getPlantFoodEffect() {
        return this.plantFoodEffect;
    }
}
