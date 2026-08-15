package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.TileType;


public class TileDTO {
    // مختصات تایل در ماتریکس بازی
    public int row;
    public int col;

    // نوع زمین و جهت‌ها
    public TileType type;
    public Direction slipDirection;
    public boolean leafy;

    // وضعیت قبر روی این تایل
    public boolean hasGrave;
    public int graveHp;

    // Barrel Roller barrel on this tile (tile feature like grave)
    public boolean hasBarrel;
    public int barrelHp;

}
