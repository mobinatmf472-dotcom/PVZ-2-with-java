package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;

public class ThrowProjectile implements ZombieAbility {

    private static final float COOLDOWN_SECONDS = 5.0f;
    private static final int DAMAGE = 20;
    private static final int RANGE_TILES = 6;

    // فیکسِ باگ: قبلاً همه‌ی زامبی‌هایی که از این توانایی استفاده می‌کردند (Hunter/Octopus و...)
    // مجبور بودند دقیقاً از ZombieProjectile.DEFAULT_THROW_OFFSET پرتاب کنند و هیچ راهی برای
    // مشخص‌کردنِ نقطه‌ی پرتابِ مخصوصِ هر نوع زامبی وجود نداشت — دقیقاً مشابهِ همان الگویی که برای
    // mouthOffset گیاهان در ShootAction.DEFAULT_CASE_MOUTH_OFFSETS پیاده شده، حالا هر ZombieType
    // می‌تواند نقطه‌ی پرتابِ مخصوصِ خودش را این‌جا داشته باشد. هر نوعی که این‌جا مقدار نداشته باشد،
    // همچنان از ZombieProjectile.DEFAULT_THROW_OFFSET استفاده می‌کند. فعلاً همه‌ی مقادیر (0,0)
    // هستند؛ بعداً برحسبِ نیاز (مثلاً محلِ دقیقِ دهنِ هر زامبی) مقداردهی می‌شوند.
    private static final Map<ZombieType, Vector2> DEFAULT_THROW_OFFSETS = new HashMap<>();
    static {
        DEFAULT_THROW_OFFSETS.put(ZombieType.HUNTER, new Vector2(0f, 0f));
        DEFAULT_THROW_OFFSETS.put(ZombieType.OCTOPUS, new Vector2(0f, 0f));
    }

    // نقطه‌ی پرتابِ مخصوصِ یک نوعِ زامبیِ خاص را برمی‌گرداند؛ اگر برای آن نوع مقداری ثبت نشده
    // باشد، به ZombieProjectile.DEFAULT_THROW_OFFSET برمی‌گردد
    public static Vector2 getThrowOffsetForZombie(ZombieType zombieType) {
        return DEFAULT_THROW_OFFSETS.getOrDefault(zombieType, ZombieProjectile.DEFAULT_THROW_OFFSET);
    }

    private final Zombie self;
    private float lastThrowSeconds = -COOLDOWN_SECONDS;

    // throwOffset: نقطه‌ی پرتابِ سفارشی برای همینِ نمونه‌ی توانایی؛ اگر null باشد (مثلاً همان
    // سازنده‌ی قدیمیِ تک‌آرگومانه استفاده شود)، از جدولِ DEFAULT_THROW_OFFSETS بر اساسِ نوعِ
    // زامبی استفاده می‌شود
    private final Vector2 throwOffset;

    public ThrowProjectile(Zombie self) {
        this(self, null);
    }

    // برای مشخص‌کردنِ نقطه‌ی پرتابِ این نمونه‌ی خاص (مستقل از نوعِ زامبی)، یک Vector2 دلخواه بدهید
    public ThrowProjectile(Zombie self, Vector2 throwOffset) {
        this.self = self;
        this.throwOffset = throwOffset;
    }

    private boolean isHunter() {
        return self != null && self.getType() == ZombieType.HUNTER;
    }

    // هدف‌های پرتاب گلوله‌ی زامبی را پیدا می‌کند
    private ArrayList<Plant> findTargets() {
        ArrayList<Plant> targets = new ArrayList<>();
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || self == null) return targets;

        boolean nearestOnly = isHunter();
        Plant nearest = null;

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() != self.getRow()) continue;
            if (plant.getPosition() == null || self.getPosition() == null) continue;

            float dx = self.getPosition().x - plant.getPosition().x;
            if (dx < 0 || dx > RANGE_TILES * 100) continue;

            if (nearestOnly) {
                if (nearest == null || plant.getPosition().x > nearest.getPosition().x) {
                    nearest = plant;
                }
            } else {
                targets.add(plant);
            }
        }

        if (nearestOnly && nearest != null) targets.add(nearest);
        return targets;
    }

    private void throwAt(Plant target) {
        boolean lobbed = !isHunter();
        // Hunter یخ پرت می‌کند؛ هر زامبی‌ی دیگری که از همین توانایی (مثلاً Wizard) استفاده کند، اختاپوس پرتاب می‌کند
        ZombieProjectileType type = isHunter() ? ZombieProjectileType.ICE : ZombieProjectileType.OCTOPUS;

        // اول آفستِ سفارشیِ همین نمونه (اگر داده شده)، وگرنه آفستِ پیش‌فرضِ نوعِ همین زامبی
        Vector2 offsetToUse = throwOffset != null ? throwOffset
                : getThrowOffsetForZombie(self != null ? self.getType() : null);
        ZombieProjectile projectile = new ZombieProjectile(self, DAMAGE, lobbed, type, offsetToUse);

        if (lobbed && target.getPosition() != null) {
            projectile.setTargetX(target.getPosition().x);
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("zombie"+ self.getClass()+ "shot projectile"));
    }

    @Override
    public void update(float delta) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || self == null) return;

        float currentSeconds = gameData.getElapsedTime();
        if (currentSeconds - lastThrowSeconds < COOLDOWN_SECONDS) return;

        ArrayList<Plant> targets = findTargets();
        if (targets.isEmpty()) return;

        for (Plant target : targets) {
            throwAt(target);
        }
        // فیکسِ باگ: لحظه‌ی پرتاب، انیمیشنِ کارِ خاص (کلیپِ "throw"/"toss" برای Hunter/Octopus) را
        // برای مدتی که یک‌بار کاملِ آن کلیپ پخش شود رزرو می‌کند
        self.triggerAbilityAnimation(1.0f);
        lastThrowSeconds = currentSeconds;
    }
}
