package ObjectDTO;

/**
 * Data Transfer Object (DTO) برای ذخیره وضعیت ماشین‌های چمن‌زنی هر لاین.
 */
public class LawnMoverDTO {
    public int line;
    public double speed;
    public boolean isActive;
    public boolean isDestroyed;

    // موقعیت دقیق پیکسلی (بسیار مهم برای ماشین‌هایی که فعال شده و وسط زمین هستند)
    public float x;
    public float y;
}
