

package models.gameModels.entities.zombies.zombieAbilities;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.zombies.Zombie;
import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.projectile.Projectile;
import models.gameModels.entities.zombies.Zombie;
import services.CollisionService;

import java.util.ArrayList;

public class DefenceSpin implements ZombieAbility {

    private static final float DETECTION_RANGE = 400f; // فاصله تشخیص بر حسب پیکسل (چهار خانه)
    private static final int SPIN_DURATION_TICKS = 15;  // چرخش چند تیک طول می‌کشد
    private static final int COOLDOWN_TICKS = 0;         // زمان استراحت بین دو چرخش

    private final Zombie self;



    private boolean isSpinning = false;
    private int spinStartTick = -1;
    private int lastSpinTick = -9999;

    private Vec2 originalSpeed;
    private final ArrayList<Projectile> comingProjectiles;

    public DefenceSpin(Zombie self) {
        this.self = self;
        this.comingProjectiles = new ArrayList<>();
    }

    /**
     * شناسایی تمام تیرهایی که در مسیر (Lane) زامبی هستند و دارند به او نزدیک می‌شوند.
     */
    private void scanIncomingProjectiles() {
        comingProjectiles.clear();

        for (Entity entity : GeneralApp.getCurrentGameData().getCurrentLivingThings()) {
            if (!(entity instanceof PlantProjectile)) continue;

            Projectile projectile = (Projectile) entity;

            float dx = self.getPosition().x - projectile.getPosition().x;
            float dy = Math.abs(self.getPosition().y - projectile.getPosition().y);

            // ۱. تیر باید در همان ردیف (Lane) زامبی باشد
            // ۲. تیر باید سمت چپ زامبی باشد (چون از چپ به راست شلیک می‌شود)
            // ۳. فاصله تیر تا زامبی کمتر از محدوده تشخیص باشد
            // ۴. جهت حرکت تیر به سمت زامبی باشد (سرعتش مثبت باشد)
            // doc: only STRAIGHT shots are reflected (lobbed shots fly over); compare by row, not float y
            if (!projectile.isLobbed() && projectile.getRow() == self.getRow()
                    && dx >= 0 && dx <= DETECTION_RANGE && projectile.getSpeed().x > 0) {
                comingProjectiles.add(projectile);
            }
        }
    }

    /**
     * شروع چرخش دفاعی: سرعت افقی زامبی برای فرار یا هجوم سریع‌تر افزایش یافته
     * و حالت چرخش فعال می‌شود.
     */
    private void startSpin(int currentTick) {
        isSpinning = true;
        spinStartTick = currentTick;

        // ذخیره سرعت اولیه زامبی برای بازگرداندن آن پس از پایان چرخش
        originalSpeed = new Vec2(self.getSpeed().x, self.getSpeed().y);

        // افزایش سرعت افقی زامبی (فقط سرعت x دو برابر می‌شود و سرعت y تغییری نمی‌کند)
        self.setSpeed(new Vec2(self.getSpeed().x * 2, self.getSpeed().y));
    }

    /**
     * بررسی برخورد تیرها به زامبی در حال چرخش و منعکس کردن (قرینه کردن سرعت) آن‌ها.
     */
    private void deflectProjectiles() {
        for (Projectile projectile : comingProjectiles) {
            // اگر تیری که به سمت زامبی می‌آمد با بدنه زامبی برخورد فیزیکی داشت
            if (CollisionService.checkZombieCollisionWithProjectile(projectile, self)) {

                // قرینه کردن سرعت افقی تیر پرتاب شده برای بازگشت به سمت گیاهان
                if (projectile.getSpeed().x > 0) {
                    projectile.setSpeed(new Vec2(projectile.getSpeed().x * -1, projectile.getSpeed().y));
                }
            }
        }
    }

    /**
     * پایان وضعیت چرخش دفاعی و بازگرداندن وضعیت زامبی به حالت عادی.
     */
    private void stopSpin(int currentTick) {
        isSpinning = false;
        lastSpinTick = currentTick;

        // بازگرداندن سرعت به حالت اولیه قبل از شروع چرخش
        if (originalSpeed != null) {
            self.setSpeed(originalSpeed);
        }
    }

    @Override
    public void update() {
        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

        // اسکن مستمر محیط برای پیدا کردن تیرهای ورودی
        scanIncomingProjectiles();

        if (!isSpinning) {
            boolean cooldownFinished = currentTick - lastSpinTick >= COOLDOWN_TICKS;
            boolean hasThreat = !comingProjectiles.isEmpty();

            // اگر زامبی خنک شده و تیر نزدیکی در حال آمدن بود، شروع به چرخش کند
            if (cooldownFinished && hasThreat) {
                startSpin(currentTick);
            }
            return;
        }

        // در طول زمان چرخش فعال، تیرهای برخوردی را منعکس کن
        deflectProjectiles();

        // doc: the Juggler keeps spinning for as long as projectiles keep coming at it
        if (!comingProjectiles.isEmpty()) {
            spinStartTick = currentTick;
        }

        // اگر زمان انیمیشن چرخش تمام شد، متوقف شو
        if (currentTick - spinStartTick >= SPIN_DURATION_TICKS) {
            stopSpin(currentTick);
        }
    }
    public boolean isSpinning() {
        return isSpinning;
    }
}
/*
import java.util.ArrayList;

public class DefenceSpin implements ZombieAbility{
    // to dooooooooooooooooooooooooooooooooo
    private final Zombie self;
    private boolean isComing = false;
    private ArrayList<Projectile> comingProjectiles;

    public DefenceSpin(Zombie self) {
        this.self = self;
    }

    private void isComing(){
        for(Entity entity: GeneralApp.getCurrentGameData().getCurrentLivingThings()){

                if(entity.getPosition().x- self.getPosition().x < 4){
                    isComing = true;
                    comingProjectiles.add((Projectile) entity);
                }
            }
        }
    }

    private void spin(){
        isComing();
        if (!isComing) return;

        self.setSpeed(new Vec2(self.getSpeed().x * 2,self.getSpeed().x * 2));

        for(int i = 0; i < comingProjectiles.size(); i++){
            if (CollisionService.checkZombieWithProjectile(comingProjectiles.get(i),self)){
                self.setSpeed(new Vec2(self.getSpeed().x * -1,self.getSpeed().y));
            }
        }
    }//استفاده اش؟


    @Override
    public void update() {

    }
}


 */
