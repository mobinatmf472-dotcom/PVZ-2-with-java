package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.TileType;


public class TileDTO {

    public int row;
    public int col;


    public TileType type;
    public Direction slipDirection;
    public boolean leafy;


    public boolean hasGrave;
    public int graveHp;


    public boolean hasBarrel;
    public int barrelHp;

}
