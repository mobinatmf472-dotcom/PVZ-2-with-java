//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package models.gameModels.entities.plants;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import models.gameModels.entities.plants.actions.ActionInfoSpec;
import models.gameModels.entities.plants.foodEffects.FoodEffectInfoSpec;
import models.gameModels.enums.PlantTag;

public class Spect {
    private int id;
    private String name;
    private String category;
    private List<PlantTag> tags;//از مپ بگیریم بعد پر کنیم این تو
    private int cost;
    @SerializedName("base_hp")
    private int maxHp;
    @SerializedName("damage")
    private int baseDamage;
    @SerializedName("action_interval")
    private double interVal;
    private double recharge;
    @SerializedName("base_ability")
    private ActionInfoSpec baseAbilityInfo;
    @SerializedName("plant_food_effect")
    private FoodEffectInfoSpec plantFoodEffectInfo;
    @SerializedName("upgrades")
    private List<UpgradeSpec> upgrades;

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getCategory() {
        return this.category;
    }

    public List<String> getTags() {
        return this.tags;
    }

    public int getCost() {
        return this.cost;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public int getBaseDamage() {
        return this.baseDamage;
    }

    public double getInterVal() {
        return this.interVal;
    }

    public double getRecharge() {
        return this.recharge;
    }

    public ActionInfoSpec getBaseAbilityInfo() {
        return this.baseAbilityInfo;
    }

    public FoodEffectInfoSpec getPlantFoodEffectInfo() {
        return this.plantFoodEffectInfo;
    }

    public List<UpgradeSpec> getUpgrades() {
        return this.upgrades;
    }

    public UpgradeSpec getUpgradeForLevel(int targetLevel) {
        if (this.upgrades == null) {
            return null;
        } else {
            for(UpgradeSpec u : this.upgrades) {
                if (u.level == targetLevel) {
                    return u;
                }
            }

            return null;
        }
    }
}
