package ObjectDTO;

import models.gameModels.enums.SunType;

/**
 * Data Transfer Object (DTO) برای ذخیره وضعیت خورشیدهای موجود در میدان بازی.
 */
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
