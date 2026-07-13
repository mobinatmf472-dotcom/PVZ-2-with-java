package models.gameModels.entities;

import models.gameModels.Vec2;

/**
 * 🌟 ماشین چمن‌زنی — طبق داک:
 * در انتهای هر ردیف یکی هست؛ بار اولی که زامبی به آن برسد فعال می‌شود و همه
 * زامبی‌های آن ردیف را می‌کشد (به جز زامبی رئیس). یکبار مصرف است؛
 * دفعه دوم که زامبی به آن نقطه برسد بازیکن می‌بازد.
 *
 * مبدا مختصات بالا-چپ است و زامبی‌ها به سمت x کمتر حرکت می‌کنند؛
 * پس انتهای مسیر، بعد از آخرین tile ردیف است و ماشین در x = -100 منتظر
 * می‌ماند و بعد از فعال شدن، کل ردیف را جارو می‌کند و از آن طرف زمین بیرون می‌رود.
 */
public class LawnMover extends Entity implements Moveable {

    private int line;
    private double speed;
    private boolean isActive = false;
    private boolean isDestroyed = false; // برای مشخص کردن خروج ماشین از صفحه بازی (= مصرف‌شده)

    public LawnMover(int line, double speed) {
        this.line = line;
        this.speed = speed;
        // 🌟 یک تایل بعد از ستون ۰ (بیرون زمین، سمت خانه بازیکن)
        this.position = new Vec2(-100f, line * 100f);
    }

    @Override
    public void changePosition(Vec2 distance) {
        if (this.position != null && distance != null) {
            this.position = new Vec2(
                this.position.x + distance.x,
                this.position.y + distance.y
            );
        }
    }

    /** 🌟 باگ قبلی: مقدار ورودی نادیده گرفته می‌شد و همیشه true می‌شد */
    public void setActive(boolean b) {
        this.isActive = b;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.isDestroyed = destroyed;
    }

    public int getLine() {
        return line;
    }

    @Override
    public String update() {
        // 🌟 خروجی متنی ندارد؛ وگرنه هر تیک در خروجی بازی لاگ اضافه چاپ می‌شد
        if (isDestroyed || !isActive || this.position == null) {
            return "";
        }

        // حرکت به سمت x زیاد (به سمت محل ورود زامبی‌ها) برای جارو کردن کل ردیف
        changePosition(new Vec2((float) speed, 0));

        // زمین ۱۰ ستون × ۱۰۰ پیکسل است؛ بعد از عبور از کل زمین، مصرف‌شده حساب می‌شود
        if (this.position.x > 1000) {
            isDestroyed = true;
            isActive = false;
        }

        return "";
    }

    public double getSpeed() {
        return speed;
    }
}
