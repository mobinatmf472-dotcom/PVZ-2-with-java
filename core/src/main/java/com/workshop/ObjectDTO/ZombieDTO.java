package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import java.util.ArrayList;

public class ZombieDTO {
    public ZombieType zombieType;
    public int hp;
    public ZombieState zombieState;
    public int row;

    public float x;
    public float y;

    public boolean isUnderWater;
    public boolean hasEatenPlant;
    public boolean isHypnotized;

    public ArrayList<ArmorType> armors;
    public ArrayList<Integer> armorsHp;
}
