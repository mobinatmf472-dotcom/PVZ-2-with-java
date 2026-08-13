package com.workshop.models.gameModels.entities.plants;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;
import com.workshop.models.gameModels.entities.plants.actions.ActionInfoSpec;
import com.workshop.models.gameModels.enums.PlantTag;

public class Spect {
    private int id;
    private String name;
    private String category;

   @SerializedName("tags")
    private List<String> rawTags;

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

    @SerializedName("upgrades")
    private List<UpgradeSpec> upgrades;

    public int getId() { return this.id; }
    public String getName() { return this.name; }
    public String getCategory() { return this.category; }
    public int getCost() { return this.cost; }
    public int getMaxHp() { return this.maxHp; }
    public int getBaseDamage() { return this.baseDamage; }
    public double getInterVal() { return this.interVal; }
    public double getRecharge() { return this.recharge; }
    public ActionInfoSpec getBaseAbilityInfo() { return this.baseAbilityInfo; }
    public List<UpgradeSpec> getUpgrades() { return this.upgrades; }

    public List<PlantTag> getTags() {
        List<PlantTag> plantTags = new ArrayList<>();
        if (rawTags == null) return plantTags;

        for (String tagStr : rawTags) {
            try {
                String upperTag = tagStr.trim().toUpperCase().replace("-", "_");
                plantTags.add(PlantTag.valueOf(upperTag));
            } catch (IllegalArgumentException exception) {
                System.err.println("Warning: Unknown plant tag from json: " + tagStr);
            }
        }
        return plantTags;
    }

    public UpgradeSpec getUpgradeForLevel(int targetLevel) {
        if (this.upgrades == null) {
            return null;
        }
        for (UpgradeSpec upgradeSpec : this.upgrades) {
            if (upgradeSpec != null && upgradeSpec.level == targetLevel) {
                return upgradeSpec;
            }
        }
        return null;
    }
}
