package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;


public class PlantDTO {

    public PlantType plantType;
    public int row;
    public int col;

    public int hp;
    public int level;
    public PlantState state;
    public int sunCost;

    public float ageSeconds;
    public float lifespanSeconds;
    public double rechargeModifier;
    public int plantFoodChanceBonus;
    public int armorPoints;
}
