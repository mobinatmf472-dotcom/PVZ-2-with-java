package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.SunType;


public class SunDTO {
    // موقعیت تایل زیرین خورشید
    public int row;
    public int col;

    // وضعیت فیزیکی و پیکسلی
    public float x;
    public float y;
    public float speed;
    public boolean isOnGround;

    // اطلاعات بیزینس و نوع خورشید
    public SunType sunType;
    public int value;
    public float remainingLifeTime;
}
