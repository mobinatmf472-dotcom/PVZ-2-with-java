package models.gameModels.entities.bowlingWallNut;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class BowlingWallNut extends Entity {
    protected double velocityX = 10.0; // سرعت حرکت به جلو
    protected double velocityY = 0.0;  // سرعت حرکت در محور عرضی (برای کمانه کردن)
    protected int damage = 200; // آسیب معادل یک زامبی عادی
    protected boolean hasBouncedOnce = false;
    protected Tile currentTile; // تایل فعلی که گردو در آن قرار دارد

    @Override
    public String update() {
        // ۱. حرکت دادن گردو
        this.getPosition().x += velocityX;
        this.getPosition().y += velocityY;

        // ۲. آپدیت کردن تایل (مشابه زامبی)
        updateTileLocation();

        // ۳. بررسی خروج از زمین اصلی
        if (this.getColumn() > 10) {
            removeFromCurrentTile();
            CurrentGameData.getCurrentGameData().unregisterEntity(this);
            return "it is got out of the field.";
        }

        // ۴. بررسی برخورد با بالا و پایین صفحه (کمانه کردن ۹۰ درجه‌ای)
        // فرض می‌کنیم محور Y از 0 (بالا) تا 500 (پایین) است
        if (this.getPosition().y <= 50 || this.getPosition().y >= 450) {
            velocityY = -velocityY; // برعکس شدن جهت حرکت عمودی (برخورد به سقف یا کف)
        }

        // ۵. بررسی برخورد با زامبی‌ها
        ArrayList<Zombie> zombies = CurrentGameData.getCurrentGameData().getZombies();
        for (Zombie zombie : zombies) {
            if (isColliding(zombie)) {
                return onHitZombie(zombie);
            }
        }
        return "";
    }

    /**
     * پیدا کردن ستون و ردیف بر اساس موقعیت پیکسلی (مشابه Zombie)
     */
    public int getColumn() {
        return (int) (this.getPosition().x / 100);
    }

    public int getRow() {
        return (int) (this.getPosition().y / 100);
    }

    public Tile getCurrentTile() {
        return currentTile;
    }

    // 🌟 این متد جدید را برای ست کردن تایل اولیه اضافه کنید
    public void setCurrentTile(Tile currentTile) {
        this.currentTile = currentTile;
    }

    /**
     * بررسی تغییر تایل و بروزرسانی آن در صورت نیاز
     */
    private void updateTileLocation() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        // 🌟 دقت کنید: کنترلر شما findTile(col, row) می‌گیرد، پس اینجا هم باید اول getColumn داده شود
        Tile newTile = gameData.findTile(getColumn(), getRow());

        // اگر تایل عوض شده است
        if (currentTile != newTile) {
            removeFromCurrentTile();
            // افزودن به تایل جدید
            if (newTile != null) {
                currentTile = newTile;
                // 🌟 کد اضافه کردن گردو به لیست تایل جدید
                if (currentTile.getBowlingWallNuts() != null) {
                    currentTile.getBowlingWallNuts().add(this);
                }
            }
        }
    }

    /**
     * حذف کردن گردو از تایل فعلی
     */
    private void removeFromCurrentTile() {
        if (currentTile != null) {
            // 🌟 کد حذف کردن گردو از لیست تایل قبلی (تا در مپ قبلی نشان داده نشود)
            if (currentTile.getBowlingWallNuts() != null) {
                currentTile.getBowlingWallNuts().remove(this);
            }
            currentTile = null;
        }
    }

    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(zombie.getHp() - damage);

        // منطق کمانه کردن (Bounce)
        if (!hasBouncedOnce) {
            // برخورد اول: حرکت با زاویه ۴۵ درجه (سرعت Y با سرعت X برابر می‌شود)
            velocityY = (Math.random() > 0.5) ? velocityX : -velocityX;
            hasBouncedOnce = true;
        } else {
            // برخوردهای بعدی: چرخش ۹۰ درجه (جهت Y معکوس می‌شود)
            velocityY = -velocityY;
        }

        return "Bowling WallNut hit a zombie and bounced!";
    }

    // متد کمکی برای تشخیص برخورد (می‌توانید بر اساس سایز Entity های خود تنظیم کنید)
    protected boolean isColliding(Entity other) {
        return Math.abs(this.getPosition().x - other.getPosition().x) < 50 &&
                Math.abs(this.getPosition().y - other.getPosition().y) < 50;
    }
}