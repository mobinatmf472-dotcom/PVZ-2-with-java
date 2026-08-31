package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * ‫گردوی بولینگ (معمولی).
 *
 * منطق حرکت - دقیقاً همان چیزی که در توضیحات معرفی گیاهان آمده است:
 *  ۱) بعد از کاشته‌شدن، در یک خط مستقیم به سمت زامبی‌ها می‌غلتد (velocityY = 0).
 *  ۲) اولین برخورد با زامبی: مسیرش ۴۵ درجه می‌شکند (مؤلفه‌ی عمودی هم‌اندازه‌ی مؤلفه‌ی افقی).
 *  ۳) برخوردهای بعدی: هر بار ۹۰ درجه می‌چرخد (علامت مؤلفه‌ی عمودی برمی‌گردد؛ چون حرکت
 *     روی قطر است، برگشتِ علامتِ Y یعنی چرخشِ ۹۰ درجه).
 *  ۴) رسیدن به بالا یا پایین صفحه: مثل توپ بیلیارد بازمی‌گردد (کلمپ + برگشت علامت).‬
 */
public class BowlingWallNut extends Entity {

    /** ‫مرکز ردیف ۰ و ردیف ۴ در واحد مدل؛ مرزِ بالا و پایینِ زمین برای برگشت گردو.‬ */
    public static final float MIN_Y = 50f;
    public static final float MAX_Y = 450f;

    /** ‫فاصله‌ی زمانی لازم تا یک گردو بتواند دوباره به همان زامبی ضربه بزند.‬ */
    protected static final float SAME_ZOMBIE_HIT_COOLDOWN = 0.45f;

    protected double velocityX = 10.0;
    protected double velocityY = 0.0;
    protected int damage = 200;
    protected boolean hasBouncedOnce = false;
    protected int hitCount = 0;
    protected boolean removed = false;
    protected Tile currentTile;

    /** ‫زامبی‌هایی که همین لحظه ضربه خورده‌اند تا هر فریم دوباره ضربه/چرخش تکرار نشود.‬ */
    private final Map<Zombie, Float> recentlyHit = new HashMap<>();

    @Override
    // هر فریم حرکت و برخورد گردوی بولینگ را بر اساس delta به‌روز می‌کند
    public void update(float delta) {
        if (removed || this.getPosition() == null) return;

        tickHitCooldowns(delta);

        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;
        this.getPosition().x += velocityX * ticksElapsed;
        this.getPosition().y += velocityY * ticksElapsed;

        // ‫برگشت از سقف/کفِ زمین: قبلاً فقط علامت برمی‌گشت و اگر گردو در یک فریم از مرز رد
        //  می‌شد، فریم بعد دوباره برمی‌گشت و بین دو حالت گیر می‌کرد. حالا اول موقعیت داخل
        //  زمین کلمپ می‌شود و بعد فقط اگر همچنان رو به بیرون بود، جهتش برمی‌گردد.‬
        clampInsideBoard();

        updateTileLocation();

        if (this.getColumn() > 10) {
            kill();
            return;
        }

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        ArrayList<Zombie> zombies = new ArrayList<>(gameData.getZombies());
        for (Zombie zombie : zombies) {
            if (zombie == null || zombie.getHp() <= 0) continue;
            if (recentlyHit.containsKey(zombie)) continue;
            if (!isColliding(zombie)) continue;

            recentlyHit.put(zombie, SAME_ZOMBIE_HIT_COOLDOWN);
            onHitZombie(zombie);

            // ‫گردوی بزرگ بعد از له‌کردنِ زامبی به راهش ادامه می‌دهد؛ بقیه‌ی گردوها در همان
            //  فریم فقط یک برخورد را پردازش می‌کنند تا چرخشِ مسیر واضح و قابل‌دنبال‌کردن بماند.‬
            if (removed || !continuesAfterHit()) return;
        }
    }

    private void tickHitCooldowns(float delta) {
        if (recentlyHit.isEmpty()) return;
        Iterator<Map.Entry<Zombie, Float>> iterator = recentlyHit.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Zombie, Float> entry = iterator.next();
            float remaining = entry.getValue() - delta;
            if (remaining <= 0f || entry.getKey() == null || entry.getKey().getHp() <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    private void clampInsideBoard() {
        if (this.getPosition().y < MIN_Y) {
            this.getPosition().y = MIN_Y;
            if (velocityY < 0) velocityY = -velocityY;
        } else if (this.getPosition().y > MAX_Y) {
            this.getPosition().y = MAX_Y;
            if (velocityY > 0) velocityY = -velocityY;
        }
    }

    public int getColumn() {
        return (int) (this.getPosition().x / 100);
    }

    public int getRow() {
        return (int) (this.getPosition().y / 100);
    }

    public void setCurrentTile(Tile currentTile) {
        this.currentTile = currentTile;
    }

    /** ‫سرعت افقی/عمودی برای رسمِ راهنمای مسیر در GameView.‬ */
    public float getVelocityX() {
        return (float) velocityX;
    }

    public float getVelocityY() {
        return (float) velocityY;
    }

    /** ‫چند بار به زامبی خورده است (۰ = هنوز مستقیم می‌رود).‬ */
    public int getHitCount() {
        return hitCount;
    }

    public boolean isRemoved() {
        return removed;
    }

    private void updateTileLocation() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        Tile newTile = gameData.findTile(getRow(), getColumn());

        if (currentTile != newTile) {
            removeFromCurrentTile();
            if (newTile != null) {
                currentTile = newTile;
                if (currentTile.getBowlingWallNuts() != null) {
                    currentTile.getBowlingWallNuts().add(this);
                }
            }
        }
    }

    protected void removeFromCurrentTile() {
        if (currentTile != null) {
            if (currentTile.getBowlingWallNuts() != null) {
                currentTile.getBowlingWallNuts().remove(this);
            }
            currentTile = null;
        }
    }

    /**
     * ‫حذفِ کاملِ گردو: هم از تایل (وگرنه تصویرش برای همیشه روی آن خانه باقی می‌ماند) و هم از
     *  لیستِ موجودیت‌های زنده‌ی بازی.‬
     */
    protected void kill() {
        if (removed) return;
        removed = true;
        removeFromCurrentTile();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) gameData.unregisterEntity(this);
    }

    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(zombie.getHp() - damage);
        deflectAfterHit();
        return "";
    }

    /** ‫برخورد اول: ۴۵ درجه. برخوردهای بعدی: چرخش ۹۰ درجه.‬ */
    protected void deflectAfterHit() {
        hitCount++;
        double speed = Math.abs(velocityX) > 0.001 ? Math.abs(velocityX) : 10.0;

        if (!hasBouncedOnce) {
            hasBouncedOnce = true;
            velocityY = (Math.random() > 0.5) ? speed : -speed;
        } else if (Math.abs(velocityY) < 0.001) {
            velocityY = speed;
        } else {
            velocityY = -velocityY;
        }
    }

    /** ‫آیا بعد از برخورد به حرکت ادامه می‌دهد و می‌تواند در همان فریم زامبی بعدی را هم بزند.‬ */
    protected boolean continuesAfterHit() {
        return false;
    }

    protected boolean isColliding(Entity other) {
        if (other == null || other.getPosition() == null || this.getPosition() == null) return false;
        return Math.abs(this.getPosition().x - other.getPosition().x) < 50 &&
                Math.abs(this.getPosition().y - other.getPosition().y) < 50;
    }
}
