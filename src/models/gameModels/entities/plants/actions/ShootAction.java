package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantState;
// فرض می‌کنیم یک Enum برای نوع پرتابه داری
import models.gameModels.enums.PlantProjectileType;

public class ShootAction implements PlantAction {

    private int coolDownInTicks;
    private int animationDurationTicks;
    private int currentTick = 0;
    private PlantProjectileType plantProjectileType;
    private int damage;

    public ShootAction(int coolDownInTicks, int animationDurationTicks, PlantProjectileType plantProjectileType, int damage) {
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.plantProjectileType = plantProjectileType;
        this.damage = damage;
    }

    @Override
    public void update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                }
                break;

            default: // حالت IDLE
                // نکته مهم: اینجا باید چک کنی آیا اصلاً زامبی‌ای توی لاین هست یا نه!
                // اگر زامبی بود، شروع کنه به پر کردن تیک‌ها
                if (canSeeTarget(plant)) {
                    currentTick++;
                    if (currentTick >= coolDownInTicks) {
                        currentTick = 0;
                        plant.setState(PlantState.ACTIONING);
                    }
                } else {
                    // اگر زامبی توی لاین نبود، تایمر شلیک نباید الکی پر بشه
                    currentTick = 0;
                }
                break;
        }
    }

    @Override
    public void executeAction(Plant plant) {
        // این رو بیام
        // اسپاون کردن پرتابه روی نقشه
        System.out.println(plant.getClass().getSimpleName() + " fired a " + plantProjectileType + " with " + damage + " damage!");

        // GameWorld.spawnProjectile(plant.getTile(), projectileType, damage);
    }

    // متد کمکی برای چک کردن وجود زامبی در محدوده دید گیاه
    private boolean canSeeTarget(Plant plant) {
        // این رو بیام
        // لاجیک چک کردن لاین یا کل مپ (برای Homing)
        return true;
    }
}